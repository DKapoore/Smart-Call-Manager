package com.smartcallmanager.app

import android.app.Application
import com.smartcallmanager.app.audio.BeepToneGenerator
import com.smartcallmanager.app.audio.GreetingAudioRecorder
import com.smartcallmanager.app.audio.VoiceMessagePlayer
import com.smartcallmanager.app.data.preferences.AppPreferencesDataStore
import com.smartcallmanager.app.database.ScmDatabase
import com.smartcallmanager.app.permissions.PermissionManager
import com.smartcallmanager.app.repository.SmartCallRepository
import com.smartcallmanager.app.services.RuleScheduleWorker
import com.smartcallmanager.app.telephony.CarrierForwardingManager
import com.smartcallmanager.app.telephony.DualSimManager
import com.smartcallmanager.app.telephony.UnconfiguredTelephonyGateway

class SmartCallManagerApp : Application() {

    lateinit var database: ScmDatabase
        private set
    lateinit var preferencesDataStore: AppPreferencesDataStore
        private set
    lateinit var permissionManager: PermissionManager
        private set
    lateinit var dualSimManager: DualSimManager
        private set
    lateinit var repository: SmartCallRepository
        private set
    lateinit var greetingRecorder: GreetingAudioRecorder
        private set
    lateinit var voicePlayer: VoiceMessagePlayer
        private set
    lateinit var beepToneGenerator: BeepToneGenerator
        private set

    override fun onCreate() {
        super.onCreate()
        database = ScmDatabase.getInstance(this)
        preferencesDataStore = AppPreferencesDataStore(this)
        permissionManager = PermissionManager(this)
        dualSimManager = DualSimManager(this)

        val sipGateway = UnconfiguredTelephonyGateway()
        val carrierManager = CarrierForwardingManager(
            context = this,
            dualSimManager = dualSimManager,
            sipPbxGateway = sipGateway
        )

        repository = SmartCallRepository(
            db = database,
            prefs = preferencesDataStore,
            dualSimManager = dualSimManager,
            carrierForwardingManager = carrierManager,
            voicemailGateway = sipGateway
        )

        greetingRecorder = GreetingAudioRecorder(this)
        voicePlayer = VoiceMessagePlayer()
        beepToneGenerator = BeepToneGenerator()

        RuleScheduleWorker.schedulePeriodicCheck(this)
    }
}
