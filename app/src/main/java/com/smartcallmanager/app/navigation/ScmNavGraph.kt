package com.smartcallmanager.app.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartcallmanager.app.components.ScmBottomNavBar
import com.smartcallmanager.app.screens.AddEditRuleScreen
import com.smartcallmanager.app.screens.AutomationActivityLogsScreen
import com.smartcallmanager.app.screens.CallHistoryScreen
import com.smartcallmanager.app.screens.DashboardScreen
import com.smartcallmanager.app.screens.DualSimManagementScreen
import com.smartcallmanager.app.screens.GreetingRecordingScreen
import com.smartcallmanager.app.screens.NotificationsScreen
import com.smartcallmanager.app.screens.OnboardingScreen
import com.smartcallmanager.app.screens.PermissionsScreen
import com.smartcallmanager.app.screens.SettingsScreen
import com.smartcallmanager.app.screens.SmartForwardingRulesScreen
import com.smartcallmanager.app.screens.SplashScreen
import com.smartcallmanager.app.screens.SystemStatesAboutScreen
import com.smartcallmanager.app.screens.VoiceMailSettingsScreen
import com.smartcallmanager.app.screens.VoiceMessageInboxScreen
import com.smartcallmanager.app.viewmodel.SmartCallViewModel
import kotlinx.coroutines.flow.collectLatest

private val TOP_LEVEL_ROUTES = setOf(
    Screen.Dashboard.route,
    Screen.Rules.route,
    Screen.VoiceMailSettings.route,
    Screen.CallHistory.route,
    Screen.Settings.route
)

