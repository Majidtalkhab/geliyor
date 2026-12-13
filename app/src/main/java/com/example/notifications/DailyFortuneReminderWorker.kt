package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.R
import com.example.core.util.todayDateKey
import com.example.data.local.FortuneDataset
import com.example.data.local.OnboardingPreferences
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

class DailyFortuneReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = OnboardingPreferences(applicationContext).preferencesFlow.first()
        if (!prefs.dailyReminderEnabled) {
            return Result.success()
        }

        val todayCard = FortuneDataset.dailyCardForDate(todayDateKey(), prefs.lastDailyCardId)
        val title = "✨ فال روزانه گلیور آماده است"
        val body = "پیام امروز از «${todayCard.titleFa}»: ${todayCard.dailyAdviceFa}"

        NotificationChannels.showNotification(
            context = applicationContext,
            channelId = applicationContext.getString(R.string.notification_channel_daily_id),
            notificationId = DAILY_REMINDER_NOTIFICATION_ID,
            title = title,
            body = body,
            targetTab = "daily",
        )
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "geliyor_daily_fortune_reminder"
        private const val DAILY_REMINDER_NOTIFICATION_ID = 7001

        fun schedule(context: Context, enabled: Boolean, hour: Int, minute: Int) {
            val workManager = WorkManager.getInstance(context.applicationContext)
            if (!enabled) {
                workManager.cancelUniqueWork(WORK_NAME)
                return
            }

            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            val initialDelayMs = (target.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)

            val request = PeriodicWorkRequestBuilder<DailyFortuneReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
                .build()

            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }
    }
}
