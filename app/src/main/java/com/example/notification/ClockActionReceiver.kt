package com.example.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.data.AlarmEntity
import com.example.util.BengaliUtils
import com.example.util.SoundAndHaptics
import java.util.Calendar
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

enum class NotificationControlAction {
    TIMER_ADD_ONE_MINUTE,
    TIMER_TOGGLE_PAUSE,
    TIMER_STOP_RESET,
    STOPWATCH_TOGGLE_PAUSE,
    STOPWATCH_STOP_RESET,
    ALARM_DISMISS,
    ALARM_SNOOZE_DEFAULT_30,
    ALARM_SNOOZE_CUSTOM,
    ALARM_SYSTEM_RING_NOW
}

data class NotificationActionEvent(
    val action: NotificationControlAction,
    val customSnoozeMinutes: Int = 30,
    val alarmId: Int = 0
)

object NotificationActionBus {
    private val _events = MutableSharedFlow<NotificationActionEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<NotificationActionEvent> = _events.asSharedFlow()

    fun emitAction(
        action: NotificationControlAction,
        customSnoozeMinutes: Int = 30,
        alarmId: Int = 0
    ) {
        _events.tryEmit(NotificationActionEvent(action, customSnoozeMinutes, alarmId))
    }
}

object SystemAlarmScheduler {
    private const val REQUEST_CODE_BASE = 5000

    /**
     * Schedules all enabled alarms with Android's system AlarmManager so alarms ring reliably
     * even when the user is on the Home Screen or Launcher.
     */
    fun syncScheduledAlarms(context: Context, alarms: List<AlarmEntity>) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()

