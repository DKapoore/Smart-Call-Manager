package com.smartcallmanager.app.screens

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Voicemail
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smartcallmanager.app.components.ScmAppShellHeader
import com.smartcallmanager.app.components.ScmConfirmDialog
import com.smartcallmanager.app.components.ScmEmptyStateCard
import com.smartcallmanager.app.components.ScmSimBadge
import com.smartcallmanager.app.components.ScmStatusChip
import com.smartcallmanager.app.components.ScmSubScreenHeader
import com.smartcallmanager.app.components.ScmSwitch
import com.smartcallmanager.app.database.entity.VoiceMailSettingEntity
import com.smartcallmanager.app.database.entity.VoiceMessageEntity
import com.smartcallmanager.app.presentation.theme.DarkOnPrimaryContainer
import com.smartcallmanager.app.presentation.theme.DarkPrimaryContainer
import com.smartcallmanager.app.presentation.theme.LocalScmColors
import com.smartcallmanager.app.presentation.theme.MonoMdStyle
import com.smartcallmanager.app.presentation.theme.MonoSmStyle
import com.smartcallmanager.app.utils.TimeFormatter
import com.smartcallmanager.app.viewmodel.PlayerUiState
import com.smartcallmanager.app.viewmodel.RecorderUiState
import com.smartcallmanager.app.viewmodel.SmartCallUiState

private val BEEP_OPTIONS = listOf(
    "Classic Tone (800 Hz)",
    "Soft Chime (520 Hz)",
    "Double Beep (1000 Hz)"
)

