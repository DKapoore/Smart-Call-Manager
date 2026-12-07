package com.smartcallmanager.app.telephony

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.smartcallmanager.app.database.entity.SimConfigurationEntity

data class DetectedSimInfo(
    val simSlot: Int,
    val subscriptionId: Int,
    val carrierName: String,
    val phoneNumber: String,
    val isActive: Boolean,
    val supportsUssdForwarding: Boolean
)

class DualSimManager(private val context: Context) {

    fun hasReadPhoneState(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun detectActiveSims(): List<DetectedSimInfo> {
        if (!hasReadPhoneState()) return emptyList()

        val subManager = context.getSystemService(SubscriptionManager::class.java) ?: return emptyList()
        val subscriptions: List<SubscriptionInfo> = runCatching {
            subManager.activeSubscriptionInfoList.orEmpty()
        }.getOrDefault(emptyList())

        return subscriptions.mapNotNull { info ->
            val slot = info.simSlotIndex + 1
            if (slot !in 1..2) return@mapNotNull null

            val number = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    subManager.getPhoneNumber(info.subscriptionId).ifBlank { "Number hidden by SIM" }
                } else {
                    @Suppress("DEPRECATION")
                    info.number?.takeIf { it.isNotBlank() } ?: "Number hidden by SIM"
                }
            }.getOrDefault("Number hidden by SIM")

            val carrier = info.carrierName?.toString()?.takeIf { it.isNotBlank() } ?: "Carrier SIM $slot"
            DetectedSimInfo(
                simSlot = slot,
                subscriptionId = info.subscriptionId,
                carrierName = carrier,
                phoneNumber = number,
                isActive = true,
                supportsUssdForwarding = true
            )
        }
    }

    fun getTelephonyManagerForSubscription(subscriptionId: Int): TelephonyManager? {
        val base = context.getSystemService(TelephonyManager::class.java) ?: return null
        return if (subscriptionId > 0) {
            base.createForSubscriptionId(subscriptionId)
        } else {
            base
        }
    }

    fun mergeWithStoredConfigs(
        stored: List<SimConfigurationEntity>,
        detected: List<DetectedSimInfo>
    ): List<SimConfigurationEntity> {
        if (detected.isEmpty()) return stored
        val bySlot = stored.associateBy { it.simSlot }.toMutableMap()
        detected.forEach { d ->
            val existing = bySlot[d.simSlot]
            val isJio = d.carrierName.contains("jio", ignoreCase = true)
            bySlot[d.simSlot] = SimConfigurationEntity(
                simSlot = d.simSlot,
                subscriptionId = d.subscriptionId,
                carrierName = d.carrierName,
                shortCarrierName = d.carrierName.substringBefore(" "),
                phoneNumber = d.phoneNumber,
                isEnabled = existing?.isEnabled ?: true,
                statusBadge = if (d.isActive) "VoLTE Ready" else "No Signal",
                networkSignal = existing?.networkSignal ?: "5G · Active",
                forwardingApiSupport = if (isJio) "Supported (IMS)" else "Supported (USSD/IMS)",
                voicemailStatus = if (isJio) "Carrier Unsupported" else "Carrier Dependent",
                voicemailSupported = !isJio,
                isDefaultAutomationSim = existing?.isDefaultAutomationSim ?: (d.simSlot == 1)
            )
        }
        return bySlot.values.sortedBy { it.simSlot }
    }
}
