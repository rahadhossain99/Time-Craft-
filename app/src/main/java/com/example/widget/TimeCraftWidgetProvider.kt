package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.util.SizeF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import com.example.data.AlarmDatabase
import com.example.data.AlarmEntity
import com.example.notification.AlarmRingingService
import com.example.notification.ClockNotificationHelper
import com.example.notification.SystemAlarmScheduler
import com.example.util.AppLanguage
import com.example.util.AppLanguageManager
import com.example.util.BengaliUtils
import com.example.util.SoundAndHaptics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class BauhausWidgetType {
    ALARM,
    TIMER,
    STOPWATCH
}

enum class WidgetCommandType {
    TIMER_PLUS_1,
    TIMER_PLUS_5,
    TIMER_TOGGLE,
    TIMER_RESET,
    TIMER_SYNC_FROM_PREFS,
    STOPWATCH_TOGGLE,
    STOPWATCH_LAP,
    STOPWATCH_RESET,
    STOPWATCH_SYNC_FROM_PREFS
}

data class PersistedStopwatchSnapshot(
    val elapsedMs: Long,
    val isRunning: Boolean,
    val lapsCount: Int,
    val lastLapMs: Long,
    val baseRealtimeMs: Long = 0L
)

data class PersistedTimerSnapshot(
    val remainingMs: Long,
    val isRunning: Boolean,
    val endRealtimeMs: Long = 0L,
    val label: String = "ফোকাস টাইমার",
    val isCompleted: Boolean = false
)

/**
 * Shared engine that powers live interactive state on the 3 Home Screen Widgets
 * AND synchronizes 100% conflict-free with ClockViewModel using monotonic SystemClock.elapsedRealtime()
 * anchors so the Widget Stopwatch/Timer and In-App Stopwatch/Timer never drift, clash, or stop.
 */
object WidgetInteractiveEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private const val PREFS_NAME = "timecraft_interactive_widgets"

    // Alarm Widget Keys
    private const val KEY_SELECTED_ALARM_INDEX = "selected_alarm_index"
    private const val KEY_CACHED_ALARMS_JSON = "cached_alarms_json_v1"

    // Timer Widget Keys
    private const val KEY_TIMER_REMAINING_MS = "timer_remaining_ms"
    private const val KEY_TIMER_RUNNING = "timer_running"
    private const val KEY_TIMER_COMPLETED = "timer_completed"
    private const val KEY_TIMER_LAST_TICK_REALTIME = "timer_last_tick_realtime"
    private const val KEY_TIMER_END_REALTIME_MS = "timer_end_realtime_ms"
    private const val KEY_TIMER_LABEL = "timer_label"

    // Stopwatch Widget Keys
    private const val KEY_SW_ELAPSED_MS = "sw_elapsed_ms"
    private const val KEY_SW_RUNNING = "sw_running"
    private const val KEY_SW_LAPS_COUNT = "sw_laps_count"
    private const val KEY_SW_LAST_LAP_MS = "sw_last_lap_ms"
    private const val KEY_SW_LAST_TICK_REALTIME = "sw_last_tick_realtime"
    private const val KEY_SW_BASE_REALTIME_MS = "sw_base_realtime_ms"

    private var alarmCountdownTickerJob: Job? = null
    private var timerTickerJob: Job? = null
    private var stopwatchTickerJob: Job? = null

    @Volatile
    private var isAppViewModelAttached: Boolean = false

    @Volatile
    private var isAppInForeground: Boolean = false

    private val _widgetCommands = MutableSharedFlow<WidgetCommandType>(extraBufferCapacity = 16)
    val widgetCommands: SharedFlow<WidgetCommandType> = _widgetCommands.asSharedFlow()

    fun refreshAllWidgets(context: Context) {
        val appContext = context.applicationContext
        refreshAlarmWidgets(appContext)
        refreshTimerWidgets(appContext)
        refreshStopwatchWidgets(appContext)
    }

    fun setAppViewModelAttached(attached: Boolean, context: Context? = null) {
        isAppViewModelAttached = attached
        if (!attached) {
            isAppInForeground = false
            context?.applicationContext?.let { appContext ->
                if (readPersistedStopwatchSnapshot(appContext).isRunning) {
                    ensureWidgetStopwatchTicker(appContext)
                    AlarmRingingService.ensureLiveTickerService(appContext)
                }
                if (readPersistedTimerSnapshot(appContext).isRunning) {
                    ensureWidgetTimerTicker(appContext)
                    AlarmRingingService.ensureLiveTickerService(appContext)
                }
            }
        }
    }

    fun onAppForegroundChanged(context: Context, inForeground: Boolean) {
        val appContext = context.applicationContext
        isAppInForeground = inForeground
        if (inForeground) {
            isAppViewModelAttached = true
        } else {
            val swSnap = readPersistedStopwatchSnapshot(appContext)
            if (swSnap.isRunning) {
                ensureWidgetStopwatchTicker(appContext)
                AlarmRingingService.ensureLiveTickerService(appContext)
            }
            val timerSnap = readPersistedTimerSnapshot(appContext)
            if (timerSnap.isRunning) {
                ensureWidgetTimerTicker(appContext)
                AlarmRingingService.ensureLiveTickerService(appContext)
            }
        }
    }

    fun isAnyLiveClockRunning(context: Context): Boolean {
        return readPersistedStopwatchSnapshot(context).isRunning ||
            readPersistedTimerSnapshot(context).isRunning
    }

    fun readPersistedStopwatchSnapshot(context: Context): PersistedStopwatchSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedElapsed = prefs.getLong(KEY_SW_ELAPSED_MS, 0L)
        val running = prefs.getBoolean(KEY_SW_RUNNING, false)
        val laps = prefs.getInt(KEY_SW_LAPS_COUNT, 0)
        val lastLap = prefs.getLong(KEY_SW_LAST_LAP_MS, 0L)
        val baseRealtime = prefs.getLong(KEY_SW_BASE_REALTIME_MS, 0L)
        val lastTick = prefs.getLong(KEY_SW_LAST_TICK_REALTIME, 0L)
        val nowRealtime = SystemClock.elapsedRealtime()

        val computedElapsed = if (running) {
            when {
                baseRealtime > 0L && nowRealtime >= baseRealtime -> {
                    (nowRealtime - baseRealtime).coerceAtLeast(savedElapsed)
                }
                lastTick > 0L && nowRealtime > lastTick -> {
                    savedElapsed + (nowRealtime - lastTick).coerceAtLeast(0L)
                }
                else -> savedElapsed
            }
        } else {
            savedElapsed
        }
        val effectiveBase = if (running) (nowRealtime - computedElapsed) else 0L
        return PersistedStopwatchSnapshot(
            elapsedMs = computedElapsed,
            isRunning = running,
            lapsCount = laps,
            lastLapMs = lastLap,
            baseRealtimeMs = effectiveBase
        )
    }

    fun readPersistedTimerSnapshot(context: Context): PersistedTimerSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedRemaining = prefs.getLong(KEY_TIMER_REMAINING_MS, 0L)
        val running = prefs.getBoolean(KEY_TIMER_RUNNING, false)
        val completed = prefs.getBoolean(KEY_TIMER_COMPLETED, false)
        val endRealtime = prefs.getLong(KEY_TIMER_END_REALTIME_MS, 0L)
        val lastTick = prefs.getLong(KEY_TIMER_LAST_TICK_REALTIME, 0L)
        val lang = AppLanguageManager.readLanguage(context)
        val defaultLabel = if (lang == AppLanguage.ENGLISH) "Focus Timer" else "ফোকাস টাইমার"
        val savedLabel = prefs.getString(KEY_TIMER_LABEL, null)?.takeIf { it.isNotBlank() } ?: defaultLabel
        val nowRealtime = SystemClock.elapsedRealtime()

        val computedRem = if (running) {
            when {
                endRealtime > 0L -> (endRealtime - nowRealtime).coerceAtLeast(0L)
                lastTick > 0L && nowRealtime > lastTick -> (savedRemaining - (nowRealtime - lastTick)).coerceAtLeast(0L)
                else -> savedRemaining
            }
        } else {
            savedRemaining
        }
        val stillRunning = running && computedRem > 0L
        val effectiveCompleted = !stillRunning && computedRem <= 0L && (completed || running)
        return PersistedTimerSnapshot(
            remainingMs = computedRem,
            isRunning = stillRunning,
            endRealtimeMs = if (stillRunning) (nowRealtime + computedRem) else 0L,
            label = savedLabel,
            isCompleted = effectiveCompleted
        )
    }

    fun tickFromLiveService(context: Context) {
        val appContext = context.applicationContext
        val lang = AppLanguageManager.readLanguage(appContext)

        val swSnap = readPersistedStopwatchSnapshot(appContext)
        if (swSnap.isRunning) {
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_SW_ELAPSED_MS, swSnap.elapsedMs)
                .putLong(KEY_SW_LAST_TICK_REALTIME, SystemClock.elapsedRealtime())
                .apply()
            refreshStopwatchWidgets(appContext)
            if (!isAppInForeground) {
                ClockNotificationHelper.showOrUpdateStopwatchNotification(
                    context = appContext,
                    formattedTimeBengali = BengaliUtils.formatStopwatchMain(swSnap.elapsedMs, lang),
                    lapsCountBengali = BengaliUtils.formatNumber(swSnap.lapsCount, lang),
                    isRunning = true
                )
            }
        }

        val timerSnap = readPersistedTimerSnapshot(appContext)
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val wasTimerMarkedRunning = prefs.getBoolean(KEY_TIMER_RUNNING, false)
        if (wasTimerMarkedRunning) {
            if (timerSnap.remainingMs <= 0L) {
                prefs.edit()
                    .putLong(KEY_TIMER_REMAINING_MS, 0L)
                    .putBoolean(KEY_TIMER_RUNNING, false)
                    .putBoolean(KEY_TIMER_COMPLETED, true)
                    .putLong(KEY_TIMER_END_REALTIME_MS, 0L)
                    .putLong(KEY_TIMER_LAST_TICK_REALTIME, 0L)
                    .apply()
                if (!isAppInForeground) {
                    SoundAndHaptics.startTimerCompletionSound(
                        context = appContext,
                        loop = true,
                        isAlarmRinging = true,
                        onComplete = {
                            prefs.edit().putBoolean(KEY_TIMER_COMPLETED, false).apply()
                            ClockNotificationHelper.cancelTimerNotification(appContext)
                            if (isAppViewModelAttached) {
                                _widgetCommands.tryEmit(WidgetCommandType.TIMER_SYNC_FROM_PREFS)
                            }
                        }
                    )
                    ClockNotificationHelper.showOrUpdateTimerNotification(
                        context = appContext,
                        formattedTimeBengali = BengaliUtils.formatCountdownHMS(0L, lang),
                        label = timerSnap.label,
                        isRunning = false,
                        isCompleted = true
                    )
                }
                if (isAppViewModelAttached) {
                    _widgetCommands.tryEmit(WidgetCommandType.TIMER_SYNC_FROM_PREFS)
                }
                refreshTimerWidgets(appContext)
            } else {
                prefs.edit()
                    .putLong(KEY_TIMER_REMAINING_MS, timerSnap.remainingMs)
                    .putLong(KEY_TIMER_LAST_TICK_REALTIME, SystemClock.elapsedRealtime())
                    .apply()
                refreshTimerWidgets(appContext)
                if (!isAppInForeground) {
                    ClockNotificationHelper.showOrUpdateTimerNotification(
                        context = appContext,
                        formattedTimeBengali = BengaliUtils.formatCountdownHMS(timerSnap.remainingMs, lang),
                        label = timerSnap.label,
                        isRunning = true,
                        isCompleted = false
                    )
                }
            }
        }
    }

    // --- ALARM WIDGET CACHE & ACTIONS ---

    private fun saveCachedAlarmsToPrefs(context: Context, alarms: List<AlarmEntity>) {
        try {
            val arr = JSONArray()
            for (a in alarms) {
                val obj = JSONObject().apply {
                    put("id", a.id)
                    put("hour24", a.hour24)
                    put("minute", a.minute)
                    put("label", a.label)
                    put("daysCsv", a.daysCsv)
                    put("isEnabled", a.isEnabled)
                    put("soundType", a.soundType)
                }
                arr.put(obj)
            }
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CACHED_ALARMS_JSON, arr.toString())
                .apply()
        } catch (_: Throwable) {
        }
    }

    internal fun readCachedAlarmsFromPrefs(context: Context): List<AlarmEntity> {
        val result = mutableListOf<AlarmEntity>()
        try {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_CACHED_ALARMS_JSON, null)
            if (!raw.isNullOrBlank()) {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    result.add(
                        AlarmEntity(
                            id = obj.optInt("id", i + 1),
                            hour24 = obj.optInt("hour24", 6),
                            minute = obj.optInt("minute", 30),
                            label = obj.optString("label", "Morning Start"),
                            daysCsv = obj.optString("daysCsv", "0,1,2,3,4,5"),
                            isEnabled = obj.optBoolean("isEnabled", true),
                            soundType = obj.optString("soundType", "DEFAULT_BELL")
                        )
                    )
                }
            }
        } catch (_: Throwable) {
        }
        if (result.isEmpty()) {
            result.add(
                AlarmEntity(
                    id = 1,
                    hour24 = 6,
                    minute = 30,
                    label = "Morning Start",
                    daysCsv = "0,1,2,3,4,5",
                    isEnabled = true,
                    soundType = "DEFAULT_BELL"
                )
            )
        }
        return result
    }

    fun handleAlarmAction(context: Context, action: String, pendingResult: BroadcastReceiver.PendingResult? = null) {
        val appContext = context.applicationContext
        SoundAndHaptics.performMechanicalClick(appContext)
        scope.launch(Dispatchers.IO) {
            try {
                val dao = AlarmDatabase.getInstance(appContext).alarmDao()
                val alarms = dao.getAllAlarms().first()
                if (alarms.isNotEmpty()) {
                    val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    var idx = prefs.getInt(KEY_SELECTED_ALARM_INDEX, 0).coerceIn(0, alarms.lastIndex)

                    when (action) {
                        TimeCraftWidgetProvider.ACTION_ALARM_PREV -> {
                            idx = if (idx - 1 < 0) alarms.lastIndex else idx - 1
                            prefs.edit().putInt(KEY_SELECTED_ALARM_INDEX, idx).apply()
                        }
                        TimeCraftWidgetProvider.ACTION_ALARM_NEXT -> {
                            idx = (idx + 1) % alarms.size
                            prefs.edit().putInt(KEY_SELECTED_ALARM_INDEX, idx).apply()
                        }
                        TimeCraftWidgetProvider.ACTION_ALARM_TOGGLE -> {
                            val target = alarms[idx]
                            dao.updateAlarm(target.copy(isEnabled = !target.isEnabled))
                        }
                    }
                    val updatedList = dao.getAllAlarms().first()
                    saveCachedAlarmsToPrefs(appContext, updatedList)
                    SystemAlarmScheduler.syncScheduledAlarms(appContext, updatedList)
                    renderAlarmWidgetsNow(appContext, updatedList)
                    ensureAlarmCountdownTicker(appContext)
                }
            } catch (_: Throwable) {
            } finally {
                runCatching { pendingResult?.finish() }
            }
        }
    }

    fun refreshAlarmWidgets(context: Context, providedAlarms: List<AlarmEntity>? = null) {
        val appContext = context.applicationContext
        if (providedAlarms != null) {
            saveCachedAlarmsToPrefs(appContext, providedAlarms)
            renderAlarmWidgetsNow(appContext, providedAlarms)
            ensureAlarmCountdownTicker(appContext)
            return
        }
        val cached = readCachedAlarmsFromPrefs(appContext)
        renderAlarmWidgetsNow(appContext, cached)

        scope.launch(Dispatchers.IO) {
            val dbAlarms = runCatching {
                AlarmDatabase.getInstance(appContext).alarmDao().getAllAlarms().first()
            }.getOrDefault(emptyList())
            if (dbAlarms.isNotEmpty()) {
                saveCachedAlarmsToPrefs(appContext, dbAlarms)
                renderAlarmWidgetsNow(appContext, dbAlarms)
            }
            ensureAlarmCountdownTicker(appContext)
        }
    }

    internal fun renderAlarmWidgetsNow(appContext: Context, alarms: List<AlarmEntity>) {
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val idx = if (alarms.isEmpty()) 0 else prefs.getInt(KEY_SELECTED_ALARM_INDEX, 0).coerceIn(0, alarms.lastIndex)
            val currentAlarm = alarms.getOrNull(idx)

            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(appContext, TimeCraftWidgetProvider::class.java))
            for (id in ids) {
                TimeCraftWidgetProvider.renderAlarmWidget(
                    context = appContext,
                    appWidgetManager = manager,
                    appWidgetId = id,
                    alarm = currentAlarm,
                    index = idx,
                    totalCount = alarms.size
                )
            }
        } catch (_: Throwable) {
        }
    }

    private fun ensureAlarmCountdownTicker(appContext: Context) {
        if (alarmCountdownTickerJob?.isActive == true) return
        alarmCountdownTickerJob = scope.launch(Dispatchers.Default) {
            while (true) {
                val sleepMs = (1005L - (System.currentTimeMillis() % 1000L)).coerceIn(250L, 1000L)
                delay(sleepMs)
                val manager = AppWidgetManager.getInstance(appContext) ?: break
                val ids = manager.getAppWidgetIds(ComponentName(appContext, TimeCraftWidgetProvider::class.java))
                if (ids.isEmpty()) break

                val alarms = readCachedAlarmsFromPrefs(appContext)
                renderAlarmWidgetsNow(appContext, alarms)
            }
        }
    }

    // --- TIMER WIDGET STATE & ACTIONS ---

    fun syncTimerFromApp(
        context: Context,
        remainingMs: Long,
        isRunning: Boolean,
        endRealtimeOverride: Long? = null,
        label: String? = null,
        isCompleted: Boolean = false
    ) {
        val appContext = context.applicationContext
        val nowRealtime = SystemClock.elapsedRealtime()
        val endRealtime = if (isRunning) (endRealtimeOverride ?: (nowRealtime + remainingMs)) else 0L
        val editor = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_TIMER_REMAINING_MS, remainingMs)
            .putBoolean(KEY_TIMER_RUNNING, isRunning)
            .putBoolean(KEY_TIMER_COMPLETED, isCompleted)
            .putLong(KEY_TIMER_END_REALTIME_MS, endRealtime)
            .putLong(KEY_TIMER_LAST_TICK_REALTIME, nowRealtime)
        if (!label.isNullOrBlank()) {
            editor.putString(KEY_TIMER_LABEL, label)
        }
        editor.apply()
        if (isRunning) {
            AlarmRingingService.ensureLiveTickerService(appContext)
            if (!isAppInForeground) {
                ensureWidgetTimerTicker(appContext)
            }
        } else {
            timerTickerJob?.cancel()
            timerTickerJob = null
            AlarmRingingService.stopLiveTickerServiceIfIdle(
                context = appContext,
                removeNotification = !isCompleted && remainingMs == 0L
            )
        }
        refreshTimerWidgets(appContext)
    }

    fun handleTimerAction(context: Context, action: String, pendingResult: BroadcastReceiver.PendingResult? = null) {
        val appContext = context.applicationContext
        val lang = AppLanguageManager.readLanguage(appContext)
        SoundAndHaptics.performMechanicalClick(appContext)

        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val snap = readPersistedTimerSnapshot(appContext)
            var remaining = snap.remainingMs
            var running = snap.isRunning
            val activeLabel = snap.label
            val nowRealtime = SystemClock.elapsedRealtime()

            var emittedCommand = WidgetCommandType.TIMER_SYNC_FROM_PREFS

            when (action) {
                TimerWidgetProvider.ACTION_TIMER_PLUS_1 -> {
                    val wasAtZeroOrCompleted = !running && (remaining <= 0L || snap.isCompleted)
                    SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
                    remaining = (remaining + 60_000L).coerceAtMost(99 * 3600_000L)
                    if (wasAtZeroOrCompleted) {
                        running = true
                    }
                    prefs.edit()
                        .putLong(KEY_TIMER_REMAINING_MS, remaining)
                        .putBoolean(KEY_TIMER_RUNNING, running)
                        .putBoolean(KEY_TIMER_COMPLETED, false)
                        .putLong(KEY_TIMER_END_REALTIME_MS, if (running) nowRealtime + remaining else 0L)
                        .putLong(KEY_TIMER_LAST_TICK_REALTIME, nowRealtime)
                        .apply()
                    if (wasAtZeroOrCompleted) {
                        ClockNotificationHelper.showOrUpdateTimerNotification(
                            context = appContext,
                            formattedTimeBengali = BengaliUtils.formatCountdownHMS(remaining, lang),
                            label = activeLabel,
                            isRunning = true,
                            isCompleted = false
                        )
                        AlarmRingingService.ensureLiveTickerService(appContext)
                        ensureWidgetTimerTicker(appContext)
                    }
                }
                TimerWidgetProvider.ACTION_TIMER_PLUS_5 -> {
                    val wasAtZeroOrCompleted = !running && (remaining <= 0L || snap.isCompleted)
                    SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
                    remaining = (remaining + 5 * 60_000L).coerceAtMost(99 * 3600_000L)
                    if (wasAtZeroOrCompleted) {
                        running = true
                    }
                    prefs.edit()
                        .putLong(KEY_TIMER_REMAINING_MS, remaining)
                        .putBoolean(KEY_TIMER_RUNNING, running)
                        .putBoolean(KEY_TIMER_COMPLETED, false)
                        .putLong(KEY_TIMER_END_REALTIME_MS, if (running) nowRealtime + remaining else 0L)
                        .putLong(KEY_TIMER_LAST_TICK_REALTIME, nowRealtime)
                        .apply()
                    if (wasAtZeroOrCompleted) {
                        ClockNotificationHelper.showOrUpdateTimerNotification(
                            context = appContext,
                            formattedTimeBengali = BengaliUtils.formatCountdownHMS(remaining, lang),
                            label = activeLabel,
                            isRunning = true,
                            isCompleted = false
                        )
                        AlarmRingingService.ensureLiveTickerService(appContext)
                        ensureWidgetTimerTicker(appContext)
                    }
                }
                TimerWidgetProvider.ACTION_TIMER_TOGGLE -> {
                    if (running) {
                        running = false
                        timerTickerJob?.cancel()
                        timerTickerJob = null
                        prefs.edit()
                            .putLong(KEY_TIMER_REMAINING_MS, remaining)
                            .putBoolean(KEY_TIMER_RUNNING, false)
                            .putBoolean(KEY_TIMER_COMPLETED, false)
                            .putLong(KEY_TIMER_END_REALTIME_MS, 0L)
                            .putLong(KEY_TIMER_LAST_TICK_REALTIME, nowRealtime)
                            .apply()
                        ClockNotificationHelper.showOrUpdateTimerNotification(
                            context = appContext,
                            formattedTimeBengali = BengaliUtils.formatCountdownHMS(remaining, lang),
                            label = activeLabel,
                            isRunning = false,
                            isCompleted = false
                        )
                        AlarmRingingService.stopLiveTickerServiceIfIdle(appContext)
                    } else {
                        if (remaining <= 0L) {
                            remaining = 60_000L
                        }
                        running = true
                        prefs.edit()
                            .putLong(KEY_TIMER_REMAINING_MS, remaining)
                            .putBoolean(KEY_TIMER_RUNNING, true)
                            .putBoolean(KEY_TIMER_COMPLETED, false)
                            .putLong(KEY_TIMER_END_REALTIME_MS, nowRealtime + remaining)
                            .putLong(KEY_TIMER_LAST_TICK_REALTIME, nowRealtime)
                            .apply()
                        ClockNotificationHelper.showOrUpdateTimerNotification(
                            context = appContext,
                            formattedTimeBengali = BengaliUtils.formatCountdownHMS(remaining, lang),
                            label = activeLabel,
                            isRunning = true,
                            isCompleted = false
                        )
                        AlarmRingingService.ensureLiveTickerService(appContext)
                        ensureWidgetTimerTicker(appContext)
                    }
                }
                TimerWidgetProvider.ACTION_TIMER_RESET -> {
                    running = false
                    remaining = 0L
                    timerTickerJob?.cancel()
                    timerTickerJob = null
                    SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
                    ClockNotificationHelper.cancelTimerNotification(appContext)
                    prefs.edit()
                        .putLong(KEY_TIMER_REMAINING_MS, 0L)
                        .putBoolean(KEY_TIMER_RUNNING, false)
                        .putBoolean(KEY_TIMER_COMPLETED, false)
                        .putLong(KEY_TIMER_END_REALTIME_MS, 0L)
                        .putLong(KEY_TIMER_LAST_TICK_REALTIME, 0L)
                        .apply()
                    AlarmRingingService.stopLiveTickerServiceIfIdle(
                        context = appContext,
                        removeNotification = true
                    )
                    emittedCommand = WidgetCommandType.TIMER_RESET
                }
            }
            refreshTimerWidgets(appContext)
            if (isAppViewModelAttached) {
                _widgetCommands.tryEmit(emittedCommand)
            }
        } finally {
            runCatching { pendingResult?.finish() }
        }
    }

    fun handleTimerAddOneMinuteFromNotification(context: Context) {
        val appContext = context.applicationContext
        val lang = AppLanguageManager.readLanguage(appContext)
        SoundAndHaptics.stopAllPlayback(forceStopAlarm = true)
        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val snap = readPersistedTimerSnapshot(appContext)
            val nowRealtime = SystemClock.elapsedRealtime()
            val newRemaining = (snap.remainingMs + 60_000L).coerceAtMost(99 * 3600_000L)
            timerTickerJob?.cancel()
            timerTickerJob = null
            prefs.edit()
                .putLong(KEY_TIMER_REMAINING_MS, newRemaining)
                .putBoolean(KEY_TIMER_RUNNING, true)
                .putBoolean(KEY_TIMER_COMPLETED, false)
                .putLong(KEY_TIMER_END_REALTIME_MS, nowRealtime + newRemaining)
                .putLong(KEY_TIMER_LAST_TICK_REALTIME, nowRealtime)
                .apply()
            ClockNotificationHelper.showOrUpdateTimerNotification(
                context = appContext,
                formattedTimeBengali = BengaliUtils.formatCountdownHMS(newRemaining, lang),
                label = snap.label,
                isRunning = true,
                isCompleted = false
            )
            AlarmRingingService.ensureLiveTickerService(appContext)
            if (!isAppInForeground) {
                ensureWidgetTimerTicker(appContext)
            }
            refreshTimerWidgets(appContext)
            if (isAppViewModelAttached) {
                _widgetCommands.tryEmit(WidgetCommandType.TIMER_SYNC_FROM_PREFS)
            }
        } catch (_: Throwable) {
        }
    }

    private fun ensureWidgetTimerTicker(appContext: Context) {
        if (timerTickerJob?.isActive == true) return
        timerTickerJob = scope.launch {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            while (prefs.getBoolean(KEY_TIMER_RUNNING, false)) {
                delay(1000L)
                val lang = AppLanguageManager.readLanguage(appContext)
                val snap = readPersistedTimerSnapshot(appContext)
                if (snap.remainingMs <= 0L) {
                    prefs.edit()
                        .putLong(KEY_TIMER_REMAINING_MS, 0L)
                        .putBoolean(KEY_TIMER_RUNNING, false)
                        .putBoolean(KEY_TIMER_COMPLETED, true)
                        .putLong(KEY_TIMER_END_REALTIME_MS, 0L)
                        .putLong(KEY_TIMER_LAST_TICK_REALTIME, 0L)
                        .apply()
                    if (!isAppInForeground) {
                        SoundAndHaptics.startTimerCompletionSound(
                            context = appContext,
                            loop = true,
                            isAlarmRinging = true,
                            onComplete = {
                                prefs.edit().putBoolean(KEY_TIMER_COMPLETED, false).apply()
                                ClockNotificationHelper.cancelTimerNotification(appContext)
                                if (isAppViewModelAttached) {
                                    _widgetCommands.tryEmit(WidgetCommandType.TIMER_SYNC_FROM_PREFS)
                                }
                            }
                        )
                        ClockNotificationHelper.showOrUpdateTimerNotification(
                            context = appContext,
                            formattedTimeBengali = BengaliUtils.formatCountdownHMS(0L, lang),
                            label = snap.label,
                            isRunning = false,
                            isCompleted = true
                        )
                    }
                    refreshTimerWidgets(appContext)
                    AlarmRingingService.stopLiveTickerServiceIfIdle(appContext)
                    if (isAppViewModelAttached) {
                        _widgetCommands.tryEmit(WidgetCommandType.TIMER_SYNC_FROM_PREFS)
                    }
                    break
                } else {
                    prefs.edit()
                        .putLong(KEY_TIMER_REMAINING_MS, snap.remainingMs)
                        .putLong(KEY_TIMER_LAST_TICK_REALTIME, SystemClock.elapsedRealtime())
                        .apply()
                    refreshTimerWidgets(appContext)
                    if (!isAppInForeground) {
                        ClockNotificationHelper.showOrUpdateTimerNotification(
                            context = appContext,
                            formattedTimeBengali = BengaliUtils.formatCountdownHMS(snap.remainingMs, lang),
                            label = snap.label,
                            isRunning = true,
                            isCompleted = false
                        )
                    }
                }
            }
        }
    }

    fun refreshTimerWidgets(context: Context) {
        try {
            val appContext = context.applicationContext
            val snap = readPersistedTimerSnapshot(appContext)
            if (snap.isRunning && !isAppInForeground) {
                ensureWidgetTimerTicker(appContext)
            }
            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(appContext, TimerWidgetProvider::class.java))
            for (id in ids) {
                TimerWidgetProvider.renderTimerWidget(appContext, manager, id, snap.remainingMs, snap.isRunning)
            }
        } catch (_: Throwable) {
        }
    }

    // --- STOPWATCH WIDGET STATE & ACTIONS ---

    fun syncStopwatchFromApp(
        context: Context,
        elapsedMs: Long,
        isRunning: Boolean,
        lapsCount: Int,
        lastLapMs: Long?,
        baseRealtimeOverride: Long? = null
    ) {
        val appContext = context.applicationContext
        val nowRealtime = SystemClock.elapsedRealtime()
        val baseRealtime = if (isRunning) (baseRealtimeOverride ?: (nowRealtime - elapsedMs)) else 0L
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_SW_ELAPSED_MS, elapsedMs)
            .putBoolean(KEY_SW_RUNNING, isRunning)
            .putInt(KEY_SW_LAPS_COUNT, lapsCount)
            .putLong(KEY_SW_LAST_LAP_MS, lastLapMs ?: 0L)
            .putLong(KEY_SW_BASE_REALTIME_MS, baseRealtime)
            .putLong(KEY_SW_LAST_TICK_REALTIME, nowRealtime)
            .apply()
        if (isRunning) {
            AlarmRingingService.ensureLiveTickerService(appContext)
            if (!isAppInForeground) {
                ensureWidgetStopwatchTicker(appContext)
            }
        } else {
            stopwatchTickerJob?.cancel()
            stopwatchTickerJob = null
            AlarmRingingService.stopLiveTickerServiceIfIdle(appContext)
        }
        refreshStopwatchWidgets(appContext)
    }

    fun handleStopwatchAction(context: Context, action: String, pendingResult: BroadcastReceiver.PendingResult? = null) {
        val appContext = context.applicationContext
        val lang = AppLanguageManager.readLanguage(appContext)
        SoundAndHaptics.performMechanicalClick(appContext)

        try {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val snap = readPersistedStopwatchSnapshot(appContext)
            var elapsed = snap.elapsedMs
            var running = snap.isRunning
            var laps = snap.lapsCount
            var lastLap = snap.lastLapMs
            val nowRealtime = SystemClock.elapsedRealtime()

            when (action) {
                StopwatchWidgetProvider.ACTION_SW_TOGGLE -> {
                    running = !running
                    val baseRealtime = if (running) (nowRealtime - elapsed) else 0L
                    prefs.edit()
                        .putBoolean(KEY_SW_RUNNING, running)
                        .putLong(KEY_SW_ELAPSED_MS, elapsed)
                        .putLong(KEY_SW_BASE_REALTIME_MS, baseRealtime)
                        .putLong(KEY_SW_LAST_TICK_REALTIME, nowRealtime)
                        .apply()
                    if (running) {
                        ClockNotificationHelper.showOrUpdateStopwatchNotification(
                            context = appContext,
                            formattedTimeBengali = BengaliUtils.formatStopwatchMain(elapsed, lang),
                            lapsCountBengali = BengaliUtils.formatNumber(laps, lang),
                            isRunning = true
                        )
                        AlarmRingingService.ensureLiveTickerService(appContext)
                        ensureWidgetStopwatchTicker(appContext)
                    } else {
                        stopwatchTickerJob?.cancel()
                        stopwatchTickerJob = null
                        if (elapsed > 0L) {
                            ClockNotificationHelper.showOrUpdateStopwatchNotification(
                                context = appContext,
                                formattedTimeBengali = BengaliUtils.formatStopwatchMain(elapsed, lang),
                                lapsCountBengali = BengaliUtils.formatNumber(laps, lang),
                                isRunning = false
                            )
                        }
                        AlarmRingingService.stopLiveTickerServiceIfIdle(appContext)
                    }
                    refreshStopwatchWidgets(appContext)
                    if (isAppViewModelAttached) {
                        _widgetCommands.tryEmit(WidgetCommandType.STOPWATCH_SYNC_FROM_PREFS)
                    }
                }
                StopwatchWidgetProvider.ACTION_SW_LAP -> {
                    if (elapsed > 0L) {
                        if (isAppViewModelAttached && _widgetCommands.tryEmit(WidgetCommandType.STOPWATCH_LAP)) {
                            return
                        }
                        laps += 1
                        lastLap = elapsed
                        prefs.edit()
                            .putLong(KEY_SW_ELAPSED_MS, elapsed)
                            .putInt(KEY_SW_LAPS_COUNT, laps)
                            .putLong(KEY_SW_LAST_LAP_MS, lastLap)
                            .putLong(KEY_SW_LAST_TICK_REALTIME, nowRealtime)
                            .apply()
                        refreshStopwatchWidgets(appContext)
                    }
                }
                StopwatchWidgetProvider.ACTION_SW_RESET -> {
                    running = false
                    elapsed = 0L
                    laps = 0
                    lastLap = 0L
                    stopwatchTickerJob?.cancel()
                    stopwatchTickerJob = null
                    ClockNotificationHelper.cancelStopwatchNotification(appContext)
                    prefs.edit()
                        .putBoolean(KEY_SW_RUNNING, false)
                        .putLong(KEY_SW_ELAPSED_MS, 0L)
                        .putInt(KEY_SW_LAPS_COUNT, 0)
                        .putLong(KEY_SW_LAST_LAP_MS, 0L)
                        .putLong(KEY_SW_BASE_REALTIME_MS, 0L)
                        .putLong(KEY_SW_LAST_TICK_REALTIME, 0L)
                        .apply()
                    AlarmRingingService.stopLiveTickerServiceIfIdle(appContext, removeNotification = true)
                    refreshStopwatchWidgets(appContext)
                    if (isAppViewModelAttached) {
                        _widgetCommands.tryEmit(WidgetCommandType.STOPWATCH_SYNC_FROM_PREFS)
                    }
                }
            }
        } finally {
            runCatching { pendingResult?.finish() }
        }
    }

    private fun ensureWidgetStopwatchTicker(appContext: Context) {
        if (stopwatchTickerJob?.isActive == true) return
        stopwatchTickerJob = scope.launch {
            val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            while (prefs.getBoolean(KEY_SW_RUNNING, false)) {
                delay(1000L)
                val lang = AppLanguageManager.readLanguage(appContext)
                val snap = readPersistedStopwatchSnapshot(appContext)
                if (!snap.isRunning) break
                prefs.edit()
                    .putLong(KEY_SW_ELAPSED_MS, snap.elapsedMs)
                    .putLong(KEY_SW_LAST_TICK_REALTIME, SystemClock.elapsedRealtime())
                    .apply()
                refreshStopwatchWidgets(appContext)
                if (!isAppInForeground) {
                    ClockNotificationHelper.showOrUpdateStopwatchNotification(
                        context = appContext,
                        formattedTimeBengali = BengaliUtils.formatStopwatchMain(snap.elapsedMs, lang),
                        lapsCountBengali = BengaliUtils.formatNumber(snap.lapsCount, lang),
                        isRunning = true
                    )
                }
            }
        }
    }

    fun refreshStopwatchWidgets(context: Context) {
        try {
            val appContext = context.applicationContext
            val snap = readPersistedStopwatchSnapshot(appContext)
            if (snap.isRunning && !isAppInForeground) {
                ensureWidgetStopwatchTicker(appContext)
            }
            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(appContext, StopwatchWidgetProvider::class.java))
            for (id in ids) {
                StopwatchWidgetProvider.renderStopwatchWidget(
                    appContext,
                    manager,
                    id,
                    snap.elapsedMs,
                    snap.isRunning,
                    snap.lapsCount,
                    snap.lastLapMs
                )
            }
        } catch (_: Throwable) {
        }
    }

    fun requestPinSpecificWidget(context: Context, widgetType: BauhausWidgetType) {
        val lang = AppLanguageManager.readLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val fallbackMsg = if (isEn) {
            "Long-press on your Home Screen and select Widgets to add this widget."
        } else {
            "ফোনের হোম-স্ক্রিনে লং-প্রেস করে Widgets থেকে উইজেটটি স্ক্রিনে বসান"
        }
        try {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val providerClass = when (widgetType) {
                BauhausWidgetType.ALARM -> TimeCraftWidgetProvider::class.java
                BauhausWidgetType.TIMER -> TimerWidgetProvider::class.java
                BauhausWidgetType.STOPWATCH -> StopwatchWidgetProvider::class.java
            }
            val componentName = ComponentName(context, providerClass)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appWidgetManager.isRequestPinAppWidgetSupported) {
                val callbackIntent = Intent(context, MainActivity::class.java)
                val successCallback = PendingIntent.getActivity(
                    context,
                    widgetType.ordinal + 700,
                    callbackIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                appWidgetManager.requestPinAppWidget(componentName, null, successCallback)
                Toast.makeText(
                    context,
                    if (isEn) "Tap 'Add' in the popup to pin widget to Home Screen" else "হোম-স্ক্রিনে উইজেট যুক্ত করার পপ-আপে 'Add' চাপুন",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(context, fallbackMsg, Toast.LENGTH_LONG).show()
            }
        } catch (_: Throwable) {
            Toast.makeText(context, fallbackMsg, Toast.LENGTH_LONG).show()
        }
    }
}

