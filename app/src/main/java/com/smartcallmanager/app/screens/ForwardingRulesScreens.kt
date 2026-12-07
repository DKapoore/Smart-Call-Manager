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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneForwarded
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smartcallmanager.app.components.ScmAppShellHeader
import com.smartcallmanager.app.components.ScmConfirmDialog
import com.smartcallmanager.app.components.ScmEmptyStateCard
import com.smartcallmanager.app.components.ScmSimBadge
import com.smartcallmanager.app.components.ScmStatusChip
import com.smartcallmanager.app.components.ScmSubScreenHeader
import com.smartcallmanager.app.components.ScmSwitch
import com.smartcallmanager.app.database.entity.CarrierStatus
import com.smartcallmanager.app.database.entity.ForwardingRuleEntity
import com.smartcallmanager.app.database.entity.RulePriority
import com.smartcallmanager.app.navigation.Screen
import com.smartcallmanager.app.presentation.theme.LocalScmColors
import com.smartcallmanager.app.presentation.theme.MonoSmStyle
import com.smartcallmanager.app.utils.TimeFormatter
import com.smartcallmanager.app.viewmodel.SmartCallUiState

@Composable
fun SmartForwardingRulesScreen(
    uiState: SmartCallUiState,
    onToggleAllCalls: (Boolean) -> Unit,
    onAddRule: () -> Unit,
    onEditRule: (Long) -> Unit,
    onToggleRule: (ForwardingRuleEntity) -> Unit,
    onRetryRule: (ForwardingRuleEntity) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onNavigate: (String) -> Unit
) {
    val scm = LocalScmColors.current
    var pendingDelete by remember { mutableStateOf<ForwardingRuleEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmAppShellHeader(
            title = "Forwarding Rules",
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // All Calls Forwarding Card
            Surface(
                color = scm.subtleSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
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
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "All Calls Forwarding",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Forward every incoming call unconditionally via carrier USSD",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ScmSwitch(
                        checked = uiState.preferences.allCallsForwardingEnabled,
                        onCheckedChange = onToggleAllCalls
                    )
                }
            }

            // Add New Rule CTA
            Button(
                onClick = onAddRule,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Add New Rule", style = MaterialTheme.typography.labelLarge)
            }

            // Rules List or Empty State
            if (uiState.rules.isEmpty()) {
                ScmEmptyStateCard(
                    icon = Icons.Filled.Rule,
                    title = "No forwarding rules yet",
                    description = "Create your first rule to route specific callers on SIM 1 or SIM 2.",
                    ctaLabel = "Add First Rule",
                    onCtaClick = onAddRule
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.rules.forEach { rule ->
                        RuleCardItem(
                            rule = rule,
                            onToggle = { onToggleRule(rule) },
                            onEdit = { onEditRule(rule.id) },
                            onRetry = { onRetryRule(rule) },
                            onRequestDelete = { pendingDelete = rule }
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { rule ->
        ScmConfirmDialog(
            title = "Delete forwarding rule?",
            description = "Delete \"${rule.name}\"? Carrier forwarding will be disabled for this caller.",
            confirmText = "Delete Rule",
            isDestructive = true,
            onDismiss = { pendingDelete = null },
            onConfirm = {
                onDeleteRule(rule.id)
                pendingDelete = null
            }
        )
    }
}

@Composable
private fun RuleCardItem(
    rule: ForwardingRuleEntity,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onRetry: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val scm = LocalScmColors.current
    val status = runCatching { CarrierStatus.valueOf(rule.carrierStatus) }
        .getOrDefault(CarrierStatus.PENDING_CARRIER)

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
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = rule.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ScmSimBadge(simSlot = rule.simSlot, isPrimaryStyle = false)
                    }
                    Text(
                        text = "${rule.callerNumber} → ${rule.destinationNumber}",
                        style = MonoSmStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ScmSwitch(checked = rule.isEnabled, onCheckedChange = { onToggle() })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (status) {
                    CarrierStatus.CARRIER_CONFIRMED -> ScmStatusChip(
                        text = "Carrier Confirmed",
                        backgroundColor = scm.successContainer,
                        contentColor = scm.onSuccessContainer,
                        icon = Icons.Filled.CheckCircle
                    )
                    CarrierStatus.PENDING_CARRIER -> ScmStatusChip(
                        text = "Pending Carrier",
                        backgroundColor = scm.warningContainer,
                        contentColor = scm.onWarningContainer,
                        icon = Icons.Filled.Schedule
                    )
                    CarrierStatus.CARRIER_REJECTED -> ScmStatusChip(
                        text = "Carrier Rejected",
                        backgroundColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        icon = Icons.Filled.Error
                    )
                    CarrierStatus.UNSUPPORTED -> ScmStatusChip(
                        text = "SIP/PBX Required",
                        backgroundColor = scm.unsupportedContainer,
                        contentColor = scm.onUnsupportedContainer,
                        icon = Icons.Filled.Block
                    )
                }

                Text(
                    text = TimeFormatter.formatScheduleLabel(
                        rule.activeDaysMask,
                        rule.startTime,
                        rule.endTime
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (status == CarrierStatus.CARRIER_REJECTED) {
                    TextButton(onClick = onRetry) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(onClick = onRequestDelete) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Delete",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditRuleScreen(
    existingRule: ForwardingRuleEntity?,
    uiState: SmartCallUiState,
    onSave: (ForwardingRuleEntity) -> Unit,
    onBack: () -> Unit
) {
    val scm = LocalScmColors.current
    var name by remember(existingRule) { mutableStateOf(existingRule?.name ?: "") }
    var callerNumber by remember(existingRule) { mutableStateOf(existingRule?.callerNumber ?: "+91 ") }
    var destNumber by remember(existingRule) { mutableStateOf(existingRule?.destinationNumber ?: "+91 ") }
    var selectedSim by remember(existingRule) { mutableIntStateOf(existingRule?.simSlot ?: 1) }
    var priority by remember(existingRule) {
        mutableStateOf(
            runCatching { RulePriority.valueOf(existingRule?.priority ?: RulePriority.HIGH.name) }
                .getOrDefault(RulePriority.HIGH)
        )
    }
    var priorityExpanded by remember { mutableStateOf(false) }
    var startTime by remember(existingRule) { mutableStateOf(existingRule?.startTime ?: "09:00") }
    var endTime by remember(existingRule) { mutableStateOf(existingRule?.endTime ?: "18:30") }
    var daysMask by remember(existingRule) { mutableIntStateOf(existingRule?.activeDaysMask ?: 0b0011111) }
    var isEnabled by remember(existingRule) { mutableStateOf(existingRule?.isEnabled ?: true) }

    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
    val simCarrier = uiState.sims.firstOrNull { it.simSlot == selectedSim }?.carrierName ?: "SIM $selectedSim"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ScmSubScreenHeader(
            title = if (existingRule != null) "Edit Forwarding Rule" else "Add Forwarding Rule",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Rule Name") },
                placeholder = { Text("e.g., Office Hours VIP") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = callerNumber,
                onValueChange = { callerNumber = it },
                label = { Text("Incoming Caller Number") },
                placeholder = { Text("+91 98201 11420") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = destNumber,
                onValueChange = { destNumber = it },
                label = { Text("Forwarding Destination Number") },
                placeholder = { Text("+91 99100 77812") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // SIM Selection
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SIM Selection",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1 to "SIM 1 · Airtel", 2 to "SIM 2 · Jio").forEach { (slot, label) ->
                        val active = selectedSim == slot
                        Button(
                            onClick = { selectedSim = slot },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) MaterialTheme.colorScheme.primaryContainer
                                else scm.cardSurface,
                                contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            ),
                            border = if (active) null else BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Text(text = label, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Priority selector
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { priorityExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = "Priority: ${priority.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                DropdownMenu(
                    expanded = priorityExpanded,
                    onDismissRequest = { priorityExpanded = false }
                ) {
                    RulePriority.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                priority = option
                                priorityExpanded = false
                            }
                        )
                    }
                }
            }

            // Schedule Card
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Schedule",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Custom window",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("Start Time") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            label = { Text("End Time") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "Active Days",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dayLabels.forEachIndexed { idx, label ->
                            val bit = 1 shl idx
                            val selected = (daysMask and bit) != 0
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else scm.subtleSurface
                                    )
                                    .clickable { daysMask = daysMask xor bit },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Enable Rule Toggle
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Rule",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Submits carrier / gateway check upon save",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ScmSwitch(checked = isEnabled, onCheckedChange = { isEnabled = it })
                }
            }

            // Carrier Confirmation Honest Notice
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
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = scm.onWarningContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Awaiting Carrier Confirmation",
                            style = MaterialTheme.typography.labelMedium,
                            color = scm.onWarningContainer
                        )
                        Text(
                            text = "Rule will never show Confirmed unless $simCarrier or a connected SIP/PBX backend confirms the forwarding request.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scm.onWarningContainer
                        )
                    }
                }
            }

            Button(
                enabled = !uiState.isSubmitting,
                onClick = {
                    onSave(
                        ForwardingRuleEntity(
                            id = existingRule?.id ?: 0L,
                            name = name.trim(),
                            callerNumber = callerNumber.trim(),
                            destinationNumber = destNumber.trim(),
                            simSlot = selectedSim,
                            priority = priority.name,
                            startTime = startTime.trim().ifEmpty { "09:00" },
                            endTime = endTime.trim().ifEmpty { "18:30" },
                            activeDaysMask = daysMask,
                            isEnabled = isEnabled
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Text(
                    text = if (uiState.isSubmitting) "Submitting…" else "Submit & Request Carrier Forwarding",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
