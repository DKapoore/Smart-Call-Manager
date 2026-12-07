package com.smartcallmanager.app.telephony

import com.smartcallmanager.app.database.entity.ForwardingRuleEntity
import com.smartcallmanager.app.database.entity.SimConfigurationEntity
import com.smartcallmanager.app.database.entity.VoiceMessageEntity

/**
 * Integration-ready contract for SIP / PBX / Cloud Telephony forwarding
 * (e.g., Asterisk, FreeSWITCH, Twilio SIP Trunk, Exotel, or enterprise SBC).
 *
 * Implement this interface and inject it when connecting a real telephony backend
 * to unlock true per-caller selective call forwarding.
 */
interface SipPbxForwardingGateway {
    fun isConfigured(): Boolean
    fun endpointLabel(): String
    suspend fun syncForwardingRule(
        rule: ForwardingRuleEntity,
        sim: SimConfigurationEntity
    ): CarrierForwardingResult

    suspend fun removeForwardingRule(ruleId: Long): CarrierForwardingResult
}

/**
 * Integration-ready contract for Carrier Visual Voicemail or SIP/PBX server-side voicemail.
 *
 * CRITICAL ANDROID LIMITATION:
 * A normal third-party Android app cannot answer a carrier cellular call in the background,
 * inject a custom greeting audio stream into the uplink, emit a beep, and capture the remote
 * caller's voice cleanly. Real caller voicemail MUST be fetched from a carrier VVM server
 * or a SIP/PBX backend implementing this interface.
 */
interface VoicemailBackendGateway {
    fun isConfigured(): Boolean
    fun statusSummary(): String
    suspend fun uploadGreetingAudio(simSlot: Int, localFilePath: String): Result<Unit>
    suspend fun fetchVoiceMessages(): Result<List<VoiceMessageEntity>>
}

/**
 * Default honest implementation when no SIP/PBX server has been configured by the user.
 * Never fabricates carrier confirmations or fake caller recordings.
 */
class UnconfiguredTelephonyGateway : SipPbxForwardingGateway, VoicemailBackendGateway {
    override fun isConfigured(): Boolean = false

    override fun endpointLabel(): String = "Not configured (Local Android mode)"

    override suspend fun syncForwardingRule(
        rule: ForwardingRuleEntity,
        sim: SimConfigurationEntity
    ): CarrierForwardingResult {
        return CarrierForwardingResult.Unsupported(
            "No SIP/PBX gateway configured. Per-caller forwarding requires SIP/PBX integration."
        )
    }

    override suspend fun removeForwardingRule(ruleId: Long): CarrierForwardingResult {
        return CarrierForwardingResult.Unsupported("No SIP/PBX gateway configured.")
    }

    override fun statusSummary(): String {
        return "Demo / Local-Only Mode — No carrier VVM or SIP/PBX voicemail backend connected."
    }

    override suspend fun uploadGreetingAudio(simSlot: Int, localFilePath: String): Result<Unit> {
        return Result.failure(
            UnsupportedOperationException(
                "Greeting saved locally on device. Connect a SIP/PBX or carrier VVM backend to publish it to callers."
            )
        )
    }

    override suspend fun fetchVoiceMessages(): Result<List<VoiceMessageEntity>> {
        return Result.success(emptyList())
    }
}