/**
 * WIDGET 1: Interactive Alarm Control Widget (Pure White & Google Blue Material 3)
 */
class TimeCraftWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val alarms = WidgetInteractiveEngine.readCachedAlarmsFromPrefs(context)
        val prefs = context.applicationContext.getSharedPreferences("timecraft_interactive_widgets", Context.MODE_PRIVATE)
        val idx = if (alarms.isEmpty()) 0 else prefs.getInt("selected_alarm_index", 0).coerceIn(0, alarms.lastIndex)
        val currentAlarm = alarms.getOrNull(idx)
        for (id in appWidgetIds) {
            renderAlarmWidget(
                context = context,
                appWidgetManager = appWidgetManager,
                appWidgetId = id,
                alarm = currentAlarm,
                index = idx,
                totalCount = alarms.size
            )
        }
        WidgetInteractiveEngine.refreshAlarmWidgets(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val alarms = WidgetInteractiveEngine.readCachedAlarmsFromPrefs(context)
        val prefs = context.applicationContext.getSharedPreferences("timecraft_interactive_widgets", Context.MODE_PRIVATE)
        val idx = if (alarms.isEmpty()) 0 else prefs.getInt("selected_alarm_index", 0).coerceIn(0, alarms.lastIndex)
        renderAlarmWidget(
            context = context,
            appWidgetManager = appWidgetManager,
            appWidgetId = appWidgetId,
            alarm = alarms.getOrNull(idx),
            index = idx,
            totalCount = alarms.size,
            optionsOverride = newOptions
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action in listOf(ACTION_ALARM_PREV, ACTION_ALARM_NEXT, ACTION_ALARM_TOGGLE)) {
            val pendingResult = runCatching { goAsync() }.getOrNull()
            WidgetInteractiveEngine.handleAlarmAction(context, action, pendingResult)
        }
    }

    companion object {
        val ACTION_ALARM_PREV = "${BuildConfig.APPLICATION_ID}.widget.ACTION_ALARM_PREV"
        val ACTION_ALARM_NEXT = "${BuildConfig.APPLICATION_ID}.widget.ACTION_ALARM_NEXT"
        val ACTION_ALARM_TOGGLE = "${BuildConfig.APPLICATION_ID}.widget.ACTION_ALARM_TOGGLE"

        private fun dpToPx(context: Context, dp: Float): Int {
            return (dp * context.resources.displayMetrics.density + 0.5f).toInt()
        }

        internal fun renderAlarmWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            alarm: AlarmEntity?,
            index: Int,
            totalCount: Int,
            optionsOverride: Bundle? = null
        ) {
            try {
                val opts = optionsOverride ?: runCatching { appWidgetManager.getAppWidgetOptions(appWidgetId) }.getOrNull()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && opts != null) {
                    @Suppress("DEPRECATION")
                    val sizes: ArrayList<SizeF>? = opts.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES)
                    if (!sizes.isNullOrEmpty()) {
                        val viewMap = LinkedHashMap<SizeF, RemoteViews>(sizes.size)
                        for (size in sizes) {
                            viewMap[size] = buildAlarmRemoteViewsForSize(
                                context = context,
                                alarm = alarm,
                                index = index,
                                totalCount = totalCount,
                                widthDp = size.width.toInt(),
                                heightDp = size.height.toInt()
                            )
                        }
                        appWidgetManager.updateAppWidget(appWidgetId, RemoteViews(viewMap))
                        return
                    }
                }
                val isLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                val resolvedW = if (isLandscape) {
                    opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 230) ?: 230
                } else {
                    opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 230) ?: 230
                }
                val resolvedH = if (isLandscape) {
                    opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 120) ?: 120
                } else {
                    opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 120) ?: 120
                }
                val views = buildAlarmRemoteViewsForSize(
                    context = context,
                    alarm = alarm,
                    index = index,
                    totalCount = totalCount,
                    widthDp = resolvedW,
                    heightDp = resolvedH
                )
                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (_: Throwable) {
            }
        }

        private fun buildAlarmRemoteViewsForSize(
            context: Context,
            alarm: AlarmEntity?,
            index: Int,
            totalCount: Int,
            widthDp: Int,
            heightDp: Int
        ): RemoteViews {
            val lang = AppLanguageManager.readLanguage(context)
            val isEn = lang == AppLanguage.ENGLISH
            val views = RemoteViews(context.packageName, R.layout.widget_timecraft)

            // 4 strict height tiers calculated with exact dp budgets so time digits NEVER clip:
            // Tier 1 (< 84dp): 1-row strip (no header, no subtitle, no countdown pill)
            // Tier 2 (84..133dp): Compact 1.5–2 row card (inline 1/3 pill beside time; 1 summary line when >= 102dp)
            // Tier 3 (134..171dp): Medium 2.5 row card (inline 1/3 pill + full label + countdown pill)
            // Tier 4 (>= 172dp): Full card (top Smart Alarm header + counter + large time + label + countdown pill)
            val isStripTier = heightDp < 84
            val isCompactTier = heightDp in 84..133
            val isMediumTier = heightDp in 134..171
            val isFullTier = heightDp >= 172

            val isCompactWidth = widthDp < 190
            val isUltraNarrow = widthDp < 145
            val isLarge = isFullTier && widthDp >= 245
            val useCompactText = widthDp < 235

            // Show full top header ONLY when >= 172dp so hero time card never gets vertically squeezed
            views.setViewVisibility(
                R.id.widget_alarm_header_row,
                if (isFullTier) View.VISIBLE else View.GONE
            )
            views.setViewVisibility(
                R.id.widget_alarm_tag,
                if (isUltraNarrow) View.GONE else View.VISIBLE
            )

            val outerPadH = dpToPx(
                context,
                when {
                    isStripTier || isUltraNarrow -> 6f
                    isCompactTier || isCompactWidth -> 8f
                    isLarge -> 14f
                    else -> 11f
                }
            )
            val outerPadV = dpToPx(
                context,
                when {
                    isStripTier -> 4f
                    isCompactTier -> if (heightDp < 105) 5f else 6f
                    isLarge -> 12f
                    else -> 8f
                }
            )
            views.setViewPadding(R.id.widget_alarm_root, outerPadH, outerPadV, outerPadH, outerPadV)

            val innerPadH = dpToPx(
                context,
                when {
                    isStripTier || isUltraNarrow -> 8f
                    isCompactTier || isCompactWidth -> 10f
                    isLarge -> 16f
                    else -> 12f
                }
            )
            val innerPadV = dpToPx(
                context,
                when {
                    isStripTier -> 2f
                    isCompactTier -> 4f
                    isLarge -> 10f
                    else -> 6f
                }
            )
            views.setViewPadding(R.id.widget_alarm_open_area, innerPadH, innerPadV, innerPadH, innerPadV)

            // Responsive control bar height & nav button widths on Android 12+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val controlsHeightDp = when {
                    isStripTier -> 24f
                    isCompactTier -> if (heightDp < 105) 27f else 30f
                    isMediumTier -> 32f
                    isLarge -> 40f
                    else -> 35f
                }
                val navWidthDp = when {
                    isUltraNarrow -> 28f
                    isCompactWidth -> 34f
                    isLarge -> 54f
                    else -> 40f
                }
                views.setViewLayoutHeight(R.id.widget_alarm_controls_row, controlsHeightDp, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutWidth(R.id.widget_alarm_btn_prev, navWidthDp, TypedValue.COMPLEX_UNIT_DIP)
                views.setViewLayoutWidth(R.id.widget_alarm_btn_next, navWidthDp, TypedValue.COMPLEX_UNIT_DIP)
            }

            // Dynamic typography scaled cleanly for every grid cell size
            val headerSp = if (isCompactWidth) 9.5f else if (isLarge) 12f else 10.5f
            val timeSp = when {
                isUltraNarrow -> if (isStripTier) 16.5f else 18f
                isStripTier -> 17.5f
                isCompactTier -> when {
                    heightDp < 105 -> 20.5f
                    isCompactWidth -> 21f
                    else -> 23f
                }
                isMediumTier -> if (isCompactWidth) 22f else 25f
                isLarge -> 36f
                isCompactWidth -> 24f
                else -> 29f
            }
            val amPmSp = when {
                isUltraNarrow || isStripTier -> 9.5f
                isCompactTier || isCompactWidth -> 11f
                isLarge -> 15.5f
                else -> 12.5f
            }
            val labelSp = if (isCompactTier || isCompactWidth) 10.5f else if (isLarge) 13.5f else 11.5f
            val countdownSp = if (isCompactWidth) 9.5f else if (isLarge) 12.5f else 10.5f
            val toggleSp = if (isStripTier || isCompactTier || isCompactWidth) 10.5f else if (isLarge) 13.5f else 12f

            views.setTextViewTextSize(R.id.widget_alarm_tag, TypedValue.COMPLEX_UNIT_SP, headerSp)
            views.setTextViewTextSize(R.id.widget_alarm_counter, TypedValue.COMPLEX_UNIT_SP, headerSp)
            views.setTextViewTextSize(R.id.widget_alarm_counter_inline, TypedValue.COMPLEX_UNIT_SP, 9.5f)
            views.setTextViewTextSize(R.id.widget_alarm_time, TypedValue.COMPLEX_UNIT_SP, timeSp)
            views.setTextViewTextSize(R.id.widget_alarm_ampm, TypedValue.COMPLEX_UNIT_SP, amPmSp)
            views.setTextViewTextSize(R.id.widget_alarm_label_inline, TypedValue.COMPLEX_UNIT_SP, labelSp)
            views.setTextViewTextSize(R.id.widget_alarm_label, TypedValue.COMPLEX_UNIT_SP, labelSp)
            views.setTextViewTextSize(R.id.widget_alarm_countdown, TypedValue.COMPLEX_UNIT_SP, countdownSp)
            views.setTextViewTextSize(R.id.widget_alarm_btn_toggle, TypedValue.COMPLEX_UNIT_SP, toggleSp)

            views.setTextViewText(
                R.id.widget_alarm_tag,
                if (isEn) {
                    if (widthDp < 230) "⏰ Alarm" else "⏰ Smart Alarm"
                } else {
                    if (widthDp < 230) "⏰ অ্যালার্ম" else "⏰ স্মার্ট অ্যালার্ম"
                }
            )

            // Element visibility inside the hero card per height tier
            val showInlineLabelInStrip = isStripTier && widthDp >= 185
            val showInlineCounter = !isFullTier && !showInlineLabelInStrip && widthDp >= 130
            val showDedicatedLabelLine = (isCompactTier && heightDp >= 102) || isMediumTier || isFullTier
            val showCountdownRow = isMediumTier || isFullTier

            views.setViewVisibility(R.id.widget_alarm_label_inline, if (showInlineLabelInStrip) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_alarm_inline_spacer, if (showInlineCounter) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_alarm_counter_inline, if (showInlineCounter) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_alarm_label, if (showDedicatedLabelLine) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_alarm_countdown_row, if (showCountdownRow) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_alarm_chronometer, View.GONE)

            if (alarm != null) {
                val (timeStr, amPm) = BengaliUtils.formatAlarmTime12Hr(alarm.hour24, alarm.minute, lang)
                val daysText = BengaliUtils.formatDaysSummary(alarm.getDaysSet(), lang)
                val localizedLabel = BengaliUtils.localizeAlarmLabel(alarm.label, lang)
                val counterShort = "${BengaliUtils.formatNumber(index + 1, lang)}/${BengaliUtils.formatNumber(totalCount, lang)}"

                views.setTextViewText(
                    R.id.widget_alarm_counter,
                    if (widthDp < 205) counterShort else if (isEn) "Alarm $counterShort" else "অ্যালার্ম $counterShort"
                )
                views.setTextViewText(R.id.widget_alarm_counter_inline, counterShort)
                views.setTextViewText(R.id.widget_alarm_time, timeStr)
                views.setTextViewText(R.id.widget_alarm_ampm, amPm)

                val remMs = if (alarm.isEnabled) {
                    BengaliUtils.computeAlarmRemainingMillis(
                        hour24 = alarm.hour24,
                        minute = alarm.minute,
                        daysSet = alarm.getDaysSet(),
                        nowMillis = System.currentTimeMillis()
                    )
                } else 0L
                val exactSecMs = (remMs / 1000L).coerceAtLeast(0L) * 1000L
                val compactCountdown = if (alarm.isEnabled) {
                    BengaliUtils.formatAlarmLiveCountdown(exactSecMs, compact = true, lang = lang)
                } else {
                    if (isEn) "Off" else "বন্ধ"
                }

                val fullLabelText = when {
                    isCompactTier -> {
                        if (widthDp >= 180) "$localizedLabel • $compactCountdown" else localizedLabel
                    }
                    isCompactWidth -> localizedLabel
                    else -> "$localizedLabel • $daysText"
                }
                views.setTextViewText(R.id.widget_alarm_label, fullLabelText)
                views.setTextViewText(R.id.widget_alarm_label_inline, localizedLabel)

                if (alarm.isEnabled) {
                    views.setTextViewText(
                        R.id.widget_alarm_countdown,
                        "⏳ ${BengaliUtils.formatAlarmLiveCountdown(exactSecMs, compact = useCompactText, lang = lang)}"
                    )
                    views.setTextColor(R.id.widget_alarm_countdown, 0xFF041E49.toInt())
                    runCatching {
                        views.setInt(
                            R.id.widget_alarm_countdown_row,
                            "setBackgroundResource",
                            R.drawable.widget_button_khaki
                        )
                    }
                } else {
                    views.setTextViewText(
                        R.id.widget_alarm_countdown,
                        if (isEn) {
                            if (useCompactText) "Alarm is off" else "Alarm is off • Tap below to enable"
                        } else {
                            if (useCompactText) "অ্যালার্মটি বন্ধ আছে" else "অ্যালার্মটি বন্ধ আছে • চালু করতে ট্যাপ করুন"
                        }
                    )
                    views.setTextColor(R.id.widget_alarm_countdown, 0xFF444746.toInt())
                    runCatching {
                        views.setInt(
                            R.id.widget_alarm_countdown_row,
                            "setBackgroundResource",
                            R.drawable.widget_button_orange
                        )
                    }
                }

                views.setTextViewText(
                    R.id.widget_alarm_btn_toggle,
                    if (alarm.isEnabled) {
                        when {
                            isCompactWidth -> if (isEn) "On ✓" else "চালু ✓"
                            else -> if (isEn) "✓ Active" else "✓ চালু আছে"
                        }
                    } else {
                        when {
                            isCompactWidth -> if (isEn) "Off" else "বন্ধ"
                            else -> if (isEn) "Off" else "বন্ধ আছে"
                        }
                    }
                )
                runCatching {
                    views.setInt(
                        R.id.widget_alarm_btn_toggle,
                        "setBackgroundResource",
                        if (alarm.isEnabled) R.drawable.widget_button_teal else R.drawable.widget_button_orange
                    )
                }
                views.setTextColor(
                    R.id.widget_alarm_btn_toggle,
                    if (alarm.isEnabled) 0xFFFFFFFF.toInt() else 0xFF1F1F1F.toInt()
                )
            } else {
                val zeroCounter = "${BengaliUtils.formatNumber(0, lang)}/${BengaliUtils.formatNumber(0, lang)}"
                views.setTextViewText(R.id.widget_alarm_counter, zeroCounter)
                views.setTextViewText(R.id.widget_alarm_counter_inline, zeroCounter)
                val (defTime, defAmPm) = BengaliUtils.formatAlarmTime12Hr(6, 30, lang)
                views.setTextViewText(R.id.widget_alarm_time, defTime)
                views.setTextViewText(R.id.widget_alarm_ampm, defAmPm)
                views.setTextViewText(
                    R.id.widget_alarm_label,
                    if (isEn) "No alarms set" else "কোনো অ্যালার্ম নেই"
                )
                views.setTextViewText(
                    R.id.widget_alarm_label_inline,
                    if (isEn) "No alarms" else "অ্যালার্ম নেই"
                )
                views.setTextViewText(
                    R.id.widget_alarm_countdown,
                    if (isEn) "Tap to add a new alarm" else "নতুন অ্যালার্ম যোগ করতে ট্যাপ করুন"
                )
                views.setTextViewText(
                    R.id.widget_alarm_btn_toggle,
                    if (isEn) "Open App" else "অ্যাপ খুলুন"
                )
            }

            views.setOnClickPendingIntent(
                R.id.widget_alarm_btn_prev,
                buildBroadcastPendingIntent(context, TimeCraftWidgetProvider::class.java, ACTION_ALARM_PREV, 801)
            )
            views.setOnClickPendingIntent(
                R.id.widget_alarm_btn_toggle,
                buildBroadcastPendingIntent(context, TimeCraftWidgetProvider::class.java, ACTION_ALARM_TOGGLE, 802)
            )
            views.setOnClickPendingIntent(
                R.id.widget_alarm_btn_next,
                buildBroadcastPendingIntent(context, TimeCraftWidgetProvider::class.java, ACTION_ALARM_NEXT, 803)
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("EXTRA_OPEN_TAB", "ALARM")
            }
            views.setOnClickPendingIntent(
                R.id.widget_alarm_open_area,
                PendingIntent.getActivity(
                    context,
                    804,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            return views
        }
    }
}