        for (alarm in alarms) {
            val pendingIntent = buildAlarmPendingIntent(appContext, alarm)
            if (!alarm.isEnabled) {
                runCatching { alarmManager.cancel(pendingIntent) }
                continue
            }

            val remainingMs = BengaliUtils.computeAlarmRemainingMillis(
                hour24 = alarm.hour24,
                minute = alarm.minute,
                daysSet = alarm.getDaysSet(),
                nowMillis = now
            )
            val triggerAtMillis = now + remainingMs
            scheduleExactTrigger(appContext, alarmManager, triggerAtMillis, pendingIntent)
        }
    }

    fun scheduleOneTimeSnooze(context: Context, alarm: AlarmEntity, triggerAtMillis: Long) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(appContext, alarm, isSnooze = true)
        scheduleExactTrigger(appContext, alarmManager, triggerAtMillis, pendingIntent)
    }

    private fun scheduleExactTrigger(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        operation: PendingIntent
    ) {
        try {
            val showIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("EXTRA_OPEN_TAB", "ALARM")
            }
            val showPending = PendingIntent.getActivity(
                context,
                4999,
                showIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val clockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showPending)
            alarmManager.setAlarmClock(clockInfo, operation)
        } catch (_: Throwable) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        operation
                    )
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
                }
            } catch (_: Throwable) {
                runCatching {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
                }
            }
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        alarm: AlarmEntity,
        isSnooze: Boolean = false
    ): PendingIntent {
        val intent = Intent(context, ClockActionReceiver::class.java).apply {
            action = ClockActionReceiver.ACTION_SYSTEM_ALARM_TRIGGER
            putExtra(ClockActionReceiver.EXTRA_ALARM_ID, alarm.id)
            putExtra(ClockActionReceiver.EXTRA_ALARM_HOUR24, alarm.hour24)
            putExtra(ClockActionReceiver.EXTRA_ALARM_MINUTE, alarm.minute)
            putExtra(ClockActionReceiver.EXTRA_ALARM_LABEL, alarm.label)
            putExtra(ClockActionReceiver.EXTRA_ALARM_SOUND_TYPE, alarm.soundType)
            putExtra(ClockActionReceiver.EXTRA_ALARM_CUSTOM_URI, alarm.customSoundUri)
            putExtra(ClockActionReceiver.EXTRA_ALARM_CUSTOM_NAME, alarm.customSoundName)
            putExtra(ClockActionReceiver.EXTRA_ALARM_RING_DURATION, alarm.ringDurationMinutes)
            putExtra(ClockActionReceiver.EXTRA_ALARM_CUSTOM_SNOOZE_ENABLED, alarm.customSnoozeEnabled)
            putExtra(ClockActionReceiver.EXTRA_ALARM_CUSTOM_SNOOZE_MINS, alarm.customSnoozeMinutes)
        }
        val reqCode = if (isSnooze) REQUEST_CODE_BASE + 999 else REQUEST_CODE_BASE + (alarm.id % 900)
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class ClockActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SYSTEM_ALARM_TRIGGER = "${com.example.BuildConfig.APPLICATION_ID}.notification.ACTION_SYSTEM_ALARM_TRIGGER"
        const val EXTRA_ACTION_NAME = "extra_clock_notification_action"
        const val EXTRA_SNOOZE_MINUTES = "extra_clock_snooze_minutes"
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_ALARM_HOUR24 = "extra_alarm_hour24"
        const val EXTRA_ALARM_MINUTE = "extra_alarm_minute"
        const val EXTRA_ALARM_LABEL = "extra_alarm_label"
        const val EXTRA_ALARM_SOUND_TYPE = "extra_alarm_sound_type"
        const val EXTRA_ALARM_CUSTOM_URI = "extra_alarm_custom_uri"
        const val EXTRA_ALARM_CUSTOM_NAME = "extra_alarm_custom_name"
        const val EXTRA_ALARM_RING_DURATION = "extra_alarm_ring_duration"
        const val EXTRA_ALARM_CUSTOM_SNOOZE_ENABLED = "extra_alarm_custom_snooze_enabled"
        const val EXTRA_ALARM_CUSTOM_SNOOZE_MINS = "extra_alarm_custom_snooze_mins"

        @Volatile
        private var lastTriggeredAlarmEntity: AlarmEntity? = null
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        val appContext = context.applicationContext

        // 1. Handle Exact System Alarm Trigger (even when user is on Home Screen / Launcher)
        if (intent.action == ACTION_SYSTEM_ALARM_TRIGGER) {
            val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, 0)
            val hour24 = intent.getIntExtra(EXTRA_ALARM_HOUR24, 7)
            val minute = intent.getIntExtra(EXTRA_ALARM_MINUTE, 0)
            val label = intent.getStringExtra(EXTRA_ALARM_LABEL) ?: "ভোরের শুরু"
            val soundType = intent.getStringExtra(EXTRA_ALARM_SOUND_TYPE) ?: "DEFAULT_BELL"
            val customUri = intent.getStringExtra(EXTRA_ALARM_CUSTOM_URI) ?: ""
            val customName = intent.getStringExtra(EXTRA_ALARM_CUSTOM_NAME) ?: ""
            val ringDuration = intent.getIntExtra(EXTRA_ALARM_RING_DURATION, 1).coerceIn(1, 5)
            val customSnoozeEnabled = intent.getBooleanExtra(EXTRA_ALARM_CUSTOM_SNOOZE_ENABLED, false)
            val customSnoozeMins = intent.getIntExtra(EXTRA_ALARM_CUSTOM_SNOOZE_MINS, 20).coerceIn(1, 1440)

            lastTriggeredAlarmEntity = AlarmEntity(
                id = alarmId,
                hour24 = hour24,
                minute = minute,
                label = label,
                daysCsv = "",
                isEnabled = true,
                soundType = soundType,
                customSoundUri = customUri,
                customSoundName = customName,
                ringDurationMinutes = ringDuration,
                customSnoozeEnabled = customSnoozeEnabled,
                customSnoozeMinutes = customSnoozeMins
            )

            val lang = com.example.util.AppLanguageManager.readLanguage(appContext)
            val (timeStr, amPm) = BengaliUtils.formatAlarmTime12Hr(hour24, minute, lang)
            val soundLabel = SoundAndHaptics.getSoundDisplayName(soundType, customName, lang)
            val localizedLabel = BengaliUtils.localizeAlarmLabel(label, lang)

            // Start sound immediately AND start Foreground Service so Android never freezes audio
            SoundAndHaptics.startSoundPlayback(
                context = appContext,
                soundType = soundType,
                customSoundUriOrPath = customUri,
                loop = true,
                isAlarmRinging = true
            )
            ClockNotificationHelper.showAlarmRingingNotification(
                context = appContext,
                alarmLabel = localizedLabel,
                timeFormatted = "$timeStr $amPm",
                soundLabel = soundLabel,
                customSnoozeEnabled = customSnoozeEnabled,
                customSnoozeMinutes = customSnoozeMins
            )
            AlarmRingingService.startRingingService(appContext, intent)

            // Notify ViewModel so in-app full-screen overlay & countdown syncs if app is open
            NotificationActionBus.emitAction(
                action = NotificationControlAction.ALARM_SYSTEM_RING_NOW,
                alarmId = alarmId
            )
            return
        }

        // 2. Handle Notification Control Buttons
        val actionName = intent.getStringExtra(EXTRA_ACTION_NAME) ?: return
        val snoozeMins = intent.getIntExtra(EXTRA_SNOOZE_MINUTES, 30).coerceIn(1, 1440)
        val action = runCatching { NotificationControlAction.valueOf(actionName) }.getOrNull() ?: return
        when (action) {
            NotificationControlAction.TIMER_ADD_ONE_MINUTE -> {
                SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
                com.example.widget.WidgetInteractiveEngine.handleTimerAddOneMinuteFromNotification(appContext)
                NotificationActionBus.emitAction(NotificationControlAction.TIMER_ADD_ONE_MINUTE)
            }
            NotificationControlAction.TIMER_TOGGLE_PAUSE -> {
                com.example.widget.WidgetInteractiveEngine.handleTimerAction(
                    appContext,
                    com.example.widget.TimerWidgetProvider.ACTION_TIMER_TOGGLE
                )
            }
            NotificationControlAction.TIMER_STOP_RESET -> {
                SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
                ClockNotificationHelper.cancelTimerNotification(appContext)
                com.example.widget.WidgetInteractiveEngine.handleTimerAction(
                    appContext,
                    com.example.widget.TimerWidgetProvider.ACTION_TIMER_RESET
                )
                NotificationActionBus.emitAction(NotificationControlAction.TIMER_STOP_RESET)
            }
            NotificationControlAction.STOPWATCH_TOGGLE_PAUSE -> {
                com.example.widget.WidgetInteractiveEngine.handleStopwatchAction(
                    appContext,
                    com.example.widget.StopwatchWidgetProvider.ACTION_SW_TOGGLE
                )
            }
            NotificationControlAction.STOPWATCH_STOP_RESET -> {
                ClockNotificationHelper.cancelStopwatchNotification(appContext)
                com.example.widget.WidgetInteractiveEngine.handleStopwatchAction(
                    appContext,
                    com.example.widget.StopwatchWidgetProvider.ACTION_SW_RESET
                )
            }
            NotificationControlAction.ALARM_DISMISS -> {
                NotificationActionBus.emitAction(action, snoozeMins)
                AlarmRingingService.stopRingingService(appContext)
                SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
                ClockNotificationHelper.cancelAlarmNotification(appContext)
            }
            NotificationControlAction.ALARM_SNOOZE_DEFAULT_30,
            NotificationControlAction.ALARM_SNOOZE_CUSTOM -> {
                NotificationActionBus.emitAction(action, snoozeMins)
                AlarmRingingService.stopRingingService(appContext)
                SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
                ClockNotificationHelper.cancelAlarmNotification(appContext)

                // Also schedule the exact snooze alarm at system level so it rings even if app is closed
                val baseAlarm = lastTriggeredAlarmEntity ?: AlarmEntity(
                    id = 999,
                    hour24 = 7,
                    minute = 0,
                    label = "ভোরের শুরু",
                    daysCsv = "",
                    isEnabled = true,
                    soundType = "DEFAULT_BELL",
                    ringDurationMinutes = 1,
                    customSnoozeEnabled = true,
                    customSnoozeMinutes = snoozeMins
                )
                val triggerAt = System.currentTimeMillis() + (snoozeMins.toLong() * 60_000L)
                val cal = Calendar.getInstance().apply { timeInMillis = triggerAt }
                val durationLabel = BengaliUtils.formatSnoozeDurationLabel(snoozeMins)
                val snoozedEntity = baseAlarm.copy(
                    hour24 = cal.get(Calendar.HOUR_OF_DAY),
                    minute = cal.get(Calendar.MINUTE),
                    label = "${baseAlarm.label.substringBefore(" (")} ($durationLabel পর ১ বার)"
                )
                SystemAlarmScheduler.scheduleOneTimeSnooze(appContext, snoozedEntity, triggerAt)
            }
            else -> {}
        }
    }
}
