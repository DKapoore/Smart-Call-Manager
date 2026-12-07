package com.smartcallmanager.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.smartcallmanager.app.SmartCallManagerApp
import com.smartcallmanager.app.data.preferences.AppPreferences
import com.smartcallmanager.app.database.entity.ActivityLogEntity
import com.smartcallmanager.app.database.entity.AppSettingEntity
import com.smartcallmanager.app.database.entity.CallHistoryEntity
import com.smartcallmanager.app.database.entity.ForwardingRuleEntity
import com.smartcallmanager.app.database.entity.GreetingRecordingEntity
import com.smartcallmanager.app.database.entity.SimConfigurationEntity
import com.smartcallmanager.app.database.entity.VoiceMailSettingEntity
import com.smartcallmanager.app.database.entity.VoiceMessageEntity
import com.smartcallmanager.app.permissions.ScmPermissionItem
import com.smartcallmanager.app.telephony.CarrierForwardingResult
import com.smartcallmanager.app.utils.DialerUtils
import com.smartcallmanager.app.utils.PhoneNumberValidator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SmartCallUiState(
    val preferences: AppPreferences = AppPreferences(),
    val sims: List<SimConfigurationEntity> = emptyList(),
    val rules: List<ForwardingRuleEntity> = emptyList(),
    val voicemailSettings: List<VoiceMailSettingEntity> = emptyList(),
    val greetings: List<GreetingRecordingEntity> = emptyList(),
    val voiceMessages: List<VoiceMessageEntity> = emptyList(),
    val callHistory: List<CallHistoryEntity> = emptyList(),
    val activityLogs: List<ActivityLogEntity> = emptyList(),
    val appSettings: Map<String, String> = emptyMap(),
    val permissions: List<ScmPermissionItem> = emptyList(),
    val isSubmitting: Boolean = false,
    val selectedGreetingSim: Int = 1,
    val voicemailBackendNotice: String = ""
)

data class RecorderUiState(
    val isRecording: Boolean = false,
    val isPlayingPreview: Boolean = false,
    val elapsedSeconds: Int = 0,
    val waveformBars: List<Float> = listOf(0.3f, 0.6f, 0.85f, 0.5f, 0.75f, 0.4f, 0.65f, 0.25f, 0.45f, 0.3f),
    val recordedFilePath: String? = null
)

data class PlayerUiState(
    val activeMessageId: Long? = null,
    val isPlaying: Boolean = false,
    val currentSec: Int = 0,
    val playbackSpeed: Float = 1.0f
)

class SmartCallViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SmartCallManagerApp
    private val repo = app.repository

    private val _permissions = MutableStateFlow(app.permissionManager.getPermissionItems())
    private val _isSubmitting = MutableStateFlow(false)
    private val _selectedGreetingSim = MutableStateFlow(1)

    private val _recorderState = MutableStateFlow(RecorderUiState())
    val recorderState: StateFlow<RecorderUiState> = _recorderState.asStateFlow()

    private val _playerState = MutableStateFlow(PlayerUiState())
    val playerState: StateFlow<PlayerUiState> = _playerState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private var recordTickerJob: Job? = null
    private var playbackTickerJob: Job? = null

    private val coreDataFlow = combine(
        repo.preferencesFlow,
        repo.simsFlow,
        repo.rulesFlow,
        repo.voicemailSettingsFlow,
        repo.greetingsFlow
    ) { prefs, sims, rules, vmSettings, greetings ->
        CoreBundle(prefs, sims, rules, vmSettings, greetings)
    }

    private val logsDataFlow = combine(
        repo.voiceMessagesFlow,
        repo.callHistoryFlow,
        repo.activityLogsFlow,
        repo.appSettingsFlow
    ) { msgs, history, logs, appSettings ->
        LogsBundle(msgs, history, logs, appSettings)
    }

    val uiState: StateFlow<SmartCallUiState> = combine(
        coreDataFlow,
        logsDataFlow,
        _permissions,
        _isSubmitting,
        _selectedGreetingSim
    ) { core, logs, perms, submitting, selectedSim ->
        SmartCallUiState(
            preferences = core.prefs,
            sims = core.sims,
            rules = core.rules,
            voicemailSettings = core.vmSettings,
            greetings = core.greetings,
            voiceMessages = logs.messages,
            callHistory = logs.history,
            activityLogs = logs.activityLogs,
            appSettings = logs.appSettings.associate { it.key to it.value },
            permissions = perms,
            isSubmitting = submitting,
            selectedGreetingSim = selectedSim,
            voicemailBackendNotice = repo.voicemailGateway.statusSummary()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SmartCallUiState(
            permissions = app.permissionManager.getPermissionItems(),
            voicemailBackendNotice = repo.voicemailGateway.statusSummary()
        )
    )

    init {
        viewModelScope.launch {
            repo.refreshHardwareSimInfo()
        }
    }

    fun refreshPermissionsAndSims() {
        _permissions.value = app.permissionManager.getPermissionItems()
        viewModelScope.launch { repo.refreshHardwareSimInfo() }
    }

    fun setDarkTheme(isDark: Boolean) = viewModelScope.launch { repo.setDarkTheme(isDark) }
    fun completeOnboarding() = viewModelScope.launch { repo.setOnboardingCompleted(true) }
    fun setMasterAutomation(enabled: Boolean) = viewModelScope.launch {
        repo.setMasterAutomation(enabled)
        emitToast(if (enabled) "Call Automation active" else "Call Automation paused")
    }

    fun setAllCallsForwarding(enabled: Boolean) = viewModelScope.launch {
        if (_isSubmitting.value) return@launch
        _isSubmitting.value = true
        try {
            val result = repo.setAllCallsForwarding(enabled)
            emitToast(describeCarrierResult(result))
        } finally {
            _isSubmitting.value = false
        }
    }

    fun toggleSim(slot: Int, enabled: Boolean) = viewModelScope.launch {
        repo.toggleSim(slot, enabled)
        emitToast("SIM $slot ${if (enabled) "enabled" else "paused"}")
    }

    fun setDefaultSim(slot: Int) = viewModelScope.launch {
        repo.setDefaultSim(slot)
        emitToast("Default automation SIM set to SIM $slot")
    }

    fun saveForwardingRule(
        rule: ForwardingRuleEntity,
        onFinished: (CarrierForwardingResult) -> Unit
    ) = viewModelScope.launch {
        if (_isSubmitting.value) return@launch
        if (rule.name.isBlank()) {
            emitToast("Please enter a rule name.")
            return@launch
        }
        if (!PhoneNumberValidator.isValid(rule.callerNumber)) {
            emitToast("Enter a valid incoming caller number.")
            return@launch
        }
        if (!PhoneNumberValidator.isValid(rule.destinationNumber)) {
            emitToast("Enter a valid forwarding destination number.")
            return@launch
        }
        _isSubmitting.value = true
        try {
            val result = repo.saveAndSubmitRule(rule)
            emitToast(describeCarrierResult(result))
            onFinished(result)
        } finally {
            _isSubmitting.value = false
        }
    }

    fun toggleRule(rule: ForwardingRuleEntity) = viewModelScope.launch {
        repo.toggleRule(rule)
        emitToast("\"${rule.name}\" ${if (!rule.isEnabled) "enabled" else "paused"}")
    }

    fun retryRule(rule: ForwardingRuleEntity) = viewModelScope.launch {
        if (_isSubmitting.value) return@launch
        _isSubmitting.value = true
        try {
            val result = repo.retryRule(rule)
            emitToast(describeCarrierResult(result))
        } finally {
            _isSubmitting.value = false
        }
    }

    fun deleteRule(id: Long) = viewModelScope.launch {
        repo.deleteRule(id)
        emitToast("Forwarding rule deleted")
    }

    fun selectGreetingSim(simSlot: Int) {
        _selectedGreetingSim.value = simSlot
    }

    fun updateVoiceMailSetting(setting: VoiceMailSettingEntity) = viewModelScope.launch {
        repo.updateVoiceMailSetting(setting)
    }

    fun previewBeepSound(option: String) {
        app.beepToneGenerator.playPreview(option)
        emitToast("Playing \"$option\"")
    }

    // --- Greeting Recording (real MediaRecorder in app-private storage) ---

    fun startGreetingRecording(simSlot: Int) {
        if (!app.permissionManager.hasPermission(android.Manifest.permission.RECORD_AUDIO)) {
            emitToast("Grant Microphone permission first to record a greeting.")
            return
        }
        val res = app.greetingRecorder.startRecording(simSlot)
        res.onSuccess { file ->
            _recorderState.value = RecorderUiState(
                isRecording = true,
                elapsedSeconds = 0,
                recordedFilePath = file.absolutePath
            )
            recordTickerJob?.cancel()
            recordTickerJob = viewModelScope.launch {
                var ticks = 0
                while (true) {
                    delay(200)
                    ticks++
                    val amp = app.greetingRecorder.readNormalizedAmplitude()
                    val currentBars = _recorderState.value.waveformBars.drop(1) + amp
                    _recorderState.value = _recorderState.value.copy(
                        elapsedSeconds = ticks / 5,
                        waveformBars = currentBars
                    )
                }
            }
        }.onFailure {
            emitToast("Could not start microphone recorder: ${it.message}")
        }
    }

    fun stopGreetingRecording() {
        recordTickerJob?.cancel()
        val file = app.greetingRecorder.stopRecording()
        _recorderState.value = _recorderState.value.copy(
            isRecording = false,
            recordedFilePath = file?.absolutePath ?: _recorderState.value.recordedFilePath
        )
    }

    fun previewGreeting(simSlot: Int) {
        val current = _recorderState.value
        if (current.isPlayingPreview) {
            app.voicePlayer.release()
            _recorderState.value = current.copy(isPlayingPreview = false)
            return
        }
        val path = current.recordedFilePath
            ?: uiState.value.greetings.firstOrNull { it.simSlot == simSlot }?.filePath
        if (path == null) {
            emitToast("Record a greeting first to play audio preview.")
            return
        }
        app.voicePlayer.playFile(path, 1.0f) {
            _recorderState.value = _recorderState.value.copy(isPlayingPreview = false)
        }.onSuccess {
            _recorderState.value = current.copy(isPlayingPreview = true)
        }.onFailure {
            emitToast(it.message ?: "No recorded greeting audio yet.")
        }
    }

    fun resetGreetingRecording() {
        recordTickerJob?.cancel()
        app.greetingRecorder.stopRecording()
        app.voicePlayer.release()
        _recorderState.value = RecorderUiState()
    }

    fun saveGreeting(simSlot: Int, scriptText: String) = viewModelScope.launch {
        if (_recorderState.value.isRecording) stopGreetingRecording()
        val state = _recorderState.value
        repo.saveGreeting(
            simSlot = simSlot,
            scriptText = scriptText.trim(),
            filePath = state.recordedFilePath,
            durationSec = state.elapsedSeconds.coerceAtLeast(1),
            isCustom = state.recordedFilePath != null
        )
        emitToast("Greeting saved locally for SIM $simSlot")
    }

    fun deleteGreeting(simSlot: Int) = viewModelScope.launch {
        app.greetingRecorder.deleteGreeting(simSlot)
        val defaultScript = if (simSlot == 1) {
            "Hello, abhi main available nahi hoon. Kripya beep ke baad apna message chhodein. Main aapko jald hi call back karunga. Thank you."
        } else {
            "Hi, you have reached my personal SIM 2 line. Please leave a message after the beep and I will call you back."
        }
        repo.saveGreeting(simSlot, defaultScript, null, 14, false)
        emitToast("SIM $simSlot greeting reset to default")
    }

    // --- Voice Message Inbox Player ---

    fun selectVoiceMessage(message: VoiceMessageEntity) {
        if (_playerState.value.activeMessageId == message.id) return
        stopVoicePlayback()
        _playerState.value = PlayerUiState(
            activeMessageId = message.id,
            isPlaying = false,
            currentSec = 0,
            playbackSpeed = _playerState.value.playbackSpeed
        )
    }

    fun toggleVoicePlayback(message: VoiceMessageEntity) {
        val current = _playerState.value
        if (current.activeMessageId == message.id && current.isPlaying) {
            app.voicePlayer.pause()
            playbackTickerJob?.cancel()
            _playerState.value = current.copy(isPlaying = false)
            return
        }

        if (message.isUnread) {
            viewModelScope.launch { repo.setVoiceMessageRead(message.id, unread = false) }
        }

        val speed = current.playbackSpeed
        val hasRealAudio = message.audioFilePath != null
        if (hasRealAudio) {
            app.voicePlayer.playFile(message.audioFilePath!!, speed) {
                playbackTickerJob?.cancel()
                _playerState.value = _playerState.value.copy(isPlaying = false, currentSec = 0)
            }
        } else {
            emitToast("Demo voicemail entry (no live carrier VVM audio file attached).")
        }

        _playerState.value = current.copy(
            activeMessageId = message.id,
            isPlaying = true
        )
        playbackTickerJob?.cancel()
        playbackTickerJob = viewModelScope.launch {
            while (true) {
                delay((1000f / _playerState.value.playbackSpeed).toLong().coerceAtLeast(250L))
                val nextSec = _playerState.value.currentSec + 1
                if (nextSec >= message.durationSec) {
                    _playerState.value = _playerState.value.copy(isPlaying = false, currentSec = 0)
                    break
                } else {
                    _playerState.value = _playerState.value.copy(currentSec = nextSec)
                }
            }
        }
    }

    fun seekVoicePlayback(deltaSec: Int, maxDurationSec: Int) {
        app.voicePlayer.seekByMs(deltaSec * 1000)
        val next = (_playerState.value.currentSec + deltaSec).coerceIn(0, maxDurationSec)
        _playerState.value = _playerState.value.copy(currentSec = next)
    }

    fun seekVoicePlaybackTo(sec: Int, maxDurationSec: Int) {
        app.voicePlayer.seekToMs(sec * 1000)
        _playerState.value = _playerState.value.copy(currentSec = sec.coerceIn(0, maxDurationSec))
    }

    fun cyclePlaybackSpeed() {
        val next = when (_playerState.value.playbackSpeed) {
            1.0f -> 1.5f
            1.5f -> 2.0f
            else -> 1.0f
        }
        app.voicePlayer.setSpeed(next)
        _playerState.value = _playerState.value.copy(playbackSpeed = next)
    }

    fun stopVoicePlayback() {
        playbackTickerJob?.cancel()
        app.voicePlayer.release()
        _playerState.value = _playerState.value.copy(isPlaying = false)
    }

    fun toggleMessageRead(message: VoiceMessageEntity) = viewModelScope.launch {
        repo.setVoiceMessageRead(message.id, !message.isUnread)
    }

    fun toggleMessageImportant(message: VoiceMessageEntity) = viewModelScope.launch {
        repo.setVoiceMessageImportant(message.id, !message.isImportant)
    }

    fun deleteVoiceMessage(id: Long) = viewModelScope.launch {
        if (_playerState.value.activeMessageId == id) stopVoicePlayback()
        repo.deleteVoiceMessage(id)
        emitToast("Voice message deleted")
    }

    fun callBackNumber(callerName: String, phoneNumber: String, simSlot: Int) {
        val launched = DialerUtils.openDialer(app, phoneNumber)
        if (launched) {
            viewModelScope.launch {
                repo.logOutgoingCallback(callerName, phoneNumber, simSlot)
            }
        } else {
            emitToast("Could not open Android dialer on this device.")
        }
    }

    fun runLocalBackup() = viewModelScope.launch {
        repo.recordBackupTimestamp()
        emitToast("Local settings snapshot saved on device")
    }

    fun recordingStorageLabel(): String {
        val mb = app.greetingRecorder.totalStorageBytes() / (1024.0 * 1024.0)
        return String.format(java.util.Locale.US, "%.1f MB", if (mb < 0.1) 0.1 else mb)
    }

    private fun describeCarrierResult(result: CarrierForwardingResult): String = when (result) {
        is CarrierForwardingResult.Confirmed -> result.carrierMessage
        is CarrierForwardingResult.Pending -> result.reason
        is CarrierForwardingResult.Rejected -> result.reason
        is CarrierForwardingResult.Unsupported -> result.reason
    }

    fun emitToast(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    override fun onCleared() {
        super.onCleared()
        recordTickerJob?.cancel()
        playbackTickerJob?.cancel()
        app.greetingRecorder.stopRecording()
        app.voicePlayer.release()
    }

    private data class CoreBundle(
        val prefs: AppPreferences,
        val sims: List<SimConfigurationEntity>,
        val rules: List<ForwardingRuleEntity>,
        val vmSettings: List<VoiceMailSettingEntity>,
        val greetings: List<GreetingRecordingEntity>
    )

    private data class LogsBundle(
        val messages: List<VoiceMessageEntity>,
        val history: List<CallHistoryEntity>,
        val activityLogs: List<ActivityLogEntity>,
        val appSettings: List<AppSettingEntity>
    )
}