/**
 * WIDGET 2: Interactive Live Focus Timer Widget (Pure White & Google Blue Material 3)
 */
class TimerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetInteractiveEngine.refreshTimerWidgets(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        WidgetInteractiveEngine.refreshTimerWidgets(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action in listOf(
                ACTION_TIMER_PLUS_1,
                ACTION_TIMER_PLUS_5,
                ACTION_TIMER_TOGGLE,
                ACTION_TIMER_RESET
            )
        ) {
            val pendingResult = runCatching { goAsync() }.getOrNull()
            WidgetInteractiveEngine.handleTimerAction(context, action, pendingResult)
        }
    }

    companion object {
        val ACTION_TIMER_PLUS_1 = "${BuildConfig.APPLICATION_ID}.widget.ACTION_TIMER_PLUS_1"
        val ACTION_TIMER_PLUS_5 = "${BuildConfig.APPLICATION_ID}.widget.ACTION_TIMER_PLUS_5"
        val ACTION_TIMER_TOGGLE = "${BuildConfig.APPLICATION_ID}.widget.ACTION_TIMER_TOGGLE"
        val ACTION_TIMER_RESET = "${BuildConfig.APPLICATION_ID}.widget.ACTION_TIMER_RESET"

        internal fun renderTimerWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            remainingMs: Long,
            isRunning: Boolean
        ) {
            try {
                val lang = AppLanguageManager.readLanguage(context)
                val isEn = lang == AppLanguage.ENGLISH
                val views = RemoteViews(context.packageName, R.layout.widget_timer_bauhaus)
                val opts = runCatching { appWidgetManager.getAppWidgetOptions(appWidgetId) }.getOrNull()
                val minW = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 220) ?: 220
                val minH = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 115) ?: 115
                val isCompact = minH < 120 || minW < 200
                val isLarge = minH >= 155 && minW >= 250

                views.setViewVisibility(R.id.widget_timer_header_row, if (minH < 92) View.GONE else View.VISIBLE)
                views.setTextViewTextSize(
                    R.id.widget_timer_digits,
                    TypedValue.COMPLEX_UNIT_SP,
                    if (isCompact) 21f else if (isLarge) 31f else 26f
                )

                views.setTextViewText(
                    R.id.widget_timer_tag,
                    if (isEn) "⏳ Focus Timer" else "⏳ ফোকাস টাইমার"
                )
                val formatted = BengaliUtils.formatCountdownHMS(remainingMs, lang)
                views.setTextViewText(R.id.widget_timer_digits, formatted)
                views.setTextViewText(
                    R.id.widget_timer_status,
                    when {
                        isRunning -> if (isEn) "Running ●" else "চলমান ●"
                        remainingMs > 0L -> if (isEn) "Paused" else "বিরতি"
                        else -> if (isEn) "Ready" else "প্রস্তুত"
                    }
                )
                views.setTextColor(
                    R.id.widget_timer_status,
                    if (isRunning) 0xFF0B57D0.toInt() else 0xFF444746.toInt()
                )
                views.setTextViewText(
                    R.id.widget_timer_btn_plus1,
                    if (isEn) "+1m" else "+১ মিঃ"
                )
                views.setTextViewText(
                    R.id.widget_timer_btn_plus5,
                    if (isEn) "+5m" else "+৫ মিঃ"
                )
                views.setTextViewText(
                    R.id.widget_timer_btn_toggle,
                    if (isRunning) {
                        if (isEn) "❚❚ Pause" else "❚❚ বিরতি"
                    } else {
                        if (isEn) "▶ Start" else "▶ শুরু"
                    }
                )
                views.setTextViewText(
                    R.id.widget_timer_btn_reset,
                    if (isEn) "Reset" else "রিসেট"
                )

                views.setOnClickPendingIntent(
                    R.id.widget_timer_btn_plus1,
                    buildBroadcastPendingIntent(context, TimerWidgetProvider::class.java, ACTION_TIMER_PLUS_1, 811)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_timer_btn_plus5,
                    buildBroadcastPendingIntent(context, TimerWidgetProvider::class.java, ACTION_TIMER_PLUS_5, 812)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_timer_btn_toggle,
                    buildBroadcastPendingIntent(context, TimerWidgetProvider::class.java, ACTION_TIMER_TOGGLE, 813)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_timer_btn_reset,
                    buildBroadcastPendingIntent(context, TimerWidgetProvider::class.java, ACTION_TIMER_RESET, 814)
                )

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("EXTRA_OPEN_TAB", "TIMER")
                }
                val openPending = PendingIntent.getActivity(
                    context,
                    815,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_timer_digits, openPending)
                views.setOnClickPendingIntent(R.id.widget_timer_header_row, openPending)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (_: Throwable) {
            }
        }
    }
}