@Composable
fun ScmNavGraph(viewModel: SmartCallViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recorderState by viewModel.recorderState.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Splash.route
    val showBottomBar = currentRoute in TOP_LEVEL_ROUTES

    fun navigateTopLevel(route: String) {
        if (route == currentRoute) return
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateSmart(route: String) {
        if (route in TOP_LEVEL_ROUTES) {
            navigateTopLevel(route)
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                ScmBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { target -> navigateTopLevel(target) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Splash Screen
            composable(Screen.Splash.route) {
                SplashScreen(
                    onboardingCompleted = uiState.preferences.onboardingCompleted,
                    onFinish = { goToDashboard ->
                        val destination = if (goToDashboard) Screen.Dashboard.route else Screen.Onboarding.route
                        navController.navigate(destination) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // 2. Onboarding
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    uiState = uiState,
                    onSkipToDashboard = {
                        viewModel.completeOnboarding()
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onCompleteToPermissions = {
                        viewModel.completeOnboarding()
                        navController.navigate(Screen.Permissions.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // 3. Permissions Setup
            composable(Screen.Permissions.route) {
                PermissionsScreen(
                    uiState = uiState,
                    onRefreshPermissions = { viewModel.refreshPermissionsAndSims() },
                    onBack = { navController.popBackStack() },
                    onContinueToDashboard = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // 4. Dashboard
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    uiState = uiState,
                    onToggleMasterAutomation = { viewModel.setMasterAutomation(it) },
                    onToggleSim = { slot, enabled -> viewModel.toggleSim(slot, enabled) },
                    onNavigate = { navigateSmart(it) }
                )
            }

            // 5. Dual SIM Management
            composable(Screen.DualSim.route) {
                DualSimManagementScreen(
                    uiState = uiState,
                    onToggleSim = { slot, enabled -> viewModel.toggleSim(slot, enabled) },
                    onSetDefaultSim = { slot -> viewModel.setDefaultSim(slot) },
                    onBack = { navController.popBackStack() }
                )
            }

            // 6. Smart Forwarding Rules
            composable(Screen.Rules.route) {
                SmartForwardingRulesScreen(
                    uiState = uiState,
                    onToggleAllCalls = { viewModel.setAllCallsForwarding(it) },
                    onAddRule = { navController.navigate(Screen.AddEditRule.createRoute()) },
                    onEditRule = { id -> navController.navigate(Screen.AddEditRule.createRoute(id)) },
                    onToggleRule = { viewModel.toggleRule(it) },
                    onRetryRule = { viewModel.retryRule(it) },
                    onDeleteRule = { viewModel.deleteRule(it) },
                    onNavigate = { navigateSmart(it) }
                )
            }

            // 7. Add / Edit Rule
            composable(
                route = Screen.AddEditRule.route,
                arguments = listOf(
                    navArgument("ruleId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val ruleId = entry.arguments?.getLong("ruleId") ?: -1L
                val existingRule = if (ruleId > 0L) {
                    uiState.rules.firstOrNull { it.id == ruleId }
                } else {
                    null
                }
                AddEditRuleScreen(
                    existingRule = existingRule,
                    uiState = uiState,
                    onSave = { rule ->
                        viewModel.saveForwardingRule(rule) {
                            navController.popBackStack()
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            // 8. Voice Mail Settings
            composable(Screen.VoiceMailSettings.route) {
                VoiceMailSettingsScreen(
                    uiState = uiState,
                    recorderState = recorderState,
                    onSelectGreetingSim = { viewModel.selectGreetingSim(it) },
                    onUpdateVoiceMailSetting = { viewModel.updateVoiceMailSetting(it) },
                    onPreviewBeep = { viewModel.previewBeepSound(it) },
                    onPreviewGreeting = { viewModel.previewGreeting(it) },
                    onDeleteGreeting = { viewModel.deleteGreeting(it) },
                    onOpenGreetingRecorder = { navController.navigate(Screen.GreetingRecording.route) },
                    onOpenInbox = { navController.navigate(Screen.VoiceMessageInbox.route) }
                )
            }

            // 9. Greeting Recording Screen
            composable(Screen.GreetingRecording.route) {
                GreetingRecordingScreen(
                    uiState = uiState,
                    recorderState = recorderState,
                    onStartRecording = { viewModel.startGreetingRecording(it) },
                    onStopRecording = { viewModel.stopGreetingRecording() },
                    onPreviewGreeting = { viewModel.previewGreeting(it) },
                    onResetRecording = { viewModel.resetGreetingRecording() },
                    onSaveGreeting = { slot, script -> viewModel.saveGreeting(slot, script) },
                    onPermissionUpdated = { viewModel.refreshPermissionsAndSims() },
                    onBack = { navController.popBackStack() }
                )
            }

            // 10 & 11. Voice Mail Inbox + Integrated Voice Message Player
            composable(Screen.VoiceMessageInbox.route) {
                VoiceMessageInboxScreen(
                    uiState = uiState,
                    playerState = playerState,
                    onSelectMessage = { viewModel.selectVoiceMessage(it) },
                    onTogglePlayback = { viewModel.toggleVoicePlayback(it) },
                    onSeekDelta = { delta, max -> viewModel.seekVoicePlayback(delta, max) },
                    onSeekTo = { sec, max -> viewModel.seekVoicePlaybackTo(sec, max) },
                    onCycleSpeed = { viewModel.cyclePlaybackSpeed() },
                    onToggleRead = { viewModel.toggleMessageRead(it) },
                    onToggleImportant = { viewModel.toggleMessageImportant(it) },
                    onDeleteMessage = { viewModel.deleteVoiceMessage(it) },
                    onCallBack = { name, number, slot -> viewModel.callBackNumber(name, number, slot) },
                    onBack = {
                        viewModel.stopVoicePlayback()
                        navController.popBackStack()
                    }
                )
            }

            // 12. Call History
            composable(Screen.CallHistory.route) {
                CallHistoryScreen(
                    uiState = uiState,
                    onCallBack = { name, number, slot -> viewModel.callBackNumber(name, number, slot) },
                    onOpenActivityLogs = { navController.navigate(Screen.ActivityLogs.route) }
                )
            }

            // 13. Automation Activity Logs
            composable(Screen.ActivityLogs.route) {
                AutomationActivityLogsScreen(
                    uiState = uiState,
                    onRetryRule = { viewModel.retryRule(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            // Notifications Screen
            composable(Screen.Notifications.route) {
                NotificationsScreen(
                    uiState = uiState,
                    onNavigate = { navigateSmart(it) },
                    onEmitToast = { viewModel.emitToast(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            // 14. Settings
            composable(Screen.Settings.route) {
                SettingsScreen(
                    uiState = uiState,
                    storageUsageLabel = viewModel.recordingStorageLabel(),
                    onSetDarkTheme = { viewModel.setDarkTheme(it) },
                    onRunLocalBackup = { viewModel.runLocalBackup() },
                    onNavigate = { navigateSmart(it) }
                )
            }

            // 15. About App & System States
            composable(Screen.SystemStatesAbout.route) {
                SystemStatesAboutScreen(
                    onRetryDemo = { viewModel.emitToast("Carrier USSD diagnostic check requested.") },
                    onCreateRule = { navController.navigate(Screen.AddEditRule.createRoute()) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
