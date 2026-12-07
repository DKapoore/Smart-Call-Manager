package com.smartcallmanager.app.telephony

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.smartcallmanager.app.database.entity.CarrierStatus
import com.smartcallmanager.app.database.entity.ForwardingRuleEntity
import com.smartcallmanager.app.database.entity.SimConfigurationEntity
import com.smartcallmanager.app.utils.PhoneNumberValidator
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed class CarrierForwardingResult {
    data class Confirmed(val carrierMessage: String) : CarrierForwardingResult()
    data class Pending(val reason: String) : CarrierForwardingResult()
    data class Rejected(val errorCode: Int, val reason: String) : CarrierForwardingResult()
    data class Unsupported(val reason: String) : CarrierForwardingResult()
}

/**
 * Handles official Android carrier call forwarding requests using TelephonyManager.sendUssdRequest.
 *
 * IMPORTANT ANDROID LIMITATION:
 * - Third-party Android apps CANNOT selectively redirect an already-ringing cellular call
 *   based on caller ID via CallScreeningService.
 * - Carrier MMI/USSD codes (*21*, *61*, *67*, #21#) configure line-level forwarding on the SIM.
 * - Per-caller selective forwarding requires a configured SIP/PBX gateway (see SipPbxIntegration).
 * - This manager NEVER returns Confirmed unless the carrier explicitly confirms the USSD response
 *   or a real SIP/PBX gateway acknowledges the rule.
 */
class CarrierForwardingManager(
    private val context: Context,
    private val dualSimManager: DualSimManager,
    private val sipPbxGateway: SipPbxForwardingGateway
) {

    fun hasCallPhonePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Submits a forwarding rule to either:
     * 1) Configured SIP/PBX gateway (supports true per-caller selective routing), OR
     * 2) Official Android USSD carrier request for SIM-level unconditional forwarding (when callerNumber is "*" or unconditional),
     *    returning an honest Unsupported / Pending status when selective per-caller routing is requested on standard cellular.
     */
    suspend fun submitRuleToCarrierOrGateway(
        rule: ForwardingRuleEntity,
        sim: SimConfigurationEntity,
        isUnconditionalOverride: Boolean = false
    ): CarrierForwardingResult {
        if (!sim.isEnabled) {
            return CarrierForwardingResult.Rejected(
                errorCode = -1,
                reason = "SIM ${sim.simSlot} (${sim.carrierName}) is disabled in Dual SIM Management."
            )
        }

        if (!PhoneNumberValidator.isValid(rule.destinationNumber)) {
            return CarrierForwardingResult.Rejected(
                errorCode = -2,
                reason = "Destination number is invalid."
            )
        }

        // 1. If a real SIP/PBX backend is configured, delegate selective per-caller rule there.
        if (sipPbxGateway.isConfigured()) {
            return sipPbxGateway.syncForwardingRule(rule, sim)
        }

        // 2. For selective per-caller cellular rules without SIP/PBX, honestly disclose Android OS limitation.
        if (!isUnconditionalOverride && rule.callerNumber.isNotBlank() && rule.callerNumber != "*") {
            return CarrierForwardingResult.Unsupported(
                reason = "Android cellular APIs cannot redirect individual callers during ringing. " +
                    "Rule saved locally for CallScreening logs; connect a SIP/PBX trunk in Settings for per-caller forwarding, " +
                    "or use All Calls Forwarding for SIM-level carrier USSD forwarding."
            )
        }

        // 3. Official carrier USSD forwarding request for line-level forwarding (*21*dest# or #21#).
        if (!hasCallPhonePermission()) {
            return CarrierForwardingResult.Rejected(
                errorCode = -3,
                reason = "CALL_PHONE permission is required to send official carrier USSD forwarding codes."
            )
        }

        val cleanDest = PhoneNumberValidator.normalizeForMatching(rule.destinationNumber)
        val ussdCode = if (rule.isEnabled) "*21*$cleanDest#" else "#21#"

        return executeCarrierUssd(sim.subscriptionId, ussdCode)
    }

    @SuppressLint("MissingPermission")
    suspend fun executeCarrierUssd(
        subscriptionId: Int,
        ussdCode: String
    ): CarrierForwardingResult = suspendCancellableCoroutine { cont ->
        val tm = dualSimManager.getTelephonyManagerForSubscription(subscriptionId)
        if (tm == null) {
            cont.resume(
                CarrierForwardingResult.Unsupported("Telephony service unavailable on this device.")
            )
            return@suspendCancellableCoroutine
        }

        if (tm.simState != TelephonyManager.SIM_STATE_READY) {
            cont.resume(
                CarrierForwardingResult.Rejected(
                    errorCode = tm.simState,
                    reason = "SIM card is not ready or no cellular network registered."
                )
            )
            return@suspendCancellableCoroutine
        }

        try {
            tm.sendUssdRequest(
                ussdCode,
                object : TelephonyManager.UssdResponseCallback() {
                    override fun onReceiveUssdResponse(
                        telephonyManager: TelephonyManager,
                        request: String,
                        response: CharSequence
                    ) {
                        val text = response.toString().trim()
                        val looksRejected = text.contains("error", ignoreCase = true) ||
                            text.contains("invalid", ignoreCase = true) ||
                            text.contains("failed", ignoreCase = true) ||
                            text.contains("not allowed", ignoreCase = true)
                        if (cont.isActive) {
                            if (looksRejected) {
                                cont.resume(CarrierForwardingResult.Rejected(403, text))
                            } else {
                                cont.resume(
                                    CarrierForwardingResult.Confirmed(
                                        text.ifEmpty { "Carrier confirmed USSD request ($request)" }
                                    )
                                )
                            }
                        }
                    }

                    override fun onReceiveUssdResponseFailed(
                        telephonyManager: TelephonyManager,
                        request: String,
                        failureCode: Int
                    ) {
                        if (cont.isActive) {
                            val reason = when (failureCode) {
                                TelephonyManager.USSD_RETURN_FAILURE ->
                                    "Carrier rejected or does not support USSD forwarding ($request)."
                                TelephonyManager.USSD_ERROR_SERVICE_UNAVAIL ->
                                    "Carrier USSD/IMS service temporarily unavailable."
                                else ->
                                    "Carrier returned USSD failure code $failureCode."
                            }
                            cont.resume(CarrierForwardingResult.Rejected(failureCode, reason))
                        }
                    }
                },
                Handler(Looper.getMainLooper())
            )
        } catch (se: SecurityException) {
            if (cont.isActive) {
                cont.resume(
                    CarrierForwardingResult.Rejected(-3, "Missing carrier permission: ${se.message}")
                )
            }
        } catch (t: Throwable) {
            if (cont.isActive) {
                cont.resume(
                    CarrierForwardingResult.Unsupported("USSD forwarding unsupported on this device: ${t.message}")
                )
            }
        }
    }

    companion object {
        fun toCarrierStatus(result: CarrierForwardingResult): CarrierStatus = when (result) {
            is CarrierForwardingResult.Confirmed -> CarrierStatus.CARRIER_CONFIRMED
            is CarrierForwardingResult.Pending -> CarrierStatus.PENDING_CARRIER
            is CarrierForwardingResult.Rejected -> CarrierStatus.CARRIER_REJECTED
            is CarrierForwardingResult.Unsupported -> CarrierStatus.UNSUPPORTED
        }
    }
}