/**
 * WIDGET 3: Interactive Live Stopwatch Widget (Pure White & Google Blue Material 3)
 */
class StopwatchWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetInteractiveEngine.refreshStopwatchWidgets(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        WidgetInteractiveEngine.refreshStopwatchWidgets(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action in listOf(ACTION_SW_TOGGLE, ACTION_SW_LAP, ACTION_SW_RESET)) {
            val pendingResult = runCatching { goAsync() }.getOrNull()
            WidgetInteractiveEngine.handleStopwatchAction(context, action, pendingResult)
        }
    }

    companion object {
        val ACTION_SW_TOGGLE = "${BuildConfig.APPLICATION_ID}.widget.ACTION_SW_TOGGLE"
        val ACTION_SW_LAP = "${BuildConfig.APPLICATION_ID}.widget.ACTION_SW_LAP"
        val ACTION_SW_RESET = "${BuildConfig.APPLICATION_ID}.widget.ACTION_SW_RESET"

        internal fun renderStopwatchWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            elapsedMs: Long,
            isRunning: Boolean,
            lapsCount: Int,
            lastLapMs: Long
        ) {
            try {
                val lang = AppLanguageManager.readLanguage(context)
                val isEn = lang == AppLanguage.ENGLISH
                val views = RemoteViews(context.packageName, R.layout.widget_stopwatch_bauhaus)
                val opts = runCatching { appWidgetManager.getAppWidgetOptions(appWidgetId) }.getOrNull()
                val minW = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 220) ?: 220
                val minH = opts?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 115) ?: 115
                val isCompact = minH < 120 || minW < 200
                val isLarge = minH >= 155 && minW >= 250

                views.setViewVisibility(R.id.widget_sw_header_row, if (minH < 92) View.GONE else View.VISIBLE)
                views.setTextViewTextSize(
                    R.id.widget_sw_digits,
                    TypedValue.COMPLEX_UNIT_SP,
                    if (isCompact) 22f else if (isLarge) 32f else 27f
                )

                views.setTextViewText(
                    R.id.widget_sw_tag,
                    if (isEn) "⏱ Stopwatch" else "⏱ স্টপওয়াচ"
                )
                val formattedMain = BengaliUtils.formatStopwatchMain(elapsedMs, lang)
                views.setTextViewText(R.id.widget_sw_digits, formattedMain)

                val lapInfo = if (lapsCount > 0) {
                    val countStr = BengaliUtils.formatNumber(lapsCount, lang)
                    val lapTimeStr = BengaliUtils.formatStopwatchMain(lastLapMs, lang)
                    if (isEn) "Lap #$countStr • $lapTimeStr" else "ল্যাপ #$countStr • $lapTimeStr"
                } else {
                    if (isRunning) {
                        if (isEn) "Running ●" else "গণনা চলছে ●"
                    } else {
                        if (isEn) "Laps: 0" else "মোট ল্যাপ: ০"
                    }
                }
                views.setTextViewText(R.id.widget_sw_lap_info, lapInfo)
                views.setTextColor(
                    R.id.widget_sw_lap_info,
                    if (isRunning) 0xFF0B57D0.toInt() else 0xFF444746.toInt()
                )
                views.setTextViewText(
                    R.id.widget_sw_btn_toggle,
                    if (isRunning) {
                        if (isEn) "❚❚ Pause" else "❚❚ থামুন"
                    } else {
                        if (isEn) "▶ Start" else "▶ শুরু"
                    }
                )
                views.setTextViewText(
                    R.id.widget_sw_btn_lap,
                    if (isEn) "⚑ Lap" else "⚑ ল্যাপ"
                )
                views.setTextViewText(
                    R.id.widget_sw_btn_reset,
                    if (isEn) "↺ Reset" else "↺ রিসেট"
                )

                views.setOnClickPendingIntent(
                    R.id.widget_sw_btn_toggle,
                    buildBroadcastPendingIntent(context, StopwatchWidgetProvider::class.java, ACTION_SW_TOGGLE, 821)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_sw_btn_lap,
                    buildBroadcastPendingIntent(context, StopwatchWidgetProvider::class.java, ACTION_SW_LAP, 822)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_sw_btn_reset,
                    buildBroadcastPendingIntent(context, StopwatchWidgetProvider::class.java, ACTION_SW_RESET, 823)
                )

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("EXTRA_OPEN_TAB", "STOPWATCH")
                }
                val openPending = PendingIntent.getActivity(
                    context,
                    824,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_sw_digits, openPending)
                views.setOnClickPendingIntent(R.id.widget_sw_header_row, openPending)
                views.setOnClickPendingIntent(R.id.widget_stopwatch_root, openPending)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (_: Throwable) {
            }
        }
    }
}

private fun <T : AppWidgetProvider> buildBroadcastPendingIntent(
    context: Context,
    providerClass: Class<T>,
    action: String,
    requestCode: Int
): PendingIntent {
    val intent = Intent(context, providerClass).apply {
        this.action = action
    }
    return PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
