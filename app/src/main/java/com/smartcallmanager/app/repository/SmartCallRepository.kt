package com.smartcallmanager.app.repository

import com.smartcallmanager.app.data.preferences.AppPreferences
import com.smartcallmanager.app.data.preferences.AppPreferencesDataStore
import com.smartcallmanager.app.database.ScmDatabase
import com.smartcallmanager.app.database.entity.ActivityLogEntity
import com.smartcallmanager.app.database.entity.ActivityStatus
import com.smartcallmanager.app.database.entity.AppSettingEntity
import com.smartcallmanager.app.database.entity.CallDirection
import com.smartcallmanager.app.database.entity.CallHistoryEntity
import com.smartcallmanager.app.database.entity.CarrierStatus
import com.smartcallmanager.app.database.entity.ForwardingRuleEntity
import com.smartcallmanager.app.database.entity.GreetingRecordingEntity
import com.smartcallmanager.app.database.entity.SimConfigurationEntity
import com.smartcallmanager.app.database.entity.VoiceMailSettingEntity
import com.smartcallmanager.app.database.entity.VoiceMessageEntity
import com.smartcallmanager.app.telephony.CarrierForwardingManager
import com.smartcallmanager.app.telephony.CarrierForwardingResult
import com.smartcallmanager.app.telephony.DualSimManager
import com.smartcallmanager.app.telephony.VoicemailBackendGateway
import com.smartcallmanager.app.utils.TimeFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SmartCallRepository(
    private val db: ScmDatabase,
    private val prefs: AppPreferencesDataStore,
    private val dualSimManager: DualSimManager,
    private val carrierForwardingManager: CarrierForwardingManager,
    val voicemailGateway: VoicemailBackendGateway
) {
    val preferencesFlow: Flow<AppPreferences> = prefs.preferencesFlow
    val simsFlow: Flow<List<SimConfigurationEntity>> = db.simConfigurationDao().observeAll()
    val rulesFlow: Flow<List<ForwardingRuleEntity>> = db.forwardingRuleDao().observeAll()
    val voicemailSettingsFlow: Flow<List<VoiceMailSettingEntity>> = db.voiceMailSettingDao().observeAll()
    val greetingsFlow: Flow<List<GreetingRecordingEntity>> = db.greetingRecordingDao().observeAll()
    val voiceMessagesFlow: Flow<List<VoiceMessageEntity>> = db.voiceMessageDao().observeAll()
    val callHistoryFlow: Flow<List<CallHistoryEntity>> = db.callHistoryDao().observeAll()
    val activityLogsFlow: Flow<List<ActivityLogEntity>> = db.activityLogDao().observeAll()
    val appSettingsFlow: Flow<List<AppSettingEntity>> = db.appSettingDao().observeAll()

    suspend fun refreshHardwareSimInfo() {
        val detected = dualSimManager.detectActiveSims()
        if (detected.isNotEmpty()) {
            val current = db.simConfigurationDao().observeAll().first()
            val merged = dualSimManager.mergeWithStoredConfigs(current, detected)
            db.simConfigurationDao().upsertAll(merged)
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) = prefs.setDarkTheme(isDark)
    suspend fun setOnboardingCompleted(done: Boolean) = prefs.setOnboardingCompleted(done)
    suspend fun setMasterAutomation(enabled: Boolean) = prefs.setMasterAutomation(enabled)

    suspend fun setAllCallsForwarding(enabled: Boolean): CarrierForwardingResult {
        prefs.setAllCallsForwarding(enabled)
        val defaultSlot = prefs.preferencesFlow.first().defaultAutomationSim
        val sim = db.simConfigurationDao().getBySlot(defaultSlot)
            ?: return CarrierForwardingResult.Rejected(-1, "Default SIM not found.")

        val syntheticRule = ForwardingRuleEntity(
            name = "All Calls Forwarding",
            callerNumber = "*",
            destinationNumber = "+91 99100 77812",
            simSlot = sim.simSlot,
            isEnabled = enabled
        )
        val result = carrierForwardingManager.submitRuleToCarrierOrGateway(
            rule = syntheticRule,
            sim = sim,
            isUnconditionalOverride = true
        )
        logCarrierResult(
            title = if (enabled) "All Calls Forwarding requested" else "All Calls Forwarding cancel requested",
            sim = sim,
            result = result,
            ruleId = null
        )
        return result
    }

    suspend fun toggleSim(slot: Int, enabled: Boolean) {
        db.simConfigurationDao().setEnabled(slot, enabled)
    }

    suspend fun setDefaultSim(slot: Int) {
        prefs.setDefaultAutomationSim(slot)
        db.simConfigurationDao().setDefaultSim(slot)
    }

    suspend fun saveAndSubmitRule(rule: ForwardingRuleEntity): CarrierForwardingResult {
        val pendingRule = rule.copy(
            carrierStatus = CarrierStatus.PENDING_CARRIER.name,
            lastCarrierMessage = "Submitting forwarding request…",
            updatedAtEpochMs = System.currentTimeMillis()
        )
        val savedId = if (pendingRule.id == 0L) {
            db.forwardingRuleDao().insert(pendingRule)
        } else {
            db.forwardingRuleDao().update(pendingRule)
            pendingRule.id
        }

        val sim = db.simConfigurationDao().getBySlot(pendingRule.simSlot)
            ?: return CarrierForwardingResult.Rejected(-1, "Selected SIM slot unavailable.")

        val result = carrierForwardingManager.submitRuleToCarrierOrGateway(
            rule = pendingRule.copy(id = savedId),
            sim = sim
        )

        val status = CarrierForwardingManager.toCarrierStatus(result)
        val msg = when (result) {
            is CarrierForwardingResult.Confirmed -> result.carrierMessage
            is CarrierForwardingResult.Pending -> result.reason
            is CarrierForwardingResult.Rejected -> result.reason
            is CarrierForwardingResult.Unsupported -> result.reason
        }
        db.forwardingRuleDao().updateCarrierStatus(savedId, status.name, msg)
        logCarrierResult(
            title = "Rule \"${pendingRule.name}\" carrier check",
            sim = sim,
            result = result,
            ruleId = savedId
        )
        return result
    }

    suspend fun toggleRule(rule: ForwardingRuleEntity) {
        db.forwardingRuleDao().setEnabled(rule.id, !rule.isEnabled)
    }

    suspend fun retryRule(rule: ForwardingRuleEntity): CarrierForwardingResult {
        return saveAndSubmitRule(rule.copy(isEnabled = true))
    }

    suspend fun deleteRule(id: Long) {
        db.forwardingRuleDao().deleteById(id)
    }

    suspend fun updateVoiceMailSetting(setting: VoiceMailSettingEntity) {
        db.voiceMailSettingDao().upsert(setting)
    }

    suspend fun saveGreeting(
        simSlot: Int,
        scriptText: String,
        filePath: String?,
        durationSec: Int,
        isCustom: Boolean
    ) {
        db.greetingRecordingDao().upsert(
            GreetingRecordingEntity(
                simSlot = simSlot,
                scriptText = scriptText,
                filePath = filePath,
                durationSec = durationSec.coerceAtLeast(1),
                isCustomRecorded = isCustom,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun setVoiceMessageRead(id: Long, unread: Boolean) {
        db.voiceMessageDao().setUnread(id, unread)
    }

    suspend fun setVoiceMessageImportant(id: Long, important: Boolean) {
        db.voiceMessageDao().setImportant(id, important)
    }

    suspend fun deleteVoiceMessage(id: Long) {
        db.voiceMessageDao().deleteById(id)
    }

    suspend fun logOutgoingCallback(callerName: String, callerNumber: String, simSlot: Int) {
        db.callHistoryDao().insert(
            CallHistoryEntity(
                callerName = callerName,
                callerNumber = callerNumber,
                simSlot = simSlot,
                timestampLabel = "Today, ${TimeFormatter.nowShortTimeLabel()}",
                dateGroup = "TODAY",
                direction = CallDirection.OUTGOING.name,
                subtitle = "Outgoing callback via Android Dialer · SIM $simSlot"
            )
        )
    }

    suspend fun recordBackupTimestamp() {
        db.appSettingDao().put(
            AppSettingEntity(key = "last_backup", value = "Today, ${TimeFormatter.nowShortTimeLabel()}")
        )
    }

    private suspend fun logCarrierResult(
        title: String,
        sim: SimConfigurationEntity,
        result: CarrierForwardingResult,
        ruleId: Long?
    ) {
        val (status, desc) = when (result) {
            is CarrierForwardingResult.Confirmed ->
                ActivityStatus.SUCCESSFUL to "SIM ${sim.simSlot} (${sim.carrierName}) · ${result.carrierMessage}"
            is CarrierForwardingResult.Pending ->
                ActivityStatus.PENDING to "SIM ${sim.simSlot} (${sim.carrierName}) · ${result.reason}"
            is CarrierForwardingResult.Rejected ->
                ActivityStatus.FAILED to "SIM ${sim.simSlot} (${sim.carrierName}) · ${result.reason}"
            is CarrierForwardingResult.Unsupported ->
                ActivityStatus.UNSUPPORTED to "SIM ${sim.simSlot} (${sim.carrierName}) · ${result.reason}"
        }
        db.activityLogDao().insert(
            ActivityLogEntity(
                status = status.name,
                timestampLabel = TimeFormatter.nowTimeLabel(),
                title = title,
                description = desc,
                relatedRuleId = ruleId
            )
        )
    }
}
