package com.smartcallmanager.app.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

data class ScmPermissionItem(
    val id: String,
    val title: String,
    val rationale: String,
    val manifestPermissions: List<String>,
    val isGranted: Boolean
)

class PermissionManager(private val context: Context) {

    fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun hasAll(permissions: List<String>): Boolean = permissions.all { hasPermission(it) }

    fun getPermissionItems(): List<ScmPermissionItem> {
        val phonePermissions = buildList {
            add(Manifest.permission.READ_PHONE_STATE)
            add(Manifest.permission.CALL_PHONE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                add(Manifest.permission.READ_PHONE_NUMBERS)
            }
        }
        val callLogPermissions = listOf(
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS
        )
        val micPermissions = listOf(Manifest.permission.RECORD_AUDIO)

        val items = mutableListOf(
            ScmPermissionItem(
                id = "phone_sim",
                title = "Phone & Dual SIM State",
                rationale = "Required to detect SIM 1/SIM 2 and send official carrier forwarding requests.",
                manifestPermissions = phonePermissions,
                isGranted = hasAll(phonePermissions)
            ),
            ScmPermissionItem(
                id = "call_contacts",
                title = "Call Log & Contacts",
                rationale = "Matches incoming caller numbers against your saved rules and displays call history.",
                manifestPermissions = callLogPermissions,
                isGranted = hasAll(callLogPermissions)
            ),
            ScmPermissionItem(
                id = "microphone",
                title = "Microphone",
                rationale = "Used strictly when recording your local personal voicemail greeting. Never records live cellular calls.",
                manifestPermissions = micPermissions,
                isGranted = hasAll(micPermissions)
            )
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val notifPerms = listOf(Manifest.permission.POST_NOTIFICATIONS)
            items.add(
                ScmPermissionItem(
                    id = "notifications",
                    title = "Notifications",
                    rationale = "Alerts you when carrier forwarding requests confirm, fail, or require attention.",
                    manifestPermissions = notifPerms,
                    isGranted = hasAll(notifPerms)
                )
            )
        }

        return items
    }
}
