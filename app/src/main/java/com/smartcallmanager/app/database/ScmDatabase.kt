package com.smartcallmanager.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.smartcallmanager.app.database.dao.ActivityLogDao
import com.smartcallmanager.app.database.dao.AppSettingDao
import com.smartcallmanager.app.database.dao.CallHistoryDao
import com.smartcallmanager.app.database.dao.ForwardingRuleDao
import com.smartcallmanager.app.database.dao.GreetingRecordingDao
import com.smartcallmanager.app.database.dao.SimConfigurationDao
import com.smartcallmanager.app.database.dao.VoiceMailSettingDao
import com.smartcallmanager.app.database.dao.VoiceMessageDao
import com.smartcallmanager.app.database.entity.ActivityLogEntity
import com.smartcallmanager.app.database.entity.ActivityStatus
import com.smartcallmanager.app.database.entity.AppSettingEntity
import com.smartcallmanager.app.database.entity.CallDirection
import com.smartcallmanager.app.database.entity.CallHistoryEntity
import com.smartcallmanager.app.database.entity.CarrierStatus
import com.smartcallmanager.app.database.entity.ForwardingRuleEntity
import com.smartcallmanager.app.database.entity.GreetingRecordingEntity
import com.smartcallmanager.app.database.entity.RulePriority
import com.smartcallmanager.app.database.entity.SimConfigurationEntity
import com.smartcallmanager.app.database.entity.VoiceMailSettingEntity
import com.smartcallmanager.app.database.entity.VoiceMessageEntity
import com.smartcallmanager.app.database.migrations.ScmMigrations
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        SimConfigurationEntity::class,
        ForwardingRuleEntity::class,
        VoiceMailSettingEntity::class,
        GreetingRecordingEntity::class,
        VoiceMessageEntity::class,
        CallHistoryEntity::class,
        ActivityLogEntity::class,
        AppSettingEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class ScmDatabase : RoomDatabase() {
    abstract fun simConfigurationDao(): SimConfigurationDao
    abstract fun forwardingRuleDao(): ForwardingRuleDao
    abstract fun voiceMailSettingDao(): VoiceMailSettingDao
    abstract fun greetingRecordingDao(): GreetingRecordingDao
    abstract fun voiceMessageDao(): VoiceMessageDao
    abstract fun callHistoryDao(): CallHistoryDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun appSettingDao(): AppSettingDao

    companion object {
        @Volatile
        private var INSTANCE: ScmDatabase? = null

        fun getInstance(context: Context): ScmDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): ScmDatabase {
            return Room.databaseBuilder(
                context,
                ScmDatabase::class.java,
                "smart_call_manager.db"
            )
                .addMigrations(*ScmMigrations.ALL_MIGRATIONS)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            seedInitialData(getInstance(context))
                        }
                    }
                })
                .build()
        }

        suspend fun seedInitialData(db: ScmDatabase) {
            val now = System.currentTimeMillis()
            db.simConfigurationDao().upsertAll(
                listOf(
                    SimConfigurationEntity(
                        simSlot = 1,
                        carrierName = "Airtel 5G",
                        shortCarrierName = "Airtel",
                        phoneNumber = "+91 98765 43210",
                        isEnabled = true,
                        statusBadge = "VoLTE Ready",
                        networkSignal = "5G · -78 dBm",
                        forwardingApiSupport = "Supported (USSD/IMS)",
                        voicemailStatus = "Connected",
                        voicemailSupported = true,
                        isDefaultAutomationSim = true
                    ),
                    SimConfigurationEntity(
                        simSlot = 2,
                        carrierName = "Jio True5G",
                        shortCarrierName = "Jio",
                        phoneNumber = "+91 91234 56789",
                        isEnabled = true,
                        statusBadge = "Connected",
                        networkSignal = "5G · -84 dBm",
                        forwardingApiSupport = "Supported (IMS)",
                        voicemailStatus = "Carrier Unsupported",
                        voicemailSupported = false,
                        isDefaultAutomationSim = false
                    )
                )
            )

            db.voiceMailSettingDao().upsert(VoiceMailSettingEntity(simSlot = 1, isEnabled = true))
            db.voiceMailSettingDao().upsert(VoiceMailSettingEntity(simSlot = 2, isEnabled = false))

            db.greetingRecordingDao().upsert(
                GreetingRecordingEntity(
                    simSlot = 1,
                    scriptText = "Hello, abhi main available nahi hoon. Kripya beep ke baad apna message chhodein. Main aapko jald hi call back karunga. Thank you.",
                    durationSec = 14,
                    isCustomRecorded = false
                )
            )
            db.greetingRecordingDao().upsert(
                GreetingRecordingEntity(
                    simSlot = 2,
                    scriptText = "Hi, you have reached my personal SIM 2 line. Please leave a message after the beep and I will call you back.",
                    durationSec = 11,
                    isCustomRecorded = false
                )
            )

            val r1 = db.forwardingRuleDao().insert(
                ForwardingRuleEntity(
                    name = "Office Hours VIP",
                    callerNumber = "+91 98201 11420",
                    destinationNumber = "+91 99100 77812",
                    simSlot = 1,
                    priority = RulePriority.HIGH.name,
                    startTime = "09:00",
                    endTime = "18:30",
                    activeDaysMask = 0b0011111,
                    isEnabled = true,
                    carrierStatus = CarrierStatus.CARRIER_CONFIRMED.name,
                    lastCarrierMessage = "Carrier confirmed unconditional/conditional USSD request",
                    updatedAtEpochMs = now - 60_000
                )
            )
            val r2 = db.forwardingRuleDao().insert(
                ForwardingRuleEntity(
                    name = "Weekend Client Line",
                    callerNumber = "+91 97654 22109",
                    destinationNumber = "+91 98111 44550",
                    simSlot = 2,
                    priority = RulePriority.MEDIUM.name,
                    startTime = "00:00",
                    endTime = "23:59",
                    activeDaysMask = 0b1100000,
                    isEnabled = true,
                    carrierStatus = CarrierStatus.PENDING_CARRIER.name,
                    lastCarrierMessage = "Awaiting Jio True5G IMS response",
                    updatedAtEpochMs = now - 120_000
                )
            )
            val r3 = db.forwardingRuleDao().insert(
                ForwardingRuleEntity(
                    name = "After-Hours Support",
                    callerNumber = "+91 99887 66554",
                    destinationNumber = "+91 98765 00112",
                    simSlot = 1,
                    priority = RulePriority.LOW.name,
                    startTime = "20:00",
                    endTime = "08:00",
                    activeDaysMask = 0b1111111,
                    isEnabled = false,
                    carrierStatus = CarrierStatus.CARRIER_REJECTED.name,
                    lastCarrierMessage = "Carrier returned Error 403 (Conditional forwarding busy/unreachable)",
                    updatedAtEpochMs = now - 180_000
                )
            )

            db.voiceMessageDao().insertAll(
                listOf(
                    VoiceMessageEntity(
                        callerName = "Ananya Sharma",
                        callerNumber = "+91 98201 11420",
                        simSlot = 1,
                        timestampLabel = "Today, 10:15 AM",
                        createdAtEpochMs = now - 300_000,
                        durationSec = 42,
                        transcriptPreview = "Demo sample: Calling regarding Q4 vendor sign-off. Please call back before 12:30 PM.",
                        isUnread = true,
                        isImportant = true,
                        sourceType = "DEMO_SAMPLE"
                    ),
                    VoiceMessageEntity(
                        callerName = "Vikram Mehta",
                        callerNumber = "+91 97654 22109",
                        simSlot = 2,
                        timestampLabel = "Yesterday, 06:40 PM",
                        createdAtEpochMs = now - 86_400_000,
                        durationSec = 78,
                        transcriptPreview = "Demo sample: Checking if the weekend site visit schedule is still confirmed.",
                        isUnread = true,
                        isImportant = false,
                        sourceType = "DEMO_SAMPLE"
                    ),
                    VoiceMessageEntity(
                        callerName = "Rohan Kulkarni",
                        callerNumber = "+91 98112 33445",
                        simSlot = 1,
                        timestampLabel = "Dec 05, 02:10 PM",
                        createdAtEpochMs = now - 172_800_000,
                        durationSec = 29,
                        transcriptPreview = "Demo sample: Thanks for sending over the invoice PDF.",
                        isUnread = false,
                        isImportant = false,
                        sourceType = "DEMO_SAMPLE"
                    )
                )
            )

            db.callHistoryDao().insertAll(
                listOf(
                    CallHistoryEntity(
                        callerName = "Ananya Sharma",
                        callerNumber = "+91 98201 11420",
                        simSlot = 1,
                        timestampLabel = "10:18 AM",
                        dateGroup = "TODAY",
                        direction = CallDirection.FORWARDED.name,
                        subtitle = "Rule: Office Hours VIP · Voice mail received",
                        matchedRuleName = "Office Hours VIP",
                        createdAtEpochMs = now - 200_000
                    ),
                    CallHistoryEntity(
                        callerName = "Vikram Mehta",
                        callerNumber = "+91 97654 22109",
                        simSlot = 2,
                        timestampLabel = "Yesterday, 06:40 PM",
                        dateGroup = "YESTERDAY",
                        direction = CallDirection.MISSED.name,
                        subtitle = "Missed call · Voice mail received",
                        createdAtEpochMs = now - 86_400_000
                    ),
                    CallHistoryEntity(
                        callerName = "Rohan Kulkarni",
                        callerNumber = "+91 98112 33445",
                        simSlot = 1,
                        timestampLabel = "Dec 05, 02:35 PM",
                        dateGroup = "EARLIER",
                        direction = CallDirection.OUTGOING.name,
                        subtitle = "Outgoing callback · 03:12",
                        createdAtEpochMs = now - 172_800_000
                    )
                )
            )

            db.activityLogDao().insertAll(
                listOf(
                    ActivityLogEntity(
                        status = ActivityStatus.SUCCESSFUL.name,
                        timestampLabel = "10:18:04 AM",
                        title = "Caller +91 98201 11420 detected",
                        description = "Matched rule: Office Hours VIP · SIM 1 (Airtel 5G) · Forwarding request submitted · Carrier response: Confirmed (200 OK).",
                        relatedRuleId = r1,
                        createdAtEpochMs = now - 60_000
                    ),
                    ActivityLogEntity(
                        status = ActivityStatus.PENDING.name,
                        timestampLabel = "09:42:19 AM",
                        title = "Forwarding update requested",
                        description = "Matched rule: Weekend Client Line · SIM 2 (Jio True5G) · Waiting for carrier USSD/IMS confirmation.",
                        relatedRuleId = r2,
                        createdAtEpochMs = now - 120_000
                    ),
                    ActivityLogEntity(
                        status = ActivityStatus.FAILED.name,
                        timestampLabel = "Yesterday, 08:05 PM",
                        title = "Carrier rejected forwarding request",
                        description = "Rule: After-Hours Support · SIM 1 · Carrier returned Error 403 (Conditional forwarding busy/unreachable).",
                        relatedRuleId = r3,
                        createdAtEpochMs = now - 86_400_000
                    ),
                    ActivityLogEntity(
                        status = ActivityStatus.UNSUPPORTED.name,
                        timestampLabel = "Yesterday, 06:40 PM",
                        title = "Voice mail integration unavailable",
                        description = "SIM 2 (Jio True5G) · Carrier does not support automatic in-app voicemail recording on this device.",
                        createdAtEpochMs = now - 90_000_000
                    )
                )
            )

            db.appSettingDao().put(AppSettingEntity(key = "last_backup", value = "Today"))
            db.appSettingDao().put(AppSettingEntity(key = "privacy_mode", value = "Local only"))
        }
    }
}
