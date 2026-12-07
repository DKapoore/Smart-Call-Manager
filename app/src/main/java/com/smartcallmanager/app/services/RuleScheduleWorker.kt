package com.smartcallmanager.app.services

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.smartcallmanager.app.data.preferences.AppPreferencesDataStore
import com.smartcallmanager.app.database.ScmDatabase
import com.smartcallmanager.app.database.entity.ActivityLogEntity
import com.smartcallmanager.app.database.entity.ActivityStatus
import com.smartcallmanager.app.utils.TimeFormatter
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * WorkManager periodic worker evaluating forwarding rule schedule windows.
 * Logs schedule state honestly without fabricating carrier USSD confirmation.
 */
class RuleScheduleWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = AppPreferencesDataStore(applicationContext).preferencesFlow.first()
        if (!prefs.masterAutomationEnabled) return Result.success()

        val db = ScmDatabase.getInstance(applicationContext)
        val activeRules = db.forwardingRuleDao().getActiveRules()
        if (activeRules.isEmpty()) return Result.success()

        val cal = Calendar.getInstance()
        val dayBit = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
        val inWindowCount = activeRules.count { (it.activeDaysMask and (1 shl dayBit)) != 0 }

        db.activityLogDao().insert(
            ActivityLogEntity(
                status = ActivityStatus.PENDING.name,
                timestampLabel = TimeFormatter.nowTimeLabel(),
                title = "Schedule check completed",
                description = "$inWindowCount of ${activeRules.size} enabled rule(s) active for today's schedule window."
            )
        )
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "scm_rule_schedule_evaluator"

        fun schedulePeriodicCheck(context: Context) {
            val request = PeriodicWorkRequestBuilder<RuleScheduleWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
