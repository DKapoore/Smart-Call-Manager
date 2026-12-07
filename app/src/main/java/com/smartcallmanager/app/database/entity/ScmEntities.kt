package com.smartcallmanager.app.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class CarrierStatus {
    CARRIER_CONFIRMED,
    PENDING_CARRIER,
    CARRIER_REJECTED,
    UNSUPPORTED
}

enum class RulePriority(val label: String) {
    HIGH("High (Evaluate First)"),
    MEDIUM("Medium (Standard)"),
    LOW("Low (Fallback)")
}

enum class ActivityStatus {
    SUCCESSFUL,
    PENDING,
    FAILED,
    UNSUPPORTED
}

enum class CallDirection {
    FORWARDED,
    MISSED,
    OUTGOING,
    INCOMING
}

/**
 * 1. SIMConfigurations entity — stores detected / user-configured SIM 1 & SIM 2 capabilities.
 */
@Entity(tableName = "sim_configurations")
data class SimConfigurationEntity(
    @PrimaryKey val simSlot: Int, // 1 or 2
    val subscriptionId: Int = -1,
    val carrierName: String,
    val shortCarrierName: String,
    val phoneNumber: String,
    val isEnabled: Boolean = true,
    val statusBadge: String = "VoLTE Ready",
    val networkSignal: String = "5G · -78 dBm",
    val forwardingApiSupport: String = "Supported (USSD/IMS)",
    val voicemailStatus: String = "Connected",
    val voicemailSupported: Boolean = true,
    val isDefaultAutomationSim: Boolean = false
)

/**
 * 2. ForwardingRules entity — linked to SIMConfigurations via simSlot.
 */
@Entity(
    tableName = "forwarding_rules",
    foreignKeys = [
        ForeignKey(
            entity = SimConfigurationEntity::class,
            parentColumns = ["simSlot"],
            childColumns = ["simSlot"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("simSlot"), Index("callerNumber")]
)
data class ForwardingRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val callerNumber: String,
    val destinationNumber: String,
    val simSlot: Int,
    val priority: String = RulePriority.HIGH.name,
    val startTime: String = "09:00",
    val endTime: String = "18:30",
    val activeDaysMask: Int = 0b0011111, // bit 0=Mon .. bit 6=Sun
    val isEnabled: Boolean = true,
    val carrierStatus: String = CarrierStatus.PENDING_CARRIER.name,
    val lastCarrierMessage: String = "Awaiting carrier USSD/IMS confirmation",
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

/**
 * 3. VoiceMailSettings entity — per-SIM voicemail & beep configuration.
 */
@Entity(
    tableName = "voicemail_settings",
    foreignKeys = [
        ForeignKey(
            entity = SimConfigurationEntity::class,
            parentColumns = ["simSlot"],
            childColumns = ["simSlot"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("simSlot")]
)
data class VoiceMailSettingEntity(
    @PrimaryKey val simSlot: Int,
    val isEnabled: Boolean = true,
    val beepEnabled: Boolean = true,
    val beepSound: String = "Classic Tone (800 Hz)",
    val maxDurationSec: Int = 60,
    val autoStopRecording: Boolean = true,
    val scheduleBasedActivation: Boolean = false,
    val triggerMode: String = "ALL_CALLERS", // ALL_CALLERS or SELECTED_NUMBERS
    val sipBackendConfigured: Boolean = false
)

/**
 * 4. GreetingRecordings entity — local app-private greeting audio files per SIM.
 */
@Entity(
    tableName = "greeting_recordings",
    foreignKeys = [
        ForeignKey(
            entity = SimConfigurationEntity::class,
            parentColumns = ["simSlot"],
            childColumns = ["simSlot"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("simSlot")]
)
data class GreetingRecordingEntity(
    @PrimaryKey val simSlot: Int,
    val scriptText: String,
    val filePath: String? = null,
    val durationSec: Int = 14,
    val isCustomRecorded: Boolean = false,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

/**
 * 5. VoiceMessages entity — voicemail inbox entries (carrier VVM / SIP-PBX / clearly labeled sample).
 */
@Entity(
    tableName = "voice_messages",
    indices = [Index("simSlot"), Index("isUnread"), Index("isImportant")]
)
data class VoiceMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val callerName: String,
    val callerNumber: String,
    val simSlot: Int,
    val timestampLabel: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val durationSec: Int,
    val audioFilePath: String? = null,
    val transcriptPreview: String = "",
    val isUnread: Boolean = true,
    val isImportant: Boolean = false,
    val sourceType: String = "DEMO_SAMPLE" // CARRIER_VVM, SIP_PBX, or DEMO_SAMPLE
)

/**
 * 6. CallHistory entity — local log of screened, forwarded, missed, and callback calls.
 */
@Entity(
    tableName = "call_history",
    indices = [Index("simSlot"), Index("createdAtEpochMs")]
)
data class CallHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val callerName: String,
    val callerNumber: String,
    val simSlot: Int,
    val timestampLabel: String,
    val dateGroup: String = "TODAY", // TODAY, YESTERDAY, EARLIER
    val direction: String = CallDirection.FORWARDED.name,
    val subtitle: String,
    val matchedRuleName: String? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

/**
 * 7. ActivityLogs entity — auditable carrier / rule / system telemetry log.
 */
@Entity(
    tableName = "activity_logs",
    indices = [Index("status"), Index("createdAtEpochMs")]
)
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val status: String, // SUCCESSFUL, PENDING, FAILED, UNSUPPORTED
    val timestampLabel: String,
    val title: String,
    val description: String,
    val relatedRuleId: Long? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

/**
 * 8. AppSettings entity — key-value persisted configuration & notification read state in Room.
 */
@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)
