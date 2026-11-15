package com.example.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.util.AppLanguage
import com.example.util.AppLanguageManager
import com.example.util.BengaliUtils

object ClockNotificationHelper {
    private const val CHANNEL_LIVE_CLOCK = "timecraft_live_clock_channel_v3"
    private const val CHANNEL_ALARM_ALERT = "timecraft_alarm_alert_channel_v4"

    internal const val NOTIF_ID_TIMER = 2001
    internal const val NOTIF_ID_STOPWATCH = 2002
    internal const val NOTIF_ID_ALARM = 2003

    @Volatile
    private var cachedAppIconBitmap: Bitmap? = null

    fun ensureChannelsCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val lang = AppLanguageManager.readLanguage(context)

            val liveChannel = NotificationChannel(
                CHANNEL_LIVE_CLOCK,
                if (lang == AppLanguage.ENGLISH) "Live Timer & Stopwatch" else "টাইমার ও স্টপওয়াচ লাইভ নোটিফিকেশন",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = if (lang == AppLanguage.ENGLISH) {
                    "Shows live elapsed or remaining time while timer or stopwatch runs"
                } else {
                    "টাইমার ও স্টপওয়াচ চলাকালীন ফোনের স্ট্যাটাস বারে লাইভ সময় দেখায়"
                }
                setShowBadge(false)
                setSound(null, null)
            }