@Composable
fun VoiceMailSettingsScreen(
    uiState: SmartCallUiState,
    recorderState: RecorderUiState,
    onSelectGreetingSim: (Int) -> Unit,
    onUpdateVoiceMailSetting: (VoiceMailSettingEntity) -> Unit,
    onPreviewBeep: (String) -> Unit,
    onPreviewGreeting: (Int) -> Unit,
    onDeleteGreeting: (Int) -> Unit,
    onOpenGreetingRecorder: () -> Unit,
    onOpenInbox: () -> Unit
) {
    val scm = LocalScmColors.current
    val selectedSim = uiState.selectedGreetingSim
    val setting = uiState.voicemailSettings.firstOrNull { it.simSlot == selectedSim }
        ?: VoiceMailSettingEntity(simSlot = selectedSim)
    val greeting = uiState.greetings.firstOrNull { it.simSlot == selectedSim }
    val simConfig = uiState.sims.firstOrNull { it.simSlot == selectedSim }
    val unreadCount = uiState.voiceMessages.count { it.isUnread }

    var beepMenuExpanded by remember { mutableStateOf(false) }
    var showDeleteGreetingDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmAppShellHeader(
            title = "Voice Mail Settings",
            icon = Icons.Filled.Voicemail,
            actions = {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clickable(onClick = onOpenInbox)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Inbox,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Inbox ($unreadCount)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SIM 1 / SIM 2 selector bar (separate voicemail & greeting per SIM)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(1, 2).forEach { slot ->
                    val isSelected = selectedSim == slot
                    val carrierLabel = uiState.sims.firstOrNull { it.simSlot == slot }?.shortCarrierName
                        ?: "SIM $slot"
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else scm.cardSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clickable { onSelectGreetingSim(slot) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SIM $slot · $carrierLabel",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Honest Android Telephony / SIP Backend Notice
            Surface(
                color = scm.warningContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = scm.onWarningContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Carrier / SIP Voicemail Integration Required",
                            style = MaterialTheme.typography.labelMedium,
                            color = scm.onWarningContainer
                        )
                        Text(
                            text = uiState.voicemailBackendNotice.ifBlank {
                                "Android does not allow third-party apps to answer cellular calls and capture remote caller audio directly. Local greeting recording & preview work on-device; live caller voicemail requires Carrier VVM or a SIP/PBX backend."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = scm.onWarningContainer
                        )
                    }
                }
            }

            // Master Voice Mail Card
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Enable Voice Mail",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                ScmSimBadge(simSlot = selectedSim)
                            }
                            Text(
                                text = "Configure greeting, beep & voicemail routing for SIM $selectedSim",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ScmSwitch(
                            checked = setting.isEnabled,
                            onCheckedChange = {
                                onUpdateVoiceMailSetting(setting.copy(isEnabled = it))
                            }
                        )
                    }

                    if (simConfig != null && !simConfig.voicemailSupported) {
                        Surface(
                            color = scm.unsupportedContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = scm.onUnsupportedContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${simConfig.carrierName} SIM $selectedSim does not advertise Carrier Visual Voicemail. Connect a SIP/PBX endpoint for live caller capture.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scm.onUnsupportedContainer
                                )
                            }
                        }
                    }
                }
            }

            // Greeting Message Card
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Greeting Message",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (greeting?.isCustomRecorded == true) {
                                    "Custom audio recorded (${TimeFormatter.formatDuration(greeting.durationSec)})"
                                } else {
                                    "Default script · No custom audio recorded yet"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ScmStatusChip(
                            text = if (greeting?.isCustomRecorded == true) "Recorded" else "Script Only",
                            backgroundColor = if (greeting?.isCustomRecorded == true) scm.successContainer else scm.subtleSurface,
                            contentColor = if (greeting?.isCustomRecorded == true) scm.onSuccessContainer else MaterialTheme.colorScheme.primary
                        )
                    }

                    // Script Blockquote
                    Surface(
                        color = scm.subtleSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "\"${greeting?.scriptText ?: "Hello, abhi main available nahi hoon. Kripya beep ke baad apna message chhodein."}\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenGreetingRecorder,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (greeting?.isCustomRecorded == true) "Replace" else "Record",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        OutlinedButton(
                            onClick = { onPreviewGreeting(selectedSim) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                        ) {
                            Icon(
                                imageVector = if (recorderState.isPlayingPreview) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (recorderState.isPlayingPreview) "Stop" else "Preview",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        IconButton(
                            onClick = { showDeleteGreetingDialog = true },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Reset greeting",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Beep Settings Card
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Beep Tone After Greeting",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Signal callers when recording begins",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ScmSwitch(
                            checked = setting.beepEnabled,
                            onCheckedChange = {
                                onUpdateVoiceMailSetting(setting.copy(beepEnabled = it))
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = scm.subtleSurface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .clickable { beepMenuExpanded = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = setting.beepSound,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = beepMenuExpanded,
                                onDismissRequest = { beepMenuExpanded = false }
                            ) {
                                BEEP_OPTIONS.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            beepMenuExpanded = false
                                            onUpdateVoiceMailSetting(setting.copy(beepSound = option))
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { onPreviewBeep(setting.beepSound) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Test", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Recording Duration & Triggers Card
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Recording Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Max Recording Duration",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(30, 60, 120).forEach { seconds ->
                                val selected = setting.maxDurationSec == seconds
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else scm.subtleSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clickable {
                                            onUpdateVoiceMailSetting(setting.copy(maxDurationSec = seconds))
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${seconds}s",
                                            style = MonoMdStyle,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Stop on Silence",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Trim trailing silence automatically",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ScmSwitch(
                            checked = setting.autoStopRecording,
                            onCheckedChange = {
                                onUpdateVoiceMailSetting(setting.copy(autoStopRecording = it))
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Schedule-Based Activation",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Activate only during off-hours schedule",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ScmSwitch(
                            checked = setting.scheduleBasedActivation,
                            onCheckedChange = {
                                onUpdateVoiceMailSetting(setting.copy(scheduleBasedActivation = it))
                            }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Caller Trigger Mode",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "ALL_CALLERS" to "All Callers",
                                "SELECTED_NUMBERS" to "Selected Numbers"
                            ).forEach { (mode, label) ->
                                val selected = setting.triggerMode == mode
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else scm.subtleSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clickable {
                                            onUpdateVoiceMailSetting(setting.copy(triggerMode = mode))
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showDeleteGreetingDialog) {
        ScmConfirmDialog(
            title = "Reset SIM $selectedSim Greeting?",
            description = "This removes your locally recorded greeting audio for SIM $selectedSim and restores the default script.",
            confirmText = "Reset Greeting",
            isDestructive = true,
            onDismiss = { showDeleteGreetingDialog = false },
            onConfirm = {
                showDeleteGreetingDialog = false
                onDeleteGreeting(selectedSim)
            }
        )
    }
}

@Composable
fun GreetingRecordingScreen(
    uiState: SmartCallUiState,
    recorderState: RecorderUiState,
    onStartRecording: (Int) -> Unit,
    onStopRecording: () -> Unit,
    onPreviewGreeting: (Int) -> Unit,
    onResetRecording: () -> Unit,
    onSaveGreeting: (Int, String) -> Unit,
    onPermissionUpdated: () -> Unit,
    onBack: () -> Unit
) {
    val scm = LocalScmColors.current
    val simSlot = uiState.selectedGreetingSim
    val existingGreeting = uiState.greetings.firstOrNull { it.simSlot == simSlot }
    var scriptText by rememberSaveable(simSlot) {
        mutableStateOf(
            existingGreeting?.scriptText
                ?: "Hello, abhi main available nahi hoon. Kripya beep ke baad apna message chhodein. Main aapko jald hi call back karunga. Thank you."
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionUpdated()
        if (granted) {
            onStartRecording(simSlot)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmSubScreenHeader(
            title = "Record Greeting",
            onBack = {
                if (recorderState.isRecording) onStopRecording()
                onBack()
            },
            trailing = {
                ScmSimBadge(simSlot = simSlot)
                Spacer(modifier = Modifier.width(8.dp))
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dark Waveform Recording Studio Card
            Surface(
                color = scm.darkHeroCard,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ScmStatusChip(
                        text = when {
                            recorderState.isRecording -> "RECORDING LIVE MIC"
                            recorderState.isPlayingPreview -> "PLAYING PREVIEW"
                            recorderState.recordedFilePath != null -> "AUDIO READY"
                            else -> "READY TO RECORD"
                        },
                        backgroundColor = if (recorderState.isRecording) {
                            MaterialTheme.colorScheme.error
                        } else {
                            DarkPrimaryContainer
                        },
                        contentColor = Color.White,
                        icon = Icons.Filled.GraphicEq
                    )

                    Text(
                        text = TimeFormatter.formatDuration(recorderState.elapsedSeconds),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = MonoMdStyle.fontFamily
                        ),
                        color = scm.darkHeroOnSurface
                    )

                    // Live amplitude waveform bars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        recorderState.waveformBars.forEach { level ->
                            val barHeight = (14f + level.coerceIn(0.1f, 1f) * 52f).dp
                            Box(
                                modifier = Modifier
                                    .width(8.dp)
                                    .height(barHeight)
                                    .clip(CircleShape)
                                    .background(
                                        if (recorderState.isRecording) MaterialTheme.colorScheme.error
                                        else DarkPrimaryContainer
                                    )
                            )
                        }
                    }

                    // Studio Controls: Preview | Record/Stop | Reset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { onPreviewGreeting(simSlot) },
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(scm.darkHeroOutline.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = if (recorderState.isPlayingPreview) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = "Preview",
                                    tint = scm.darkHeroOnSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Preview",
                                style = MaterialTheme.typography.labelSmall,
                                color = scm.darkHeroOnVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    if (recorderState.isRecording) {
                                        onStopRecording()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (recorderState.isRecording) MaterialTheme.colorScheme.error
                                        else DarkPrimaryContainer
                                    )
                            ) {
                                Icon(
                                    imageVector = if (recorderState.isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                                    contentDescription = if (recorderState.isRecording) "Stop recording" else "Start recording",
                                    tint = DarkOnPrimaryContainer,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (recorderState.isRecording) "Stop" else "Record",
                                style = MaterialTheme.typography.labelMedium,
                                color = scm.darkHeroOnSurface
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = onResetRecording,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(scm.darkHeroOutline.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Reset",
                                    tint = scm.darkHeroOnSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelSmall,
                                color = scm.darkHeroOnVariant
                            )
                        }
                    }
                }
            }

            // Editable Teleprompter / Sample Script Card
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Greeting Script (SIM $simSlot)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Read aloud while recording. Saved locally in app-private storage (never uploaded).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = scriptText,
                        onValueChange = { scriptText = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }
            }

            // Footer Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onResetRecording()
                        onBack()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(text = "Discard", style = MaterialTheme.typography.labelLarge)
                }

                Button(
                    onClick = {
                        onSaveGreeting(simSlot, scriptText)
                        onBack()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text(text = "Save Greeting", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun VoiceMessageInboxScreen(
    uiState: SmartCallUiState,
    playerState: PlayerUiState,
    onSelectMessage: (VoiceMessageEntity) -> Unit,
    onTogglePlayback: (VoiceMessageEntity) -> Unit,
    onSeekDelta: (Int, Int) -> Unit,
    onSeekTo: (Int, Int) -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleRead: (VoiceMessageEntity) -> Unit,
    onToggleImportant: (VoiceMessageEntity) -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onCallBack: (String, String, Int) -> Unit,
    onBack: () -> Unit
) {
    val scm = LocalScmColors.current
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf("ALL") }
    var deleteCandidate by remember { mutableStateOf<VoiceMessageEntity?>(null) }

    val unreadCount = uiState.voiceMessages.count { it.isUnread }

    val filtered = remember(uiState.voiceMessages, searchQuery, activeFilter) {
        uiState.voiceMessages.filter { msg ->
            val matchesFilter = when (activeFilter) {
                "UNREAD" -> msg.isUnread
                "SIM1" -> msg.simSlot == 1
                "SIM2" -> msg.simSlot == 2
                "IMPORTANT" -> msg.isImportant
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                msg.callerName.lowercase().contains(q) ||
                msg.callerNumber.lowercase().contains(q) ||
                msg.transcriptPreview.lowercase().contains(q)
            matchesFilter && matchesSearch
        }
    }

    LaunchedEffect(filtered) {
        if (playerState.activeMessageId == null && filtered.isNotEmpty()) {
            onSelectMessage(filtered.first())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmSubScreenHeader(
            title = "Voice Mail Inbox",
            onBack = onBack,
            trailing = {
                ScmStatusChip(
                    text = "$unreadCount Unread",
                    backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Honest Demo / Carrier VVM Disclosure Banner
            Surface(
                color = scm.warningContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = scm.onWarningContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Demo / Unconfigured Backend Mode: Entries marked \"Demo Sample\" preview the inbox player UI. Connect Carrier Visual Voicemail or a SIP/PBX server to receive live caller voicemail audio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scm.onWarningContainer
                    )
                }
            }

            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search caller, number or transcript…") },
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "All Messages",
                    "UNREAD" to "Unread",
                    "SIM1" to "SIM 1",
                    "SIM2" to "SIM 2",
                    "IMPORTANT" to "Important"
                ).forEach { (key, label) ->
                    val selected = activeFilter == key
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else scm.cardSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .clickable { activeFilter = key }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                ScmEmptyStateCard(
                    icon = Icons.Filled.Voicemail,
                    title = "No voice messages match",
                    description = "Try clearing your search or switching inbox filters.",
                    ctaLabel = "Show All Messages",
                    onCtaClick = {
                        searchQuery = ""
                        activeFilter = "ALL"
                    }
                )
            } else {
                filtered.forEach { message ->
                    val isExpanded = playerState.activeMessageId == message.id
                    val isThisPlaying = isExpanded && playerState.isPlaying
                    val currentSec = if (isExpanded) playerState.currentSec else 0

                    Surface(
                        color = scm.cardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            if (isExpanded) 1.5.dp else 1.dp,
                            if (isExpanded) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMessage(message) }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Top Caller Metadata Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (message.isUnread) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary)
                                            )
                                        }
                                        Text(
                                            text = message.callerName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        ScmSimBadge(simSlot = message.simSlot)
                                    }
                                    Text(
                                        text = "${message.callerNumber} · ${message.timestampLabel}",
                                        style = MonoSmStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = TimeFormatter.formatDuration(message.durationSec),
                                        style = MonoSmStyle,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (message.sourceType == "DEMO_SAMPLE") {
                                        Text(
                                            text = "Demo Sample",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = scm.warning
                                        )
                                    }
                                }
                            }

                            if (message.transcriptPreview.isNotBlank()) {
                                Text(
                                    text = message.transcriptPreview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = if (isExpanded) 5 else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Integrated Audio Player (Expanded)
                            if (isExpanded) {
                                Surface(
                                    color = scm.subtleSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Slider(
                                            value = currentSec.toFloat(),
                                            onValueChange = { onSeekTo(it.toInt(), message.durationSec) },
                                            valueRange = 0f..message.durationSec.coerceAtLeast(1).toFloat(),
                                            colors = SliderDefaults.colors(
                                                thumbColor = MaterialTheme.colorScheme.primary,
                                                activeTrackColor = MaterialTheme.colorScheme.primaryContainer
                                            )
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = TimeFormatter.formatDuration(currentSec),
                                                style = MonoSmStyle,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = TimeFormatter.formatDuration(message.durationSec),
                                                style = MonoSmStyle,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Speed Cycle Button
                                            TextButton(onClick = onCycleSpeed) {
                                                val speedLabel = if (playerState.playbackSpeed == 1.0f) "1x"
                                                else "${playerState.playbackSpeed}x"
                                                Text(
                                                    text = speedLabel,
                                                    style = MonoMdStyle,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                IconButton(onClick = { onSeekDelta(-10, message.durationSec) }) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Replay10,
                                                        contentDescription = "Rewind 10 seconds",
                                                        tint = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onTogglePlayback(message) },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                                ) {
                                                    Icon(
                                                        imageVector = if (isThisPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                        contentDescription = if (isThisPlaying) "Pause" else "Play",
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                                IconButton(onClick = { onSeekDelta(10, message.durationSec) }) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Forward10,
                                                        contentDescription = "Forward 10 seconds",
                                                        tint = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }

                                            IconButton(onClick = { onToggleImportant(message) }) {
                                                Icon(
                                                    imageVector = if (message.isImportant) Icons.Filled.Star else Icons.Filled.StarBorder,
                                                    contentDescription = "Toggle important",
                                                    tint = if (message.isImportant) scm.warning
                                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                // 4 Action Buttons: Call Back, Read/Unread, Share, Delete
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onCallBack(message.callerName, message.callerNumber, message.simSlot)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 42.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Call Back", style = MaterialTheme.typography.labelMedium)
                                    }

                                    IconButton(
                                        onClick = { onToggleRead(message) },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(scm.subtleSurface)
                                    ) {
                                        Icon(
                                            imageVector = if (message.isUnread) Icons.Filled.MarkEmailRead else Icons.Filled.MarkEmailUnread,
                                            contentDescription = "Toggle read status",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_SUBJECT,
                                                    "Voice Message from ${message.callerName}"
                                                )
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "Voicemail from ${message.callerName} (${message.callerNumber}) on SIM ${message.simSlot} at ${message.timestampLabel}:\n${message.transcriptPreview}"
                                                )
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share Voice Message"))
                                        },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(scm.subtleSurface)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = "Share message",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { deleteCandidate = message },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.errorContainer)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete message",
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    deleteCandidate?.let { msg ->
        ScmConfirmDialog(
            title = "Delete Voice Message?",
            description = "Permanently remove the voice message from ${msg.callerName} (${msg.callerNumber})?",
            confirmText = "Delete",
            isDestructive = true,
            onDismiss = { deleteCandidate = null },
            onConfirm = {
                onDeleteMessage(msg.id)
                deleteCandidate = null
            }
        )
    }
}
