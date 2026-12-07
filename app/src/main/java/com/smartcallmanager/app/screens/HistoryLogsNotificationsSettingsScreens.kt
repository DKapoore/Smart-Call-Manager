package com.smartcallmanager.app.screens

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
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.material.icons.filled.CallMissed
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneForwarded
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Voicemail
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smartcallmanager.app.components.ScmAppShellHeader
import com.smartcallmanager.app.components.ScmEmptyStateCard
import com.smartcallmanager.app.components.ScmSimBadge
import com.smartcallmanager.app.components.ScmStatusChip
import com.smartcallmanager.app.components.ScmSubScreenHeader
import com.smartcallmanager.app.database.entity.ActivityStatus
import com.smartcallmanager.app.database.entity.CallDirection
import com.smartcallmanager.app.database.entity.ForwardingRuleEntity
import com.smartcallmanager.app.navigation.Screen
import com.smartcallmanager.app.presentation.theme.LocalScmColors
import com.smartcallmanager.app.presentation.theme.MonoSmStyle
import com.smartcallmanager.app.viewmodel.SmartCallUiState

@Composable
fun CallHistoryScreen(
    uiState: SmartCallUiState,
    onCallBack: (String, String, Int) -> Unit,
    onOpenActivityLogs: () -> Unit
) {
    val scm = LocalScmColors.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var dateFilter by rememberSaveable { mutableStateOf("ALL") }

    val filtered = remember(uiState.callHistory, searchQuery, dateFilter) {
        uiState.callHistory.filter { item ->
            val matchesDate = dateFilter == "ALL" || item.dateGroup == dateFilter
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                item.callerName.lowercase().contains(q) ||
                item.callerNumber.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q)
            matchesDate && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmAppShellHeader(
            title = "Call History",
            icon = Icons.Filled.History,
            actions = {
                TextButton(onClick = onOpenActivityLogs) {
                    Text(
                        text = "Activity Logs",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search caller name, number or rule…") },
                leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "All Dates",
                    "TODAY" to "Today",
                    "YESTERDAY" to "Yesterday",
                    "EARLIER" to "Earlier"
                ).forEach { (key, label) ->
                    val selected = dateFilter == key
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
                            .clickable { dateFilter = key }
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
                    icon = Icons.Filled.History,
                    title = "No call history found",
                    description = "Adjust your search query or date filter to view recent automation activity.",
                    ctaLabel = "Reset Filters",
                    onCtaClick = {
                        searchQuery = ""
                        dateFilter = "ALL"
                    }
                )
            } else {
                filtered.forEach { call ->
                    val (dirIcon, dirBg, dirTint) = when (call.direction) {
                        CallDirection.FORWARDED.name -> Triple(
                            Icons.Filled.PhoneForwarded,
                            scm.successContainer,
                            scm.onSuccessContainer
                        )
                        CallDirection.MISSED.name -> Triple(
                            Icons.Filled.CallMissed,
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.onErrorContainer
                        )
                        else -> Triple(
                            Icons.Filled.CallMade,
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.primary
                        )
                    }

                    Surface(
                        color = scm.cardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(dirBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = dirIcon,
                                    contentDescription = call.direction,
                                    tint = dirTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = call.callerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    ScmSimBadge(simSlot = call.simSlot)
                                }
                                Text(
                                    text = "${call.callerNumber} · ${call.timestampLabel}",
                                    style = MonoSmStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = call.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(
                                onClick = {
                                    onCallBack(call.callerName, call.callerNumber, call.simSlot)
                                },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = "Call back ${call.callerName}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun AutomationActivityLogsScreen(
    uiState: SmartCallUiState,
    onRetryRule: (ForwardingRuleEntity) -> Unit,
    onBack: () -> Unit
) {
    val scm = LocalScmColors.current
    var statusFilter by rememberSaveable { mutableStateOf("ALL") }

    val filtered = remember(uiState.activityLogs, statusFilter) {
        if (statusFilter == "ALL") uiState.activityLogs
        else uiState.activityLogs.filter { it.status == statusFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmSubScreenHeader(title = "Automation Activity Logs", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "All",
                    ActivityStatus.SUCCESSFUL.name to "Successful",
                    ActivityStatus.PENDING.name to "Pending",
                    ActivityStatus.FAILED.name to "Failed",
                    ActivityStatus.UNSUPPORTED.name to "Unsupported"
                ).forEach { (key, label) ->
                    val selected = statusFilter == key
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
                            .clickable { statusFilter = key }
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
                    icon = Icons.Filled.History,
                    title = "No logs in this category",
                    description = "Carrier USSD responses, rule checks, and voicemail backend events appear here."
                )
            } else {
                filtered.forEach { log ->
                    val (chipLabel, chipBg, chipFg, chipIcon) = when (log.status) {
                        ActivityStatus.SUCCESSFUL.name -> Quadruple(
                            "Successful", scm.successContainer, scm.onSuccessContainer, Icons.Filled.CheckCircle
                        )
                        ActivityStatus.PENDING.name -> Quadruple(
                            "Pending", scm.warningContainer, scm.onWarningContainer, Icons.Filled.Sync
                        )
                        ActivityStatus.FAILED.name -> Quadruple(
                            "Failed",
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.onErrorContainer,
                            Icons.Filled.Error
                        )
                        else -> Quadruple(
                            "Unsupported",
                            scm.unsupportedContainer,
                            scm.onUnsupportedContainer,
                            Icons.Filled.Warning
                        )
                    }

                    val relatedRule = log.relatedRuleId?.let { rid ->
                        uiState.rules.firstOrNull { it.id == rid }
                    }

                    Surface(
                        color = scm.cardSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ScmStatusChip(
                                    text = chipLabel,
                                    backgroundColor = chipBg,
                                    contentColor = chipFg,
                                    icon = chipIcon
                                )
                                Text(
                                    text = log.timestampLabel,
                                    style = MonoSmStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = log.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = log.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (log.status == ActivityStatus.FAILED.name && relatedRule != null) {
                                OutlinedButton(
                                    onClick = { onRetryRule(relatedRule) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.heightIn(min = 38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Retry Rule Check", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun NotificationsScreen(
    uiState: SmartCallUiState,
    onNavigate: (String) -> Unit,
    onEmitToast: (String) -> Unit,
    onBack: () -> Unit
) {
    val scm = LocalScmColors.current
    var allMarkedRead by rememberSaveable { mutableStateOf(false) }

    val unreadVoicemails = uiState.voiceMessages.count { it.isUnread }
    val failedLogs = uiState.activityLogs.count { it.status == ActivityStatus.FAILED.name }

    val alerts = remember(unreadVoicemails, failedLogs, allMarkedRead) {
        listOf(
            NotificationItem(
                id = "vm_unread",
                title = if (unreadVoicemails > 0) "$unreadVoicemails Unread Voice Messages" else "Voice Mail Inbox Up to Date",
                body = "Review caller messages, playback transcripts, or return missed calls via Android Dialer.",
                time = "Today · SIM 1",
                isUnread = !allMarkedRead && unreadVoicemails > 0,
                icon = Icons.Filled.Voicemail,
                targetRoute = Screen.VoiceMessageInbox.route,
                cta = "Open Inbox"
            ),
            NotificationItem(
                id = "carrier_warn",
                title = "Carrier Forwarding Check Notice",
                body = if (failedLogs > 0) "$failedLogs carrier operation(s) returned rejected or unsupported status. Review logs or retry."
                else "All recent carrier checks are logged transparently in Activity Logs.",
                time = "Today · Automation",
                isUnread = !allMarkedRead && failedLogs > 0,
                icon = Icons.Filled.Warning,
                targetRoute = Screen.ActivityLogs.route,
                cta = "Inspect Logs"
            ),
            NotificationItem(
                id = "sim2_vvm",
                title = "SIM 2 Carrier Voicemail Unsupported",
                body = "Jio SIM 2 does not expose native Carrier Visual Voicemail. Configure SIP/PBX or use SIM 1 for carrier VVM.",
                time = "Yesterday · SIM 2",
                isUnread = false,
                icon = Icons.Filled.SimCard,
                targetRoute = Screen.DualSim.route,
                cta = "Manage SIMs"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmSubScreenHeader(
            title = "Notifications",
            onBack = onBack,
            trailing = {
                TextButton(
                    onClick = {
                        allMarkedRead = true
                        onEmitToast("All notifications marked as read")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Mark read", style = MaterialTheme.typography.labelMedium)
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            alerts.forEach { item ->
                Surface(
                    color = if (item.isUnread) scm.subtleSurface else scm.cardSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (item.isUnread) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(item.targetRoute) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (item.isUnread) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                            Text(
                                text = item.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.time,
                                    style = MonoSmStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = item.cta,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    uiState: SmartCallUiState,
    storageUsageLabel: String,
    onSetDarkTheme: (Boolean) -> Unit,
    onRunLocalBackup: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val scm = LocalScmColors.current
    val isDark = uiState.preferences.isDarkTheme
    val lastBackup = uiState.appSettings["last_backup"] ?: "Not backed up yet"
    var showPrivacyDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmAppShellHeader(
            title = "Settings",
            icon = Icons.Filled.Settings
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Theme Selection Card (Persisted via DataStore)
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
                    Text(
                        text = "Appearance Theme",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeChoiceButton(
                            label = "Light Mode",
                            icon = Icons.Filled.LightMode,
                            selected = !isDark,
                            modifier = Modifier.weight(1f),
                            onClick = { onSetDarkTheme(false) }
                        )
                        ThemeChoiceButton(
                            label = "Dark Mode",
                            icon = Icons.Filled.DarkMode,
                            selected = isDark,
                            modifier = Modifier.weight(1f),
                            onClick = { onSetDarkTheme(true) }
                        )
                    }
                }
            }

            // Core Configuration Group
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Filled.SimCard,
                        title = "Dual SIM Management",
                        subtitle = "Configure SIM 1 & SIM 2 carrier capabilities",
                        onClick = { onNavigate(Screen.DualSim.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsRow(
                        icon = Icons.Filled.Notifications,
                        title = "Notifications & Alerts",
                        subtitle = "Automation alerts & unread voicemail notices",
                        onClick = { onNavigate(Screen.Notifications.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsRow(
                        icon = Icons.Filled.Voicemail,
                        title = "Voice Mail Settings",
                        subtitle = "Per-SIM greetings, beep tones & limits",
                        onClick = { onNavigate(Screen.VoiceMailSettings.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsRow(
                        icon = Icons.Filled.Security,
                        title = "Permissions Management",
                        subtitle = "${uiState.permissions.count { it.isGranted }}/${uiState.permissions.size} permissions active",
                        onClick = { onNavigate(Screen.Permissions.route) }
                    )
                }
            }

            // Storage, Privacy & About Group
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsRow(
                        icon = Icons.Filled.Shield,
                        title = "Privacy & Local Security",
                        subtitle = "App-private audio storage · No cloud uploads",
                        onClick = { showPrivacyDialog = true }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsRow(
                        icon = Icons.Filled.Storage,
                        title = "Recording Storage",
                        subtitle = "Local greeting audio footprint: $storageUsageLabel",
                        onClick = { onNavigate(Screen.GreetingRecording.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsRow(
                        icon = Icons.Filled.Backup,
                        title = "Local Backup Snapshot",
                        subtitle = "Last saved: $lastBackup",
                        onClick = onRunLocalBackup
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingsRow(
                        icon = Icons.Filled.Info,
                        title = "About App & System States",
                        subtitle = "Smart Call Manager v2.4.0 · Android 10+ (API 29)",
                        onClick = { onNavigate(Screen.SystemStatesAbout.route) }
                    )
                }
            }

            OutlinedButton(
                onClick = { onNavigate(Screen.Onboarding.route) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Replay Onboarding Walkthrough", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = scm.cardSurface,
            title = {
                Text(
                    text = "Privacy & Security Policy",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = "All forwarding rules, call history entries, and greeting audio recordings are stored exclusively inside Android app-private storage (Room DB + filesDir) with cloud backup disabled. No contacts, phone numbers, or recordings are ever transmitted to third-party servers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Understood")
                }
            }
        )
    }
}

@Composable
fun SystemStatesAboutScreen(
    onRetryDemo: () -> Unit,
    onCreateRule: () -> Unit,
    onBack: () -> Unit
) {
    val scm = LocalScmColors.current
    var demoRetrying by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmSubScreenHeader(title = "About App & System States", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // About Smart Call Manager Card
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhoneForwarded,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Column {
                            Text(
                                text = "Smart Call Manager",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Version 2.4.0 · Min Android 10 (API 29)",
                                style = MonoSmStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                    Text(
                        text = "Android & Carrier Compatibility Disclosure",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• Selective per-caller forwarding of an already-ringing cellular call is not permitted by stock Android CallScreeningService. Carrier-wide unconditional USSD/MMI forwarding uses TelephonyManager.sendUssdRequest and only reports success when confirmed by the carrier.\n" +
                            "• Automated cellular call answering and remote caller audio recording cannot be performed reliably by normal third-party Android apps. Connect a Carrier Visual Voicemail provider or SIP/PBX server via SipPbxIntegration interfaces for production caller-side routing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stitch System States Showcase (Empty, Loading, Success, Error)
            Text(
                text = "UI System States Reference",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // 1. Empty State
            ScmEmptyStateCard(
                icon = Icons.Filled.PhoneForwarded,
                title = "No Forwarding Rules Configured",
                description = "Create a schedule-aware forwarding rule for SIM 1 or SIM 2 to start routing calls.",
                ctaLabel = "Create First Rule",
                onCtaClick = onCreateRule
            )

            // 2. Loading State
            Surface(
                color = scm.cardSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = "Verifying Carrier USSD Status…",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Waiting for network response from SIM 1 (Airtel 5G).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Success State
            Surface(
                color = scm.successContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = scm.onSuccessContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Carrier Confirmation Received",
                            style = MaterialTheme.typography.titleMedium,
                            color = scm.onSuccessContainer
                        )
                        Text(
                            text = "Forwarding rule synced and verified with carrier network.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scm.onSuccessContainer
                        )
                    }
                }
            }

            // 4. Error / Retry State
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = "Carrier MMI Code Rejected",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "SIM 2 returned connection problem or invalid MMI code.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Button(
                        onClick = {
                            demoRetrying = !demoRetrying
                            onRetryDemo()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (demoRetrying) "Retried" else "Retry Operation")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ThemeChoiceButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scm = LocalScmColors.current
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else scm.subtleSurface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .heightIn(min = 46.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val isUnread: Boolean,
    val icon: ImageVector,
    val targetRoute: String,
    val cta: String
)

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
