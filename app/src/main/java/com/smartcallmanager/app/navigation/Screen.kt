package com.smartcallmanager.app.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Permissions : Screen("permissions")
    data object Dashboard : Screen("dashboard")
    data object DualSim : Screen("dual_sim")
    data object Rules : Screen("rules")
    data object AddEditRule : Screen("add_edit_rule?ruleId={ruleId}") {
        fun createRoute(ruleId: Long? = null): String {
            return if (ruleId != null) "add_edit_rule?ruleId=$ruleId" else "add_edit_rule"
        }
    }
    data object VoiceMailSettings : Screen("voicemail_settings")
    data object GreetingRecording : Screen("greeting_recording")
    data object VoiceMessageInbox : Screen("voicemail_inbox")
    data object CallHistory : Screen("call_history")
    data object ActivityLogs : Screen("activity_logs")
    data object Notifications : Screen("notifications")
    data object Settings : Screen("settings")
    data object SystemStatesAbout : Screen("system_states_about")
}
