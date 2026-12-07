package com.smartcallmanager.app.services

import android.telecom.Call
import android.telecom.CallScreeningService
import com.smartcallmanager.app.database.ScmDatabase
import com.smartcallmanager.app.database.entity.ActivityLogEntity
import com.smartcallmanager.app.database.entity.ActivityStatus
import com.smartcallmanager.app.database.entity.CallDirection
import com.smartcallmanager.app.database.entity.CallHistoryEntity
import com.smartcallmanager.app.utils.PhoneNumberValidator
import com.smartcallmanager.app.utils.TimeFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Official Android CallScreeningService (API 29+).
 *
 * HONEST TELEPHONY BOUNDARY:
 * CallScreeningService can inspect incoming caller numbers, log matched rules,
 * or allow/silence/disallow a call. It CANNOT redirect an already-ringing cellular call
 * to another destination phone number. We always allow the call through safely and log
 * the matched rule honestly for user visibility.
 */
class SmartCallScreeningService : CallScreeningService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(callDetails: Call.Details) {
        val rawNumber = callDetails.handle?.schemeSpecificPart.orEmpty()
        val normalized = PhoneNumberValidator.normalizeForMatching(rawNumber)

        // Always respond immediately so incoming cellular call audio is never delayed
        val response = CallResponse.Builder()
            .setDisallowCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
        respondToCall(callDetails, response)

        if (normalized.isNotBlank()) {
            scope.launch {
                val db = ScmDatabase.getInstance(applicationContext)
                val activeRules = db.forwardingRuleDao().getActiveRules()
                val matched = activeRules.firstOrNull { rule ->
                    PhoneNumberValidator.normalizeForMatching(rule.callerNumber) == normalized
                }

                if (matched != null) {
                    db.activityLogDao().insert(
                        ActivityLogEntity(
                            status = ActivityStatus.UNSUPPORTED.name,
                            timestampLabel = TimeFormatter.nowTimeLabel(),
                            title = "Caller $rawNumber matched \"${matched.name}\"",
                            description = "Detected via CallScreeningService. Selective cellular redirection during ringing is restricted by Android OS; configure SIP/PBX or SIM-level USSD forwarding.",
                            relatedRuleId = matched.id
                        )
                    )
                    db.callHistoryDao().insert(
                        CallHistoryEntity(
                            callerName = rawNumber,
                            callerNumber = rawNumber,
                            simSlot = matched.simSlot,
                            timestampLabel = TimeFormatter.nowShortTimeLabel(),
                            dateGroup = "TODAY",
                            direction = CallDirection.INCOMING.name,
                            subtitle = "Matched rule: ${matched.name} (Screening log)",
                            matchedRuleName = matched.name
                        )
                    )
                }
            }
        }
    }
}
