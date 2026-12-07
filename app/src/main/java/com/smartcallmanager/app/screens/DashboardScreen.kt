package com.smartcallmanager.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneForwarded
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Voicemail
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smartcallmanager.app.components.ScmAppShellHeader
import com.smartcallmanager.app.components.ScmSimBadge
import com.smartcallmanager.app.components.ScmStatusChip
import com.smartcallmanager.app.components.ScmSwitch
import com.smartcallmanager.app.database.entity.ActivityStatus
import com.smartcallmanager.app.navigation.Screen
import com.smartcallmanager.app.presentation.theme.DarkOnPrimaryContainer
import com.smartcallmanager.app.presentation.theme.DarkPrimaryContainer
import com.smartcallmanager.app.presentation.theme.LocalScmColors
import com.smartcallmanager.app.presentation.theme.MonoMdStyle
import com.smartcallmanager.app.presentation.theme.MonoSmStyle
import com.smartcallmanager.app.viewmodel.SmartCallUiState

@Composable
fun DashboardScreen(
    uiState: SmartCallUiState,
    onToggleMasterAutomation: (Boolean) -> Unit,
    onToggleSim: (Int, Boolean) -> Unit,
    onNavigate: (String) -> Unit
) {
    val scm = LocalScmColors.current
    val masterActive = uiState.preferences.masterAutomationEnabled
    val unreadMessages = uiState.voiceMessages.count { it.isUnread }
    val activeRulesCount = uiState.rules.count { it.isEnabled }
    val lastSuccess = uiState.activityLogs.firstOrNull { it.status == ActivityStatus.SUCCESSFUL.name }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmAppShellHeader(
            title = "Smart Call Manager",
            icon = Icons.Filled.PhoneForwarded,
            actions = {
                Surface(
                    shape = CircleShape,
                    color = scm.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { onNavigate(Screen.Notifications.route) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = scm.cardSurface,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { onNavigate(Screen.Settings.route) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Master Automation Status Card (exact Stitch dark hero container)
            Surface(
                color = scm.darkHeroCard,
                shape = RoundedCornerShape(16.dp),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkPrimaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = DarkOnPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Call Automation",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = scm.darkHeroOnSurface
                                )
                                Text(
                                    text = if (masterActive) "Active · Monitoring SIM 1 & SIM 2"
                                    else "Paused · Rules will not trigger",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scm.darkHeroOnVariant
                                )
                            }
                        }
                        ScmSwitch(checked = masterActive, onCheckedChange = onToggleMasterAutomation)
                    }

                    HorizontalDivider(color = scm.darkHeroOutline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Last Activity",
                                style = MaterialTheme.typography.labelSmall,
                                color = scm.darkHeroOnVariant
                            )
                            Text(
                                text = lastSuccess?.timestampLabel ?: "Today, 10:18 AM",
                                style = MonoSmStyle,
                                color = scm.darkHeroOnSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Last Confirmed Op",
                                style = MaterialTheme.typography.labelSmall,
                                color = scm.darkHeroOnVariant
                            )
                            Text(
                                text = "Office VIP (SIM 1)",
                                style = MaterialTheme.typography.bodySmall,
                                color = scm.darkHeroOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        color = scm.warningContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(Screen.ActivityLogs.route) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = scm.onWarningContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "SIM 2 automatic voicemail unsupported by carrier",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scm.onWarningContainer
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = scm.onWarningContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // SIM Status Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SIM Status",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = { onNavigate(Screen.DualSim.route) }) {
                        Text(
                            text = "Manage SIMs",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                uiState.sims.forEach { sim ->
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
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ScmSimBadge(simSlot = sim.simSlot)
                                    Text(
                                        text = sim.carrierName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    ScmStatusChip(
                                        text = if (sim.isEnabled) sim.statusBadge else "Paused",
                                        backgroundColor = if (sim.isEnabled) scm.successContainer else scm.unsupportedContainer,
                                        contentColor = if (sim.isEnabled) scm.onSuccessContainer else scm.onUnsupportedContainer
                                    )
                                }
                                Text(
                                    text = sim.phoneNumber,
                                    style = MonoMdStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ScmSwitch(
                                checked = sim.isEnabled,
                                onCheckedChange = { onToggleSim(sim.simSlot, it) }
                            )
                        }
                    }
                }
            }

            // Overview Statistics Grid (2x2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        label = "Total Rules",
                        value = uiState.rules.size.toString(),
                        accent = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.Rules.route) }
                    )
                    StatCard(
                        label = "Active Forwarding",
                        value = activeRulesCount.toString(),
                        accent = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.Rules.route) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        label = "Voice Messages",
                        value = uiState.voiceMessages.size.toString(),
                        accent = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.VoiceMessageInbox.route) }
                    )
                    StatCard(
                        label = "Unread Messages",
                        value = unreadMessages.toString(),
                        accent = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.VoiceMessageInbox.route) }
                    )
                }
            }

            // Quick Actions Grid (2x2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Filled.PhoneForwarded,
                        title = "Smart Forwarding",
                        subtitle = "Manage caller rules",
                        badgeText = null,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.Rules.route) }
                    )
                    QuickActionCard(
                        icon = Icons.Filled.Voicemail,
                        title = "Voice Mail",
                        subtitle = "Greetings & beep",
                        badgeText = null,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.VoiceMailSettings.route) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        icon = Icons.Filled.Inbox,
                        title = "Voice Inbox",
                        subtitle = "Listen & call back",
                        badgeText = if (unreadMessages > 0) "$unreadMessages New" else null,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.VoiceMessageInbox.route) }
                    )
                    QuickActionCard(
                        icon = Icons.Filled.History,
                        title = "Call History",
                        subtitle = "Logs & callbacks",
                        badgeText = null,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.CallHistory.route) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    accent: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scm = LocalScmColors.current
    Surface(
        color = scm.cardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scm = LocalScmColors.current
    Surface(
        color = scm.cardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (badgeText != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
