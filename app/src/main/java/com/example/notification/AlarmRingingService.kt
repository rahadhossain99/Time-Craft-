package com.example.notification

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import com.example.util.BengaliUtils
import com.example.util.SoundAndHaptics
import com.example.widget.WidgetInteractiveEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Foreground Service that guarantees:
 * 1. Alarm Sound + Vibration + Notification play reliably at full volume even in the background.
 * 2. Live Stopwatch & Timer keep running continuously without ever being frozen or stopped
 *    after a few seconds by Android's Cached App Freezer when started from the Widget or backgrounded.
 */
class AlarmRingingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var autoStopJob: Job? = null
    private var liveTickerJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var isAlarmRingingActive: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_RINGING -> {
                isAlarmRingingActive = false
                autoStopJob?.cancel()
                if (WidgetInteractiveEngine.isAnyLiveClockRunning(applicationContext)) {
                    promoteToLiveClockForeground()
                    startLiveTickerLoop()
                    return START_STICKY
                } else {
                    stopRingingAndSelf(removeNotification = true)
                    return START_NOT_STICKY
                }
            }
            ACTION_ENSURE_LIVE_TICKER -> {
                if (!isAlarmRingingActive) {
                    acquireWakeLock(60)
                    promoteToLiveClockForeground()
                }
                startLiveTickerLoop()
                return START_STICKY
            }
            ACTION_STOP_LIVE_TICKER -> {
                val removeNotif = intent.getBooleanExtra(EXTRA_REMOVE_NOTIFICATION, false)
                if (!isAlarmRingingActive && !WidgetInteractiveEngine.isAnyLiveClockRunning(applicationContext)) {
                    liveTickerJob?.cancel()
                    stopRingingAndSelf(removeNotification = removeNotif)
                    return START_NOT_STICKY
                }
                return START_STICKY
            }
        }

        isAlarmRingingActive = true
        val alarmId = intent?.getIntExtra(ClockActionReceiver.EXTRA_ALARM_ID, 0) ?: 0
        val hour24 = intent?.getIntExtra(ClockActionReceiver.EXTRA_ALARM_HOUR24, 7) ?: 7
        val minute = intent?.getIntExtra(ClockActionReceiver.EXTRA_ALARM_MINUTE, 0) ?: 0
        val label = intent?.getStringExtra(ClockActionReceiver.EXTRA_ALARM_LABEL) ?: "ভোরের শুরু"
        val soundType = intent?.getStringExtra(ClockActionReceiver.EXTRA_ALARM_SOUND_TYPE) ?: "DEFAULT_BELL"
        val customUri = intent?.getStringExtra(ClockActionReceiver.EXTRA_ALARM_CUSTOM_URI) ?: ""
        val customName = intent?.getStringExtra(ClockActionReceiver.EXTRA_ALARM_CUSTOM_NAME) ?: ""
        val ringDuration = (intent?.getIntExtra(ClockActionReceiver.EXTRA_ALARM_RING_DURATION, 1) ?: 1).coerceIn(1, 5)
        val customSnoozeEnabled = intent?.getBooleanExtra(ClockActionReceiver.EXTRA_ALARM_CUSTOM_SNOOZE_ENABLED, false) ?: false
        val customSnoozeMins = (intent?.getIntExtra(ClockActionReceiver.EXTRA_ALARM_CUSTOM_SNOOZE_MINS, 20) ?: 20).coerceIn(1, 1440)

        acquireWakeLock(ringDuration)

        val lang = com.example.util.AppLanguageManager.readLanguage(applicationContext)
        val (timeStr, amPm) = BengaliUtils.formatAlarmTime12Hr(hour24, minute, lang)
        val soundLabel = SoundAndHaptics.getSoundDisplayName(soundType, customName, lang)
        val localizedLabel = BengaliUtils.localizeAlarmLabel(label, lang)

        val notification = ClockNotificationHelper.buildAlarmRingingNotification(
            context = applicationContext,
            alarmLabel = localizedLabel,
            timeFormatted = "$timeStr $amPm",
            soundLabel = soundLabel,
            customSnoozeEnabled = customSnoozeEnabled,
            customSnoozeMinutes = customSnoozeMins
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    ClockNotificationHelper.NOTIF_ID_ALARM,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(ClockNotificationHelper.NOTIF_ID_ALARM, notification)
            }
        } catch (_: Throwable) {
            ClockNotificationHelper.showAlarmRingingNotification(
                context = applicationContext,
                alarmLabel = label,
                timeFormatted = "$timeStr $amPm",
                soundLabel = soundLabel,
                customSnoozeEnabled = customSnoozeEnabled,
                customSnoozeMinutes = customSnoozeMins
            )
        }

        // Start alarm sound playback with alarm lock so UI transitions never accidentally stop it
        SoundAndHaptics.startSoundPlayback(
            context = applicationContext,
            soundType = soundType,
            customSoundUriOrPath = customUri,
            loop = true,
            isAlarmRinging = true
        )

        // Notify ViewModel so if the app is open, the full-screen AlarmRingingOverlay appears immediately
        NotificationActionBus.emitAction(
            action = NotificationControlAction.ALARM_SYSTEM_RING_NOW,
            alarmId = alarmId
        )

        autoStopJob?.cancel()
        autoStopJob = serviceScope.launch {
            delay(ringDuration * 60_000L)
            isAlarmRingingActive = false
            SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
            ClockNotificationHelper.cancelAlarmNotification(applicationContext)
            if (WidgetInteractiveEngine.isAnyLiveClockRunning(applicationContext)) {
                promoteToLiveClockForeground()
                startLiveTickerLoop()
            } else {
                stopRingingAndSelf(removeNotification = true)
            }
        }

        return START_REDELIVER_INTENT
    }

    private fun promoteToLiveClockForeground() {
        val lang = com.example.util.AppLanguageManager.readLanguage(applicationContext)
        val swSnap = WidgetInteractiveEngine.readPersistedStopwatchSnapshot(applicationContext)
        val timerSnap = WidgetInteractiveEngine.readPersistedTimerSnapshot(applicationContext)
        val (notifId, notification) = if (swSnap.isRunning) {
            ClockNotificationHelper.NOTIF_ID_STOPWATCH to ClockNotificationHelper.buildStopwatchNotification(
                context = applicationContext,
                formattedTimeBengali = BengaliUtils.formatStopwatchMain(swSnap.elapsedMs, lang),
                lapsCountBengali = BengaliUtils.formatNumber(swSnap.lapsCount, lang),
                isRunning = true
            )
        } else {
            ClockNotificationHelper.NOTIF_ID_TIMER to ClockNotificationHelper.buildTimerNotification(
                context = applicationContext,
                formattedTimeBengali = BengaliUtils.formatCountdownHMS(timerSnap.remainingMs, lang),
                label = timerSnap.label,
                isRunning = true,
                isCompleted = false
            )
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    notifId,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(notifId, notification)
            }
        } catch (_: Throwable) {
        }
    }

    private fun startLiveTickerLoop() {
        if (liveTickerJob?.isActive == true) return
        liveTickerJob = serviceScope.launch {
            while (WidgetInteractiveEngine.isAnyLiveClockRunning(applicationContext)) {
                WidgetInteractiveEngine.tickFromLiveService(applicationContext)
                delay(1000L)
            }
            if (!isAlarmRingingActive) {
                stopRingingAndSelf(removeNotification = false)
            }
        }
    }

    private fun acquireWakeLock(durationMinutes: Int) {
        try {
            releaseWakeLock()
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            wakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "TimeCraft:AlarmRingingWakeLock"
            ).apply {
                setReferenceCounted(false)
                acquire((durationMinutes.coerceIn(1, 180) * 60_000L) + 15_000L)
            }
        } catch (_: Throwable) {
        }
    }

    private fun releaseWakeLock() {
        try {
            wakeLock?.let {
                if (it.isHeld) it.release()
            }
        } catch (_: Throwable) {
        } finally {
            wakeLock = null
        }
    }

    private fun stopRingingAndSelf(removeNotification: Boolean = true) {
        autoStopJob?.cancel()
        liveTickerJob?.cancel()
        releaseWakeLock()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(
                    if (removeNotification) STOP_FOREGROUND_REMOVE else STOP_FOREGROUND_DETACH
                )
            } else {
                @Suppress("DEPRECATION")
                stopForeground(removeNotification)
            }
        } catch (_: Throwable) {
        }
        stopSelf()
    }

    override fun onDestroy() {
        autoStopJob?.cancel()
        liveTickerJob?.cancel()
        serviceScope.cancel()
        releaseWakeLock()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_RINGING = "${com.example.BuildConfig.APPLICATION_ID}.notification.ACTION_START_RINGING"
        const val ACTION_STOP_RINGING = "${com.example.BuildConfig.APPLICATION_ID}.notification.ACTION_STOP_RINGING"
        const val ACTION_ENSURE_LIVE_TICKER = "${com.example.BuildConfig.APPLICATION_ID}.notification.ACTION_ENSURE_LIVE_TICKER"
        const val ACTION_STOP_LIVE_TICKER = "${com.example.BuildConfig.APPLICATION_ID}.notification.ACTION_STOP_LIVE_TICKER"
        const val EXTRA_REMOVE_NOTIFICATION = "extra_remove_notification"

        fun startRingingService(context: Context, sourceIntent: Intent) {
            val appContext = context.applicationContext
            val serviceIntent = Intent(appContext, AlarmRingingService::class.java).apply {
                action = ACTION_START_RINGING
                putExtras(sourceIntent)
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appContext.startForegroundService(serviceIntent)
                } else {
                    appContext.startService(serviceIntent)
                }
            } catch (_: Throwable) {
                try {
                    appContext.startService(serviceIntent)
                } catch (_: Throwable) {
                }
            }
        }

        fun stopRingingService(context: Context) {
            val appContext = context.applicationContext
            val serviceIntent = Intent(appContext, AlarmRingingService::class.java).apply {
                action = ACTION_STOP_RINGING
            }
            try {
                appContext.startService(serviceIntent)
            } catch (_: Throwable) {
                try {
                    appContext.stopService(Intent(appContext, AlarmRingingService::class.java))
                } catch (_: Throwable) {
                }
            }
        }

        fun ensureLiveTickerService(context: Context) {
            val appContext = context.applicationContext
            val serviceIntent = Intent(appContext, AlarmRingingService::class.java).apply {
                action = ACTION_ENSURE_LIVE_TICKER
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appContext.startForegroundService(serviceIntent)
                } else {
                    appContext.startService(serviceIntent)
                }
            } catch (_: Throwable) {
                try {
                    appContext.startService(serviceIntent)
                } catch (_: Throwable) {
                }
            }
        }

        fun stopLiveTickerServiceIfIdle(context: Context, removeNotification: Boolean = false) {
            val appContext = context.applicationContext
            val serviceIntent = Intent(appContext, AlarmRingingService::class.java).apply {
                action = ACTION_STOP_LIVE_TICKER
                putExtra(EXTRA_REMOVE_NOTIFICATION, removeNotification)
            }
            try {
                appContext.startService(serviceIntent)
            } catch (_: Throwable) {
            }
        }
    }
}