            val alarmChannel = NotificationChannel(
                CHANNEL_ALARM_ALERT,
                if (lang == AppLanguage.ENGLISH) "Time Craft Alarms & Alerts" else "Time Craft অ্যালার্ম ও টাইমার অ্যালার্ট",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = if (lang == AppLanguage.ENGLISH) {
                    "Ringing alarms and completed timer alerts"
                } else {
                    "অ্যালার্ম ও টাইমার বাজলে অ্যাপের নিজস্ব সাউন্ডসহ নোটিফিকেশন দেখায়"
                }
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 150, 300)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
                setSound(null, null)
            }

            manager.createNotificationChannel(liveChannel)
            manager.createNotificationChannel(alarmChannel)
        }
    }

    private fun getOrCreateAppIconBitmap(): Bitmap {
        cachedAppIconBitmap?.let { return it }
        val sizePx = 144
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cx = sizePx / 2f
        val cy = sizePx / 2f

        // Material 3 Google Blue outer circle (#1A73E8)
        paint.style = Paint.Style.FILL
        paint.color = 0xFF1A73E8.toInt()
        canvas.drawCircle(cx, cy, 66f, paint)

        // Soft Blue inner ring (#D3E3FD)
        paint.color = 0xFFD3E3FD.toInt()
        canvas.drawCircle(cx, cy, 50f, paint)

        // Core Blue face (#1A73E8)
        paint.color = 0xFF1A73E8.toInt()
        canvas.drawCircle(cx, cy, 38f, paint)

        // Crisp White clock hands
        paint.color = 0xFFFFFFFF.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(cx, cy, cx - 18f, cy - 12f, paint)
        canvas.drawLine(cx, cy, cx + 22f, cy - 14f, paint)

        // Coral dot center (#EA4335)
        paint.style = Paint.Style.FILL
        paint.color = 0xFFEA4335.toInt()
        canvas.drawCircle(cx, cy, 6f, paint)

        cachedAppIconBitmap = bmp
        return bmp
    }

    private fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun buildTimerNotification(
        context: Context,
        formattedTimeBengali: String,
        label: String,
        isRunning: Boolean,
        isCompleted: Boolean = false
    ): Notification {
        ensureChannelsCreated(context)
        val lang = AppLanguageManager.readLanguage(context)
        val localizedLabel = BengaliUtils.localizeTimerLabel(label, lang)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_OPEN_TAB", "TIMER")
        }
        val contentPending = PendingIntent.getActivity(
            context,
            301,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val plusOneAction = buildActionPendingIntent(
            context,
            NotificationControlAction.TIMER_ADD_ONE_MINUTE,
            304
        )
        val toggleAction = buildActionPendingIntent(
            context,
            NotificationControlAction.TIMER_TOGGLE_PAUSE,
            302
        )
        val stopAction = buildActionPendingIntent(
            context,
            NotificationControlAction.TIMER_STOP_RESET,
            303
        )

        val channelId = if (isCompleted) CHANNEL_ALARM_ALERT else CHANNEL_LIVE_CLOCK
        val title = if (lang == AppLanguage.ENGLISH) {
            when {
                isCompleted -> "⏰ $localizedLabel finished!"
                isRunning -> "$localizedLabel • $formattedTimeBengali"
                else -> "$localizedLabel (Paused) • $formattedTimeBengali"
            }
        } else {
            when {
                isCompleted -> "⏰ $localizedLabel শেষ হয়েছে!"
                isRunning -> "$localizedLabel • $formattedTimeBengali"
                else -> "$localizedLabel (বিরতি) • $formattedTimeBengali"
            }
        }

        val bodyText = if (isCompleted) {
            if (lang == AppLanguage.ENGLISH) {
                "Time is up — tap +1 min or Stop"
            } else {
                "সময় পূর্ণ হয়েছে — +১ মিনিট বা বন্ধ করুন"
            }
        } else if (isRunning) {
            if (lang == AppLanguage.ENGLISH) "Running • Tap to open timer" else "চলমান • টাইমার খুলতে ট্যাপ করুন"
        } else {
            if (lang == AppLanguage.ENGLISH) "Paused • Tap Start to continue" else "বিরতি দেওয়া আছে • পুনরায় শুরু করতে ট্যাপ করুন"
        }

        val plusOneLabel = if (lang == AppLanguage.ENGLISH) "+1 min" else "+১ মিনিট"
        val toggleLabel = if (lang == AppLanguage.ENGLISH) {
            if (isRunning) "Pause" else "Start"
        } else {
            if (isRunning) "বিরতি" else "চালান"
        }
        val stopLabel = if (isCompleted) {
            if (lang == AppLanguage.ENGLISH) "Stop" else "বন্ধ করুন"
        } else {
            if (lang == AppLanguage.ENGLISH) "Reset" else "রিসেট / বন্ধ"
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_timecraft_clock)
            .setLargeIcon(getOrCreateAppIconBitmap())
            .setColor(0xFF1A73E8.toInt())
            .setContentTitle(title)
            .setContentText(bodyText)
            .setContentIntent(contentPending)
            .setOngoing(isRunning)
            .setOnlyAlertOnce(!isCompleted)
            .setSilent(!isCompleted)
            .setPriority(
                if (isCompleted) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_LOW
            )

        if (isCompleted) {
            builder.addAction(0, plusOneLabel, plusOneAction)
            builder.addAction(0, stopLabel, stopAction)
        } else {
            builder.addAction(0, toggleLabel, toggleAction)
            builder.addAction(0, stopLabel, stopAction)
        }

        return builder.build()
    }

    fun showOrUpdateTimerNotification(
        context: Context,
        formattedTimeBengali: String,
        label: String,
        isRunning: Boolean,
        isCompleted: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return
        val notification = buildTimerNotification(
            context = context,
            formattedTimeBengali = formattedTimeBengali,
            label = label,
            isRunning = isRunning,
            isCompleted = isCompleted
        )
        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_TIMER, notification)
        } catch (_: SecurityException) {
        }
    }

    fun cancelTimerNotification(context: Context) {
        try {
            NotificationManagerCompat.from(context).cancel(NOTIF_ID_TIMER)
        } catch (_: Throwable) {
        }
    }

    fun buildStopwatchNotification(
        context: Context,
        formattedTimeBengali: String,
        lapsCountBengali: String,
        isRunning: Boolean
    ): Notification {
        ensureChannelsCreated(context)
        val lang = AppLanguageManager.readLanguage(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_OPEN_TAB", "STOPWATCH")
        }
        val contentPending = PendingIntent.getActivity(
            context,
            401,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleAction = buildActionPendingIntent(
            context,
            NotificationControlAction.STOPWATCH_TOGGLE_PAUSE,
            402
        )
        val stopAction = buildActionPendingIntent(
            context,
            NotificationControlAction.STOPWATCH_STOP_RESET,
            403
        )

        val title = if (lang == AppLanguage.ENGLISH) {
            if (isRunning) "Stopwatch running • $formattedTimeBengali" else "Stopwatch paused • $formattedTimeBengali"
        } else {
            if (isRunning) "স্টপওয়াচ চলছে • $formattedTimeBengali" else "স্টপওয়াচ থামানো • $formattedTimeBengali"
        }
        val content = if (lang == AppLanguage.ENGLISH) "Laps recorded: $lapsCountBengali" else "মোট ল্যাপ: $lapsCountBengali টি"
        val toggleLabel = if (lang == AppLanguage.ENGLISH) {
            if (isRunning) "Pause" else "Resume"
        } else {
            if (isRunning) "থামুন" else "চালান"
        }
        val resetLabel = if (lang == AppLanguage.ENGLISH) "Reset" else "রিসেট"

        return NotificationCompat.Builder(context, CHANNEL_LIVE_CLOCK)
            .setSmallIcon(R.drawable.ic_stat_timecraft_clock)
            .setLargeIcon(getOrCreateAppIconBitmap())
            .setColor(0xFF1A73E8.toInt())
            .setContentTitle(title)
            .setContentText(content)
            .setContentIntent(contentPending)
            .setOngoing(isRunning)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, toggleLabel, toggleAction)
            .addAction(0, resetLabel, stopAction)
            .build()
    }

    fun showOrUpdateStopwatchNotification(
        context: Context,
        formattedTimeBengali: String,
        lapsCountBengali: String,
        isRunning: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        val notification = buildStopwatchNotification(
            context = context,
            formattedTimeBengali = formattedTimeBengali,
            lapsCountBengali = lapsCountBengali,
            isRunning = isRunning
        )
        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_STOPWATCH, notification)
        } catch (_: SecurityException) {
        }
    }

    fun cancelStopwatchNotification(context: Context) {
        try {
            NotificationManagerCompat.from(context).cancel(NOTIF_ID_STOPWATCH)
        } catch (_: Throwable) {
        }
    }

    fun buildAlarmRingingNotification(
        context: Context,
        alarmLabel: String,
        timeFormatted: String,
        soundLabel: String,
        customSnoozeEnabled: Boolean = false,
        customSnoozeMinutes: Int = 10
    ): Notification {
        ensureChannelsCreated(context)
        val lang = AppLanguageManager.readLanguage(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_OPEN_TAB", "ALARM")
        }
        val contentPending = PendingIntent.getActivity(
            context,
            501,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snooze30MinOnceAction = buildActionPendingIntent(
            context = context,
            action = NotificationControlAction.ALARM_SNOOZE_DEFAULT_30,
            requestCode = 502,
            snoozeMinutes = 30
        )
        val dismissAction = buildActionPendingIntent(
            context = context,
            action = NotificationControlAction.ALARM_DISMISS,
            requestCode = 503
        )

        val title = if (lang == AppLanguage.ENGLISH) {
            "Alarm ringing • $timeFormatted"
        } else {
            "অ্যালার্ম বাজছে! • $timeFormatted"
        }
        val content = if (lang == AppLanguage.ENGLISH) {
            "$alarmLabel • Tap below to snooze or dismiss"
        } else {
            "$alarmLabel • বন্ধ বা স্নুজ করতে নিচের বাটনে ট্যাপ করুন"
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ALARM_ALERT)
            .setSmallIcon(R.drawable.ic_stat_timecraft_clock)
            .setLargeIcon(getOrCreateAppIconBitmap())
            .setColor(0xFF1A73E8.toInt())
            .setContentTitle(title)
            .setContentText(content)
            .setContentIntent(contentPending)
            .setFullScreenIntent(contentPending, true)
            .setOngoing(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)

        val safeCustomMins = customSnoozeMinutes.coerceIn(1, 1440)
        if (customSnoozeEnabled && safeCustomMins != 30) {
            val customSnoozePending = buildActionPendingIntent(
                context = context,
                action = NotificationControlAction.ALARM_SNOOZE_CUSTOM,
                requestCode = 504,
                snoozeMinutes = safeCustomMins
            )
            val customDurationLabel = BengaliUtils.formatSnoozeDurationLabel(safeCustomMins, lang)
            val customActionTitle = if (lang == AppLanguage.ENGLISH) {
                "Snooze $customDurationLabel"
            } else {
                "$customDurationLabel পর"
            }
            builder.addAction(0, customActionTitle, customSnoozePending)
        }

        val default30Label = if (lang == AppLanguage.ENGLISH) "Snooze 30 min" else "৩০ মিনিট পর"
        val dismissLabel = if (lang == AppLanguage.ENGLISH) "Dismiss" else "বন্ধ করুন"
        builder.addAction(0, default30Label, snooze30MinOnceAction)
        builder.addAction(0, dismissLabel, dismissAction)

        return builder.build()
    }

    fun showAlarmRingingNotification(
        context: Context,
        alarmLabel: String,
        timeFormatted: String,
        soundLabel: String,
        customSnoozeEnabled: Boolean = false,
        customSnoozeMinutes: Int = 10
    ) {
        if (!hasNotificationPermission(context)) return
        val notification = buildAlarmRingingNotification(
            context = context,
            alarmLabel = alarmLabel,
            timeFormatted = timeFormatted,
            soundLabel = soundLabel,
            customSnoozeEnabled = customSnoozeEnabled,
            customSnoozeMinutes = customSnoozeMinutes
        )
        try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_ALARM, notification)
        } catch (_: SecurityException) {
        }
    }

    fun cancelAlarmNotification(context: Context) {
        try {
            NotificationManagerCompat.from(context).cancel(NOTIF_ID_ALARM)
        } catch (_: Throwable) {
        }
    }

    private fun buildActionPendingIntent(
        context: Context,
        action: NotificationControlAction,
        requestCode: Int,
        snoozeMinutes: Int = 30
    ): PendingIntent {
        val intent = Intent(context, ClockActionReceiver::class.java).apply {
            this.action = "${com.example.BuildConfig.APPLICATION_ID}.notification.ACTION_${action.name}"
            putExtra(ClockActionReceiver.EXTRA_ACTION_NAME, action.name)
            putExtra(ClockActionReceiver.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
