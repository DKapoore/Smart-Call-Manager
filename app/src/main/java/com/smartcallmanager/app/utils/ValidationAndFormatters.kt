package com.smartcallmanager.app.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PhoneNumberValidator {
    private val ALLOWED_PHONE_REGEX = Regex("^\\+?[0-9\\s\\-()]{7,18}$")

    fun isValid(number: String): Boolean {
        val trimmed = number.trim()
        if (trimmed.isEmpty()) return false
        val digitsOnly = trimmed.filter { it.isDigit() }
        return digitsOnly.length in 7..15 && ALLOWED_PHONE_REGEX.matches(trimmed)
    }

    fun normalizeForMatching(number: String): String {
        return number.filter { it.isDigit() || it == '+' }
    }
}

object TimeFormatter {
    fun formatDuration(totalSec: Int): String {
        val safe = totalSec.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    fun nowTimeLabel(): String {
        return SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date())
    }

    fun nowShortTimeLabel(): String {
        return SimpleDateFormat("hh:mm a", Locale.US).format(Date())
    }

    fun formatScheduleLabel(daysMask: Int, startTime: String, endTime: String): String {
        val allDays = 0b1111111
        val weekdays = 0b0011111
        val weekend = 0b1100000
        val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        val dayPart = when (daysMask) {
            allDays -> "Daily"
            weekdays -> "Mon–Fri"
            weekend -> "Sat–Sun"
            else -> {
                val active = names.filterIndexed { index, _ -> (daysMask and (1 shl index)) != 0 }
                if (active.isEmpty()) "Custom" else active.joinToString(", ")
            }
        }
        val timePart = if (startTime == "00:00" && endTime == "23:59") "All Day" else "$startTime–$endTime"
        return "$dayPart · $timePart"
    }
}

object DialerUtils {
    /**
     * Opens the official Android Dialer pre-filled with the callback number (never auto-dials without user confirmation).
     */
    fun openDialer(context: Context, phoneNumber: String): Boolean {
        val sanitized = phoneNumber.trim()
        if (sanitized.isEmpty()) return false
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${Uri.encode(sanitized)}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
