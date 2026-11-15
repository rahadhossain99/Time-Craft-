package com.example.util

import android.content.Context
import android.database.Cursor
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.media.SoundPool
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.OpenableColumns
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import org.json.JSONArray
import org.json.JSONObject

data class DefaultAlarmSoundOption(
    val id: String,
    val numberBengali: String,
    val titleBengali: String,
    val subtitleBengali: String,
    val categoryBadgeBengali: String,
    val accentColorHex: Long,
    val melodyNotes: List<Pair<Double, Int>>, // Pair(frequencyHz, durationMs); 0.0 Hz = musical rest
    val decayFactor: Double = 2.2
)

data class UploadedCustomSound(
    val id: String,
    val displayName: String,
    val filePath: String
)

object SoundAndHaptics {

    private const val PREFS_NAME = "timecraft_audio_prefs"
    private const val KEY_CLICK_SOUND_ENABLED = "button_click_sound_enabled"
    private const val KEY_CLOCK_TICK_SOUND_ENABLED = "clock_tick_sound_enabled_v1"
    private const val KEY_TIMER_SOUND_ID = "timer_completion_sound_id_v1"
    private const val KEY_TIMER_SOUND_DURATION_SEC = "timer_completion_sound_duration_sec_v1"
    private const val KEY_UPLOADED_SOUNDS_JSON = "uploaded_custom_sounds_v1"
    private const val WAV_CACHE_DIR_NAME = "synth_alarm_wavs_v13"
    const val TIMER_SOUND_SYSTEM_DEFAULT = "SYSTEM_NOTIFICATION"
    const val DEFAULT_TIMER_SOUND_DURATION_SEC = 3
    const val MAX_TIMER_SOUND_DURATION_SEC = 60
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var timerDurationStopRunnable: Runnable? = null

    @Volatile
    private var lastVibratorContext: Context? = null

    /**
     * 10 Numbered, Curated, Musically Distinct & Sweet Alarm/Timer Sounds
     * Clean single-headline titles and ultra-pleasant acoustic synthesis.
     */
    val defaultSoundOptions = listOf(
        // ১. প্রভাতী ঘণ্টা
        DefaultAlarmSoundOption(
            id = "DEFAULT_BELL",
            numberBengali = "১",
            titleBengali = "১. প্রভাতী ঘণ্টা",
            subtitleBengali = "১. প্রভাতী ঘণ্টা",
            categoryBadgeBengali = "ডিফল্ট",
            accentColorHex = 0xFF1A73E8L,
            melodyNotes = listOf(
                523.25 to 240, 659.25 to 240, 783.99 to 240, 1046.50 to 440,
                0.0 to 90,
                783.99 to 220, 1046.50 to 220, 1318.51 to 320, 1046.50 to 480
            ),
            decayFactor = 1.9
        ),
        // ২. নোকিয়া ক্লাসিক টিউন
        DefaultAlarmSoundOption(
            id = "NOKIA_GRAN_VALS",
            numberBengali = "২",
            titleBengali = "২. নোকিয়া ক্লাসিক টিউন",
            subtitleBengali = "২. নোকিয়া ক্লাসিক টিউন",
            categoryBadgeBengali = "জনপ্রিয়",
            accentColorHex = 0xFF0B57D0L,
            melodyNotes = listOf(
                1318.51 to 145, 1174.66 to 145, 739.99 to 290, 830.61 to 310,
                1108.73 to 145, 987.77 to 145, 587.33 to 290, 659.25 to 310,
                987.77 to 145, 880.00 to 145, 554.37 to 290, 659.25 to 290,
                880.00 to 560, 0.0 to 160
            ),
            decayFactor = 2.15
        ),
        // ৩. বিপ, বিপ, বিপ (Classic Digital Clock Bip-Bip-Bip Alert)
        DefaultAlarmSoundOption(
            id = "IPHONE_MARIMBA_POP",
            numberBengali = "৩",
            titleBengali = "৩. বিপ, বিপ, বিপ",
            subtitleBengali = "৩. বিপ, বিপ, বিপ",
            categoryBadgeBengali = "অ্যালার্ট",
            accentColorHex = 0xFF1A73E8L,
            melodyNotes = listOf(
                1760.0 to 105, 0.0 to 80,
                1760.0 to 105, 0.0 to 80,
                1760.0 to 125, 0.0 to 340,
                1760.0 to 105, 0.0 to 80,
                1760.0 to 105, 0.0 to 80,
                1760.0 to 125, 0.0 to 340
            ),
            decayFactor = 0.6
        ),
        // ৪. মর্নিং ফ্লাওয়ার
        DefaultAlarmSoundOption(
            id = "SAMSUNG_MORNING_FLOWER",
            numberBengali = "৪",
            titleBengali = "৪. মর্নিং ফ্লাওয়ার",
            subtitleBengali = "৪. মর্নিং ফ্লাওয়ার",
            categoryBadgeBengali = "স্নিগ্ধ",
            accentColorHex = 0xFF188038L,
            melodyNotes = listOf(
                783.99 to 210, 987.77 to 210, 1174.66 to 210, 1567.98 to 360,
                1479.98 to 190, 1174.66 to 190, 987.77 to 340, 0.0 to 90,
                659.25 to 210, 783.99 to 210, 1046.50 to 240, 987.77 to 220,
                783.99 to 460, 0.0 to 130
            ),
            decayFactor = 1.75
        ),
        // ৫. ক্রিস্টাল হার্প (NEW Sweet Angelic Crystal Harp Serenade)
        DefaultAlarmSoundOption(
            id = "FAJR_SERENE_DAWN",
            numberBengali = "৫",
            titleBengali = "৫. ক্রিস্টাল হার্প",
            subtitleBengali = "৫. ক্রিস্টাল হার্প",
            categoryBadgeBengali = "মিষ্টি",
            accentColorHex = 0xFF0D652DL,
            melodyNotes = listOf(
                698.46 to 180, 880.00 to 180, 1046.50 to 180, 1174.66 to 240,
                1396.91 to 340, 0.0 to 70,
                1174.66 to 180, 1046.50 to 180, 880.00 to 200, 1046.50 to 460,
                0.0 to 130
            ),
            decayFactor = 1.85
        ),
        // ৬. সুমধুর কালিম্বা (NEW Sweet Kalimba Lullaby Tune)
        DefaultAlarmSoundOption(
            id = "MORNING_FLUTE",
            numberBengali = "৬",
            titleBengali = "৬. সুমধুর কালিম্বা",
            subtitleBengali = "৬. সুমধুর কালিম্বা",
            categoryBadgeBengali = "মিষ্টি",
            accentColorHex = 0xFF188038L,
            melodyNotes = listOf(
                659.25 to 165, 783.99 to 165, 1046.50 to 240, 987.77 to 180,
                880.00 to 210, 783.99 to 210, 0.0 to 65,
                659.25 to 175, 783.99 to 175, 1174.66 to 240, 1046.50 to 460,
                0.0 to 120
            ),
            decayFactor = 2.25
        ),
        // ৭. রোমান্টিক পিয়ানো
        DefaultAlarmSoundOption(
            id = "COSMIC_ARPEGGIO",
            numberBengali = "৭",
            titleBengali = "৭. রোমান্টিক পিয়ানো",
            subtitleBengali = "৭. রোমান্টিক পিয়ানো",
            categoryBadgeBengali = "পিয়ানো",
            accentColorHex = 0xFF1A73E8L,
            melodyNotes = listOf(
                659.25 to 160, 622.25 to 160, 659.25 to 160, 622.25 to 160,
                659.25 to 160, 493.88 to 160, 587.33 to 160, 523.25 to 160,
                440.00 to 390, 0.0 to 75,
                220.00 to 145, 329.63 to 145, 440.00 to 165, 493.88 to 390
            ),
            decayFactor = 1.95
        ),
        // ৮. স্বপ্নীল সেলেস্টা বেল (NEW Dreamy Celesta & Bell Lullaby)
        DefaultAlarmSoundOption(
            id = "DIGITAL_CHRONO",
            numberBengali = "৮",
            titleBengali = "৮. স্বপ্নীল সেলেস্টা বেল",
            subtitleBengali = "৮. স্বপ্নীল সেলেস্টা বেল",
            categoryBadgeBengali = "মিষ্টি",
            accentColorHex = 0xFF188038L,
            melodyNotes = listOf(
                783.99 to 170, 987.77 to 170, 1174.66 to 170, 1479.98 to 290,
                1318.51 to 190, 1174.66 to 190, 987.77 to 220, 0.0 to 70,
                880.00 to 180, 987.77 to 180, 1174.66 to 450, 0.0 to 130
            ),
            decayFactor = 1.8
        ),
        // ৯. গোল্ডেন মিউজিক বক্স
        DefaultAlarmSoundOption(
            id = "STUDIO_ALERT",
            numberBengali = "৯",
            titleBengali = "৯. গোল্ডেন মিউজিক বক্স",
            subtitleBengali = "৯. গোল্ডেন মিউজিক বক্স",
            categoryBadgeBengali = "মেলোডি",
            accentColorHex = 0xFF0B57D0L,
            melodyNotes = listOf(
                1046.50 to 230, 1046.50 to 230, 1318.51 to 370,
                1046.50 to 230, 1046.50 to 230, 1318.51 to 370,
                1046.50 to 195, 1318.51 to 195, 1567.98 to 260, 1396.91 to 235,
                1318.51 to 235, 1174.66 to 450
            ),
            decayFactor = 2.4
        ),
        // ১০. স্নিগ্ধ সান্তুর সুর (NEW Sweet Acoustic Santoor & Soft Piano Breeze)
        DefaultAlarmSoundOption(
            id = "TEMPLE_CHIME",
            numberBengali = "১০",
            titleBengali = "১০. স্নিগ্ধ সান্তুর সুর",
            subtitleBengali = "১০. স্নিগ্ধ সান্তুর সুর",
            categoryBadgeBengali = "মিষ্টি",
            accentColorHex = 0xFF041E49L,
            melodyNotes = listOf(
                587.33 to 175, 739.99 to 175, 880.00 to 175, 1174.66 to 280,
                1108.73 to 185, 987.77 to 185, 880.00 to 240, 0.0 to 70,
                739.99 to 180, 880.00 to 180, 1174.66 to 460, 0.0 to 130
            ),
            decayFactor = 1.95
        )
    )

    @Volatile
    private var activeMediaPlayer: MediaPlayer? = null

    @Volatile
    private var activeRingtone: android.media.Ringtone? = null

    @Volatile
    private var activeAudioTrack: AudioTrack? = null

    @Volatile
    private var isLoopingAudioTrack: Boolean = false

    @Volatile
    private var isAlarmCurrentlyRinging: Boolean = false

    @Volatile
    private var currentPlaybackSessionId: Long = 0L

    @Volatile
    private var clickSoundPool: SoundPool? = null

    @Volatile
    private var clickSoundId: Int = 0

    @Volatile
    private var clickSoundLoaded: Boolean = false

    @Volatile
    private var cachedClickPcmBytes: ByteArray? = null

    @Volatile
    private var tickSoundPool: SoundPool? = null

    @Volatile
    private var clockTickSoundId: Int = 0

    @Volatile
    private var clockTickLoaded: Boolean = false

    @Volatile
    private var clockTockSoundId: Int = 0

    @Volatile
    private var clockTockLoaded: Boolean = false

    @Volatile
    private var cachedClockTickPcmBytes: ByteArray? = null

    @Volatile
    private var cachedClockTockPcmBytes: ByteArray? = null

    fun isAlarmRingingActive(): Boolean = isAlarmCurrentlyRinging

    fun isAnyForegroundSoundPlaying(): Boolean {
        if (isAlarmCurrentlyRinging || activeAudioTrack != null) return true
        val mpPlaying = runCatching { activeMediaPlayer?.isPlaying == true }.getOrDefault(false)
        if (mpPlaying) return true
        val rtPlaying = runCatching { activeRingtone?.isPlaying == true }.getOrDefault(false)
        return rtPlaying
    }

    /**
     * Button Click Sound is ON by default
     */
    fun isButtonClickSoundEnabled(context: Context): Boolean {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.getBoolean(KEY_CLICK_SOUND_ENABLED, true)
        } catch (_: Throwable) {
            true
        }
    }

    fun setButtonClickSoundEnabled(context: Context, enabled: Boolean) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_CLICK_SOUND_ENABLED, enabled).apply()
        } catch (_: Throwable) {
        }
    }

    /**
     * Analog Clock Tick-Tick Sound is ON by default and can be toggled from Settings.
     */
    fun isClockTickSoundEnabled(context: Context): Boolean {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.getBoolean(KEY_CLOCK_TICK_SOUND_ENABLED, true)
        } catch (_: Throwable) {
            true
        }
    }

    fun setClockTickSoundEnabled(context: Context, enabled: Boolean) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_CLOCK_TICK_SOUND_ENABLED, enabled).apply()
        } catch (_: Throwable) {
        }
    }

    fun getTimerSoundPreference(context: Context): String {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getString(KEY_TIMER_SOUND_ID, TIMER_SOUND_SYSTEM_DEFAULT)
            if (saved == TIMER_SOUND_SYSTEM_DEFAULT || defaultSoundOptions.any { it.id == saved }) {
                saved ?: TIMER_SOUND_SYSTEM_DEFAULT
            } else {
                TIMER_SOUND_SYSTEM_DEFAULT
            }
        } catch (_: Throwable) {
            TIMER_SOUND_SYSTEM_DEFAULT
        }
    }

    fun setTimerSoundPreference(context: Context, soundId: String) {
        try {
            val validId = if (soundId == TIMER_SOUND_SYSTEM_DEFAULT || defaultSoundOptions.any { it.id == soundId }) {
                soundId
            } else {
                TIMER_SOUND_SYSTEM_DEFAULT
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TIMER_SOUND_ID, validId)
                .apply()
        } catch (_: Throwable) {
        }
    }

    fun getTimerSoundDurationSeconds(context: Context): Int {
        return try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.getInt(KEY_TIMER_SOUND_DURATION_SEC, DEFAULT_TIMER_SOUND_DURATION_SEC)
                .coerceIn(1, MAX_TIMER_SOUND_DURATION_SEC)
        } catch (_: Throwable) {
            DEFAULT_TIMER_SOUND_DURATION_SEC
        }
    }

    fun setTimerSoundDurationSeconds(context: Context, seconds: Int) {
        try {
            val clamped = seconds.coerceIn(1, MAX_TIMER_SOUND_DURATION_SEC)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_TIMER_SOUND_DURATION_SEC, clamped)
                .apply()
        } catch (_: Throwable) {
        }
    }

    fun getTimerSoundDisplayName(soundId: String, lang: AppLanguage = AppLanguage.BENGALI): String {
        if (soundId == TIMER_SOUND_SYSTEM_DEFAULT) {
            return if (lang == AppLanguage.ENGLISH) {
                "Default notification sound"
            } else {
                "ডিফল্ট নোটিফিকেশন সাউন্ড"
            }
        }
        val opt = defaultSoundOptions.firstOrNull { it.id == soundId }
            ?: return getTimerSoundDisplayName(TIMER_SOUND_SYSTEM_DEFAULT, lang)
        return getLocalizedTitle(opt, lang)
    }

    fun getLocalizedTitle(option: DefaultAlarmSoundOption, lang: AppLanguage): String {
        if (lang == AppLanguage.BENGALI) return option.titleBengali
        return when (option.id) {
            "DEFAULT_BELL" -> "1. Morning Bell"
            "NOKIA_GRAN_VALS" -> "2. Nokia Classic Tune"
            "IPHONE_MARIMBA_POP" -> "3. Bip, Bip, Bip"
            "SAMSUNG_MORNING_FLOWER" -> "4. Morning Flower"
            "FAJR_SERENE_DAWN" -> "5. Crystal Harp"
            "MORNING_FLUTE" -> "6. Sweet Kalimba"
            "COSMIC_ARPEGGIO" -> "7. Romantic Piano"
            "DIGITAL_CHRONO" -> "8. Dreamy Celesta Bell"
            "STUDIO_ALERT" -> "9. Golden Music Box"
            "TEMPLE_CHIME" -> "10. Sweet Santoor Melody"
            else -> option.titleBengali
        }
    }

    fun getLocalizedSubtitle(option: DefaultAlarmSoundOption, lang: AppLanguage): String {
        return getLocalizedTitle(option, lang)
    }

    fun getLocalizedBadge(option: DefaultAlarmSoundOption, lang: AppLanguage): String {
        if (lang == AppLanguage.BENGALI) return option.categoryBadgeBengali
        return "Tone"
    }

    /**
     * Clean display name for sounds:
     * Never exposes ugly raw audio/notification filenames (like AUD-2026-WA001.mp3)!
     */
    fun getSoundDisplayName(
        soundType: String,
        customSoundName: String,
        lang: AppLanguage = AppLanguage.BENGALI
    ): String {
        if (soundType == "CUSTOM") {
            return if (lang == AppLanguage.ENGLISH) "Custom Audio" else "পছন্দের কাস্টম সাউন্ড"
        }
        val opt = defaultSoundOptions.firstOrNull { it.id == soundType } ?: defaultSoundOptions.first()
        return getLocalizedTitle(opt, lang)
    }

    /**
     * Returns all user-uploaded custom sounds persisted on the device.
     */
    fun getUploadedCustomSounds(
        context: Context,
        currentCustomUri: String = "",
        currentCustomName: String = ""
    ): List<UploadedCustomSound> {
        val list = mutableListOf<UploadedCustomSound>()
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val rawJson = prefs.getString(KEY_UPLOADED_SOUNDS_JSON, "[]") ?: "[]"
            val arr = JSONArray(rawJson)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val name = obj.optString("displayName")
                val path = obj.optString("filePath")
                if (path.isNotBlank() && name.isNotBlank()) {
                    list.add(UploadedCustomSound(id = id.ifBlank { path }, displayName = name, filePath = path))
                }
            }
        } catch (_: Throwable) {
        }

        if (currentCustomUri.isNotBlank() && list.none { it.filePath == currentCustomUri }) {
            val item = UploadedCustomSound(
                id = currentCustomUri,
                displayName = currentCustomName.ifBlank { "কাস্টম সাউন্ড" },
                filePath = currentCustomUri
            )
            list.add(0, item)
            saveUploadedCustomSoundsList(context, list)
        }
        return list
    }

    private fun saveUploadedCustomSoundsList(context: Context, list: List<UploadedCustomSound>) {
        try {
            val arr = JSONArray()
            for (item in list) {
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("displayName", item.displayName)
                    put("filePath", item.filePath)
                }
                arr.put(obj)
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_UPLOADED_SOUNDS_JSON, arr.toString())
                .apply()
        } catch (_: Throwable) {
        }
    }

    fun deleteUploadedCustomSound(context: Context, filePathOrId: String): List<UploadedCustomSound> {
        stopAllPlayback(forceStopAlarm = false)
        val current = getUploadedCustomSounds(context).toMutableList()
        val removed = current.filter { it.id == filePathOrId || it.filePath == filePathOrId }
        current.removeAll { it.id == filePathOrId || it.filePath == filePathOrId }
        saveUploadedCustomSoundsList(context, current)

        for (item in removed) {
            try {
                val f = File(item.filePath)
                if (f.exists() && f.absolutePath.contains("custom_sounds")) {
                    f.delete()
                }
            } catch (_: Throwable) {
            }
        }
        return current
    }

    fun importCustomAudioFromUri(context: Context, uri: Uri): Pair<String, String>? {
        return try {
            val contentResolver = context.contentResolver
            var rawName = "custom_audio.mp3"
            val cursor: Cursor? = contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        val fetched = it.getString(nameIndex)
                        if (!fetched.isNullOrBlank()) {
                            rawName = fetched
                        }
                    }
                }
            }

            val dir = File(context.filesDir, "custom_sounds")
            if (!dir.exists()) dir.mkdirs()

            val ts = System.currentTimeMillis()
            val safeFileName = "alarm_audio_${ts}_${
                rawName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            }"
            val destFile = File(dir, safeFileName)

            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            val path = destFile.absolutePath
            val currentList = getUploadedCustomSounds(context).toMutableList()
            val nextNumBen = BengaliUtils.toBengaliDigits(currentList.size + 1)
            val cleanDisplayName = "পছন্দের কাস্টম সাউন্ড $nextNumBen"
            val newUploaded = UploadedCustomSound(
                id = "uploaded_$ts",
                displayName = cleanDisplayName,
                filePath = path
            )
            currentList.add(0, newUploaded)
            saveUploadedCustomSoundsList(context, currentList)

            path to cleanDisplayName
        } catch (_: Throwable) {
            val fallbackPath = uri.toString()
            val currentList = getUploadedCustomSounds(context).toMutableList()
            val nextNumBen = BengaliUtils.toBengaliDigits(currentList.size + 1)
            val cleanFallbackName = "পছন্দের কাস্টম সাউন্ড $nextNumBen"
            currentList.add(
                0,
                UploadedCustomSound(
                    id = "uploaded_${System.currentTimeMillis()}",
                    displayName = cleanFallbackName,
                    filePath = fallbackPath
                )
            )
            saveUploadedCustomSoundsList(context, currentList)
            fallbackPath to cleanFallbackName
        }
    }

    fun performLightTouchDownHaptic(context: Context) {
        try {
            val vibrator = getVibrator(context)
            if (vibrator?.hasVibrator() != true) return
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                    val supported = vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_TICK
                    )
                    if (supported) {
                        val comp = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.55f)
                            .compose()
                        vibrator.vibrate(comp)
                    } else {
                        vibrator.vibrate(
                            VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                        )
                    }
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                    vibrator.vibrate(
                        VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                    )
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                    val amp = if (vibrator.hasAmplitudeControl()) 105 else VibrationEffect.DEFAULT_AMPLITUDE
                    vibrator.vibrate(VibrationEffect.createOneShot(7L, amp))
                }
                else -> {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(7L)
                }
            }
        } catch (_: Throwable) {
        }
    }

    fun performSwitchToggleHaptic(context: Context, isChecked: Boolean) {
        try {
            val vibrator = getVibrator(context)
            if (vibrator?.hasVibrator() == true) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                        val prim1 = if (isChecked) {
                            VibrationEffect.Composition.PRIMITIVE_QUICK_RISE
                        } else {
                            VibrationEffect.Composition.PRIMITIVE_QUICK_FALL
                        }
                        val prim2 = if (isChecked) {
                            VibrationEffect.Composition.PRIMITIVE_CLICK
                        } else {
                            VibrationEffect.Composition.PRIMITIVE_TICK
                        }
                        if (vibrator.areAllPrimitivesSupported(prim1, prim2)) {
                            val effect = VibrationEffect.startComposition()
                                .addPrimitive(prim1, 0.72f)
                                .addPrimitive(prim2, if (isChecked) 1.0f else 0.75f, 18)
                                .compose()
                            vibrator.vibrate(effect)
                        } else {
                            vibrator.vibrate(
                                VibrationEffect.createPredefined(
                                    if (isChecked) VibrationEffect.EFFECT_HEAVY_CLICK else VibrationEffect.EFFECT_CLICK
                                )
                            )
                        }
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                        vibrator.vibrate(
                            VibrationEffect.createPredefined(
                                if (isChecked) VibrationEffect.EFFECT_HEAVY_CLICK else VibrationEffect.EFFECT_CLICK
                            )
                        )
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                        if (vibrator.hasAmplitudeControl()) {
                            val timings = if (isChecked) longArrayOf(0L, 10L, 18L, 14L) else longArrayOf(0L, 12L, 16L, 7L)
                            val amps = if (isChecked) intArrayOf(0, 150, 0, 255) else intArrayOf(0, 220, 0, 110)
                            vibrator.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
                        } else {
                            vibrator.vibrate(VibrationEffect.createOneShot(20L, VibrationEffect.DEFAULT_AMPLITUDE))
                        }
                    }
                    else -> {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(20L)
                    }
                }
            }
        } catch (_: Throwable) {
        }

        triggerClickSoundOnly(context)
    }

    fun performMechanicalClick(context: Context) {
        try {
            val vibrator = getVibrator(context)
            if (vibrator?.hasVibrator() == true) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                        val hasClickAndTick = vibrator.areAllPrimitivesSupported(
                            VibrationEffect.Composition.PRIMITIVE_CLICK,
                            VibrationEffect.Composition.PRIMITIVE_TICK
                        )
                        val hasClickOnly = vibrator.areAllPrimitivesSupported(
                            VibrationEffect.Composition.PRIMITIVE_CLICK
                        )
                        when {
                            hasClickAndTick -> {
                                val effect = VibrationEffect.startComposition()
                                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f)
                                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.52f, 16)
                                    .compose()
                                vibrator.vibrate(effect)
                            }
                            hasClickOnly -> {
                                val effect = VibrationEffect.startComposition()
                                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f)
                                    .compose()
                                vibrator.vibrate(effect)
                            }
                            else -> {
                                vibrator.vibrate(
                                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                                )
                            }
                        }
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                        vibrator.vibrate(
                            VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                        )
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                        if (vibrator.hasAmplitudeControl()) {
                            vibrator.vibrate(
                                VibrationEffect.createWaveform(
                                    longArrayOf(0L, 12L, 14L, 6L),
                                    intArrayOf(0, 240, 0, 125),
                                    -1
                                )
                            )
                        } else {
                            vibrator.vibrate(
                                VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE)
                            )
                        }
                    }
                    else -> {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(18L)
                    }
                }
            }
        } catch (_: Throwable) {
        }

        triggerClickSoundOnly(context)
    }

    fun performErrorShakeHaptic(context: Context) {
        try {
            val vibrator = getVibrator(context)
            if (vibrator?.hasVibrator() == true) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        vibrator.areAllPrimitivesSupported(
                            VibrationEffect.Composition.PRIMITIVE_LOW_TICK,
                            VibrationEffect.Composition.PRIMITIVE_TICK
                        ) -> {
                        val effect = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.95f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.95f, 45)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.65f, 45)
                            .compose()
                        vibrator.vibrate(effect)
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                        vibrator.vibrate(
                            VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK)
                        )
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                        if (vibrator.hasAmplitudeControl()) {
                            vibrator.vibrate(
                                VibrationEffect.createWaveform(
                                    longArrayOf(0L, 28L, 38L, 28L, 36L, 18L),
                                    intArrayOf(0, 230, 0, 230, 0, 140),
                                    -1
                                )
                            )
                        } else {
                            vibrator.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
                        }
                    }
                    else -> {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(45L)
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun triggerClickSoundOnly(context: Context) {
        if (!isButtonClickSoundEnabled(context)) return

        try {
            ensureClickSoundInitialized(context)
            val pool = clickSoundPool
            if (pool != null && clickSoundLoaded && clickSoundId != 0) {
                pool.play(clickSoundId, 0.92f, 0.92f, 1, 0, 1.0f)
            } else {
                playInstantClickPcmFallback()
            }
        } catch (_: Throwable) {
            playInstantClickPcmFallback()
        }
    }

    private fun ensureClickSoundInitialized(context: Context) {
        if (clickSoundPool != null) return
        synchronized(this) {
            if (clickSoundPool != null) return
            try {
                val clickWav = getOrCreateMechanicalClickWav(context)
                val pool = SoundPool.Builder()
                    .setMaxStreams(6)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .build()
                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0 && sampleId == clickSoundId) {
                        clickSoundLoaded = true
                    }
                }
                if (clickWav != null && clickWav.exists()) {
                    clockClickLoad(pool, clickWav)
                }
                clickSoundPool = pool
            } catch (_: Throwable) {
            }
        }
    }

    private fun clockClickLoad(pool: SoundPool, clickWav: File) {
        clickSoundId = pool.load(clickWav.absolutePath, 1)
    }

    private fun buildMechanicalClickPcm(): ByteArray {
        cachedClickPcmBytes?.let { return it }
        val sampleRate = 44100
        val totalSamples = (sampleRate * 0.024).toInt()
        val buffer = ByteBuffer.allocate(totalSamples * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / totalSamples
            val edgeOut = if (progress > 0.85) (1.0 - progress) / 0.15 else 1.0
            val sampleVal = if (progress < 0.25) {
                val p1 = progress / 0.25
                val attack = if (p1 < 0.12) p1 / 0.12 else 1.0
                val env1 = exp(-7.5 * p1) * attack
                val wave1 = 0.58 * sin(2.0 * PI * 1920.0 * t) +
                    0.26 * sin(2.0 * PI * 3350.0 * t) +
                    0.16 * sin(2.0 * PI * 920.0 * t)
                (wave1 * env1 * edgeOut * 28500.0).toInt()
            } else {
                val p2 = (progress - 0.25) / 0.75
                val env2 = exp(-6.8 * p2)
                val wave2 = 0.68 * sin(2.0 * PI * 740.0 * t) +
                    0.32 * sin(2.0 * PI * 1160.0 * t)
                (wave2 * env2 * edgeOut * 24500.0).toInt()
            }
            buffer.putShort(
                sampleVal.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            )
        }
        val bytes = buffer.array()
        cachedClickPcmBytes = bytes
        return bytes
    }

    private fun getOrCreateMechanicalClickWav(context: Context): File? {
        return try {
            val cacheDir = File(context.cacheDir, WAV_CACHE_DIR_NAME)
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val file = File(cacheDir, "mechanical_click_v2.wav")
            if (file.exists() && file.length() > 200L) return file
            val pcm = buildMechanicalClickPcm()
            writeWavFile(file, pcm, 44100)
            file
        } catch (_: Throwable) {
            null
        }
    }

    private fun playInstantClickPcmFallback() {
        val pcm = buildMechanicalClickPcm()
        thread(start = true, isDaemon = true) {
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(44100)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size.coerceAtLeast(2048))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(0.92f)
                track.play()
                Thread.sleep(36L)
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    fun playClockTick(
        context: Context,
        isEvenSecond: Boolean = true,
        forceBypassSettingCheck: Boolean = false
    ) {
        if (!forceBypassSettingCheck && !isClockTickSoundEnabled(context)) return
        if (isAnyForegroundSoundPlaying()) return

        try {
            ensureClockTickSoundInitialized(context)
            val pool = tickSoundPool
            val soundId = if (isEvenSecond) clockTickSoundId else clockTockSoundId
            val isLoaded = if (isEvenSecond) clockTickLoaded else clockTockLoaded
            if (pool != null && isLoaded && soundId != 0) {
                pool.play(soundId, 0.95f, 0.95f, 1, 0, 1.0f)
            } else {
                playInstantClockTickFallback(isEvenSecond)
            }
        } catch (_: Throwable) {
        }
    }

    private fun ensureClockTickSoundInitialized(context: Context) {
        if (tickSoundPool != null) return
        synchronized(this) {
            if (tickSoundPool != null) return
            try {
                val tickWav = getOrCreateClockTickWav(context, isTick = true)
                val tockWav = getOrCreateClockTickWav(context, isTick = false)
                val pool = SoundPool.Builder()
                    .setMaxStreams(2)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .build()
                pool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        if (sampleId == clockTickSoundId) clockTickLoaded = true
                        if (sampleId == clockTockSoundId) clockTockLoaded = true
                    }
                }
                if (tickWav != null && tickWav.exists()) {
                    clockTickSoundId = pool.load(tickWav.absolutePath, 1)
                }
                if (tockWav != null && tockWav.exists()) {
                    clockTockSoundId = pool.load(tockWav.absolutePath, 1)
                }
                tickSoundPool = pool
            } catch (_: Throwable) {
            }
        }
    }

    private fun buildClockTickPcm(isTick: Boolean): ByteArray {
        val cached = if (isTick) cachedClockTickPcmBytes else cachedClockTockPcmBytes
        if (cached != null) return cached

        val sampleRate = 44100
        val totalSamples = (sampleRate * 0.024).toInt()
        val buffer = ByteBuffer.allocate(totalSamples * 2).order(ByteOrder.LITTLE_ENDIAN)
        val primaryFreq = if (isTick) 2350.0 else 1880.0
        val harmonicFreq = if (isTick) 4100.0 else 3250.0
        val bodyFreq = if (isTick) 960.0 else 760.0

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / totalSamples
            val attack = if (progress < 0.03) progress / 0.03 else 1.0
            val edgeOut = if (progress > 0.86) (1.0 - progress) / 0.14 else 1.0
            val env = exp(-8.5 * progress) * attack * edgeOut
            val wave = (
                0.52 * sin(2.0 * PI * primaryFreq * t) +
                    0.28 * sin(2.0 * PI * harmonicFreq * t) +
                    0.28 * sin(2.0 * PI * bodyFreq * t)
                ) / 1.08
            val sampleVal = (wave * env * 30500.0).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
            buffer.putShort(sampleVal)
        }

        val bytes = buffer.array()
        if (isTick) {
            cachedClockTickPcmBytes = bytes
        } else {
            cachedClockTockPcmBytes = bytes
        }
        return bytes
    }

    private fun getOrCreateClockTickWav(context: Context, isTick: Boolean): File? {
        return try {
            val cacheDir = File(context.cacheDir, WAV_CACHE_DIR_NAME)
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val fileName = if (isTick) "clock_tick_v2.wav" else "clock_tock_v2.wav"
            val file = File(cacheDir, fileName)
            if (file.exists() && file.length() > 160L) return file
            val pcm = buildClockTickPcm(isTick)
            writeWavFile(file, pcm, 44100)
            file
        } catch (_: Throwable) {
            null
        }
    }

    private fun playInstantClockTickFallback(isTick: Boolean) {
        val pcm = buildClockTickPcm(isTick)
        thread(start = true, isDaemon = true) {
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(44100)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size.coerceAtLeast(2048))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(0.95f)
                track.play()
                Thread.sleep(36L)
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    /**
     * Plays Timer completion or preview sound cleanly using either the phone's default
     * system notification sound or one of the 10 curated tones (never an alarm's custom song),
     * and automatically stops after `getTimerSoundDurationSeconds(context)` seconds when ringing.
     */
    fun startTimerCompletionSound(
        context: Context,
        soundIdOverride: String? = null,
        durationSecondsOverride: Int? = null,
        loop: Boolean = true,
        isAlarmRinging: Boolean = true,
        onComplete: (() -> Unit)? = null
    ) {
        val chosenId = soundIdOverride ?: getTimerSoundPreference(context)
        val durationSec = (durationSecondsOverride ?: getTimerSoundDurationSeconds(context))
            .coerceIn(1, MAX_TIMER_SOUND_DURATION_SEC)
        val durationLimitMs = durationSec * 1000L

        if (chosenId == TIMER_SOUND_SYSTEM_DEFAULT) {
            stopAllPlayback(forceStopAlarm = true)
            isAlarmCurrentlyRinging = isAlarmRinging
            val sessionId = ++currentPlaybackSessionId
            triggerVibrate(context, isAlarmRinging)
            ensureAudibleStreamVolume(context, isAlarmRinging || loop)
            requestAudioFocusForPlayback(context, isAlarmRinging || loop)

            if (loop) {
                val autoStopTask = Runnable {
                    if (sessionId == currentPlaybackSessionId) {
                        stopAllPlayback(forceStopAlarm = true)
                        onComplete?.invoke()
                    }
                }
                timerDurationStopRunnable = autoStopTask
                mainHandler.postDelayed(autoStopTask, durationLimitMs)
            }

            val systemUri = runCatching {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            }.getOrNull()

            if (systemUri != null) {
                val playedWithMp = playSystemUriWithMediaPlayer(
                    context = context,
                    uri = systemUri,
                    loop = loop,
                    useAlarmStream = isAlarmRinging || loop,
                    onComplete = {
                        if (sessionId == currentPlaybackSessionId) {
                            isAlarmCurrentlyRinging = false
                            mainHandler.post {
                                if (sessionId == currentPlaybackSessionId) {
                                    onComplete?.invoke()
                                }
                            }
                        }
                    }
                )
                if (playedWithMp) return

                val playedWithRingtone = runCatching {
                    val rt = RingtoneManager.getRingtone(context.applicationContext, systemUri)
                    if (rt != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            rt.isLooping = loop
                        }
                        rt.play()
                        activeRingtone = rt
                        true
                    } else {
                        false
                    }
                }.getOrDefault(false)
                if (playedWithRingtone) return
            }

            // Fallback to warm DEFAULT_BELL chime if system notification URI is unavailable
            val option = defaultSoundOptions.first()
            val wavFile = getOrCreateSynthesizedWavFile(context, option)
            if (wavFile != null && playFileOrUriWithMediaPlayer(context, wavFile.absolutePath, loop, isAlarmRinging, onComplete)) {
                return
            }
            playSynthesizedPcmDirectly(context, option, loop, isAlarmRinging, sessionId, onComplete)
            return
        }

        startSoundPlayback(
            context = context,
            soundType = chosenId,
            customSoundUriOrPath = "",
            loop = loop,
            isAlarmRinging = isAlarmRinging,
            onComplete = onComplete
        )
        if (loop) {
            val activeSession = currentPlaybackSessionId
            val autoStopTask = Runnable {
                if (activeSession == currentPlaybackSessionId) {
                    stopAllPlayback(forceStopAlarm = true)
                    onComplete?.invoke()
                }
            }
            timerDurationStopRunnable = autoStopTask
            mainHandler.postDelayed(autoStopTask, durationLimitMs)
        }
    }

    private fun triggerVibrate(context: Context, isAlarmRinging: Boolean) {
        try {
            val appContext = context.applicationContext
            lastVibratorContext = appContext
            val vibrator = getVibrator(appContext)
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val pattern = if (isAlarmRinging) {
                        longArrayOf(0, 350, 220, 350, 220, 450)
                    } else {
                        longArrayOf(0, 160, 100, 160)
                    }
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(pattern, if (isAlarmRinging) 0 else -1)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(350L)
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun playSystemUriWithMediaPlayer(
        context: Context,
        uri: Uri,
        loop: Boolean,
        useAlarmStream: Boolean,
        onComplete: (() -> Unit)?
    ): Boolean {
        return try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(if (useAlarmStream) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            mp.setDataSource(context.applicationContext, uri)
            mp.isLooping = loop
            mp.setVolume(1.0f, 1.0f)
            mp.prepare()
            mp.setOnCompletionListener { player ->
                if (!loop) {
                    runCatching { player.release() }
                    if (activeMediaPlayer === player) {
                        activeMediaPlayer = null
                    }
                    onComplete?.invoke()
                }
            }
            mp.start()
            activeMediaPlayer = mp
            true
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Plays either a user-uploaded custom audio file or one of the 10 curated built-in sounds.
     */
    fun startSoundPlayback(
        context: Context,
        soundType: String,
        customSoundUriOrPath: String = "",
        loop: Boolean = false,
        isAlarmRinging: Boolean = false,
        onComplete: (() -> Unit)? = null
    ) {
        stopAllPlayback(forceStopAlarm = true)
        isAlarmCurrentlyRinging = isAlarmRinging
        val sessionId = ++currentPlaybackSessionId

        val safeOnComplete: () -> Unit = {
            if (sessionId == currentPlaybackSessionId) {
                isAlarmCurrentlyRinging = false
                mainHandler.post {
                    if (sessionId == currentPlaybackSessionId) {
                        onComplete?.invoke()
                    }
                }
            }
        }

        triggerVibrate(context, isAlarmRinging)

        ensureAudibleStreamVolume(context, isAlarmRinging || loop)
        requestAudioFocusForPlayback(context, isAlarmRinging || loop)

        // 1. If user chose a Custom uploaded audio file from phone
        if (soundType == "CUSTOM" && customSoundUriOrPath.isNotBlank()) {
            if (playFileOrUriWithMediaPlayer(context, customSoundUriOrPath, loop, isAlarmRinging, safeOnComplete)) {
                return
            }
        }

        // 2. Curated built-in musical sound option
        val option = defaultSoundOptions.firstOrNull { it.id == soundType } ?: defaultSoundOptions.first()
        val wavFile = getOrCreateSynthesizedWavFile(context, option)
        if (wavFile != null && playFileOrUriWithMediaPlayer(context, wavFile.absolutePath, loop, isAlarmRinging, safeOnComplete)) {
            return
        }

        // 3. Direct low-level PCM AudioTrack fallback
        playSynthesizedPcmDirectly(context, option, loop, isAlarmRinging, sessionId, safeOnComplete)
    }

    private fun requestAudioFocusForPlayback(context: Context, isAlarm: Boolean) {
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(if (isAlarm) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .build()
                audioManager.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                audioManager.requestAudioFocus(
                    null,
                    if (isAlarm) AudioManager.STREAM_ALARM else AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        } catch (_: Throwable) {
        }
    }

    private fun ensureAudibleStreamVolume(context: Context, isAlarm: Boolean) {
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val maxMusic = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val curMusic = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (curMusic <= 2 && maxMusic > 0) {
                audioManager.setStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    (maxMusic * 0.80).toInt().coerceAtLeast(3),
                    0
                )
            }
            val maxAlarm = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val curAlarm = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
            if ((isAlarm && curAlarm < (maxAlarm * 0.65).toInt()) || (curAlarm <= 2 && maxAlarm > 0)) {
                audioManager.setStreamVolume(
                    AudioManager.STREAM_ALARM,
                    (maxAlarm * 0.85).toInt().coerceAtLeast(3),
                    0
                )
            }
        } catch (_: Throwable) {
        }
    }

    private fun playFileOrUriWithMediaPlayer(
        context: Context,
        pathOrUri: String,
        loop: Boolean,
        isAlarmRinging: Boolean,
        onComplete: (() -> Unit)?
    ): Boolean {
        return try {
            val mp = MediaPlayer()
            val useAlarmStream = isAlarmRinging || loop
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(if (useAlarmStream) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            val f = File(pathOrUri)
            if (f.exists()) {
                FileInputStream(f).use { fis ->
                    mp.setDataSource(fis.fd)
                    mp.isLooping = loop
                    mp.setVolume(1.0f, 1.0f)
                    mp.prepare()
                }
            } else {
                mp.setDataSource(context, Uri.parse(pathOrUri))
                mp.isLooping = loop
                mp.setVolume(1.0f, 1.0f)
                mp.prepare()
            }
            mp.setOnCompletionListener { player ->
                if (!loop) {
                    try {
                        player.release()
                    } catch (_: Throwable) {
                    }
                    if (activeMediaPlayer === player) {
                        activeMediaPlayer = null
                    }
                    onComplete?.invoke()
                }
            }
            mp.start()
            activeMediaPlayer = mp
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun playSynthesizedPcmDirectly(
        context: Context,
        option: DefaultAlarmSoundOption,
        loop: Boolean,
        isAlarmRinging: Boolean,
        sessionId: Long,
        onComplete: (() -> Unit)?
    ) {
        val sampleRate = 44100
        val pcmBytes = buildPcmBytesForOption(option, sampleRate)
        if (pcmBytes.isEmpty()) {
            playSystemDefaultAlarmFallback(context)
            return
        }

        isLoopingAudioTrack = loop
        val useAlarmStream = isAlarmRinging || loop
        thread(start = true, isDaemon = false, name = "BauhausAudioTrackThread") {
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(if (useAlarmStream) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                activeAudioTrack = track
                track.play()

                do {
                    var offset = 0
                    val chunk = 4096
                    while (offset < pcmBytes.size && activeAudioTrack === track && sessionId == currentPlaybackSessionId) {
                        val len = minOf(chunk, pcmBytes.size - offset)
                        track.write(pcmBytes, offset, len)
                        offset += len
                    }
                } while (isLoopingAudioTrack && activeAudioTrack === track && sessionId == currentPlaybackSessionId)

                if (activeAudioTrack === track) {
                    try {
                        track.stop()
                        track.release()
                    } catch (_: Throwable) {
                    }
                    activeAudioTrack = null
                    onComplete?.invoke()
                }
            } catch (_: Throwable) {
                playSystemDefaultAlarmFallback(context)
            }
        }
    }

    private fun playSystemDefaultAlarmFallback(context: Context) {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return
            val ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)
            ringtone?.play()
        } catch (_: Throwable) {
        }
    }

    /**
     * 10 Curated, Warm & Pleasant Acoustic Synthesis Algorithms.
     * Smooth zero-crossing edges and rich acoustic harmonics prevent harshness or pops.
     */
    private fun buildPcmBytesForOption(option: DefaultAlarmSoundOption, sampleRate: Int): ByteArray {
        val pcmStream = ByteArrayOutputStream()
        val repeats = if (option.id == "CHIME_ACK") 1 else 2

        repeat(repeats) {
            option.melodyNotes.forEachIndexed { noteIdx, (freq, durationMs) ->
                val safeDurMs = durationMs.coerceIn(40, 1500)
                val numSamples = (sampleRate * (safeDurMs / 1000.0)).toInt()
                val noteBuffer = ByteBuffer.allocate(numSamples * 2).order(ByteOrder.LITTLE_ENDIAN)

                for (i in 0 until numSamples) {
                    if (freq <= 1.0) {
                        noteBuffer.putShort(0)
                    } else {
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / numSamples
                        // Micro-fade window prevents speaker clicks at note boundaries
                        val edgeSmooth = when {
                            progress < 0.015 -> progress / 0.015
                            progress > 0.94 -> (1.0 - progress) / 0.06
                            else -> 1.0
                        }

                        val rawWave = when (option.id) {
                            // #1 Morning Bell (Warm, rich harmonic chime with soft shimmer)
                            "DEFAULT_BELL", "CHIME_ACK" -> {
                                val attack = if (progress < 0.025) progress / 0.025 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val fundamental = sin(2.0 * PI * freq * t)
                                val overtone2 = 0.38 * sin(2.0 * PI * (freq * 2.0) * t)
                                val overtone3 = 0.16 * sin(2.0 * PI * (freq * 3.0) * t)
                                ((fundamental + overtone2 + overtone3) / 1.54) * attack * decay
                            }

                            // #2 Nokia Classic Tune (Warm polyphonic acoustic guitar / Gran Vals bell)
                            "NOKIA_GRAN_VALS" -> {
                                val attack = if (progress < 0.012) progress / 0.012 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val f1 = sin(2.0 * PI * freq * t)
                                val f2 = 0.48 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-1.5 * progress)
                                val f3 = 0.24 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-2.7 * progress)
                                val warmth = 0.18 * sin(2.0 * PI * (freq * 0.5) * t) * exp(-2.0 * progress)
                                ((f1 + f2 + f3 + warmth) / 1.90) * attack * decay
                            }

                            // #3 Classic Digital Clock Bip, Bip, Bip (Crisp triple-pulse digital alarm beep)
                            "IPHONE_MARIMBA_POP" -> {
                                val attack = if (progress < 0.06) progress / 0.06 else 1.0
                                val release = if (progress > 0.85) (1.0 - progress) / 0.15 else 1.0
                                val b1 = sin(2.0 * PI * freq * t)
                                val b2 = 0.22 * sin(2.0 * PI * (freq * 2.0) * t)
                                ((b1 + b2) / 1.22) * attack * release
                            }

                            // #4 Morning Flower Chime (Sparkling chorus celesta + glockenspiel shimmer)
                            "SAMSUNG_MORNING_FLOWER" -> {
                                val attack = if (progress < 0.02) progress / 0.02 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val c1 = sin(2.0 * PI * freq * t)
                                val c2 = 0.62 * sin(2.0 * PI * (freq + 2.8) * t)
                                val glock = 0.30 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-3.4 * progress)
                                val majThird = 0.22 * sin(2.0 * PI * (freq * 1.25) * t)
                                ((c1 + c2 + glock + majThird) / 2.14) * attack * decay
                            }

                            // #5 Crystal Harp Serenade (Sweet angelic crystal harp with silky octave shimmer)
                            "FAJR_SERENE_DAWN" -> {
                                val attack = if (progress < 0.014) progress / 0.014 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val h1 = sin(2.0 * PI * freq * t)
                                val h2 = 0.44 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-1.6 * progress)
                                val h3 = 0.20 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-2.8 * progress)
                                val fifthWarmth = 0.16 * sin(2.0 * PI * (freq * 0.5) * t) * exp(-1.4 * progress)
                                ((h1 + h2 + h3 + fifthWarmth) / 1.80) * attack * decay
                            }

                            // #6 Sweet Kalimba Lullaby (Warm wooden thumb-piano tine with sweet overtone bloom)
                            "MORNING_FLUTE" -> {
                                val attack = if (progress < 0.010) progress / 0.010 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val tineBloom = 0.26 * sin(2.0 * PI * (freq * 2.98) * t) * exp(-10.0 * progress)
                                val k1 = sin(2.0 * PI * freq * t)
                                val k2 = 0.34 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-2.2 * progress)
                                val woodBox = 0.24 * sin(2.0 * PI * (freq * 0.5) * t) * exp(-1.5 * progress)
                                ((k1 + k2 + tineBloom + woodBox) / 1.84) * attack * decay
                            }

                            // #7 Romantic Grand Piano (Warm Für Elise acoustic piano + soft left-hand chord)
                            "COSMIC_ARPEGGIO" -> {
                                val attack = if (progress < 0.012) progress / 0.012 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val p1 = sin(2.0 * PI * freq * t)
                                val p2 = 0.42 * sin(2.0 * PI * (freq * 2.001) * t) * exp(-1.8 * progress)
                                val p3 = 0.20 * sin(2.0 * PI * (freq * 3.003) * t) * exp(-3.4 * progress)
                                val leftHandA2 = if (noteIdx % 4 == 0) {
                                    0.30 * sin(2.0 * PI * 220.0 * t) * exp(-1.4 * progress)
                                } else {
                                    0.0
                                }
                                ((p1 + p2 + p3 + leftHandA2) / 1.92) * attack * decay
                            }

                            // #8 Dreamy Celesta Bell (Magical fairy-tale celesta & glockenspiel bell)
                            "DIGITAL_CHRONO" -> {
                                val attack = if (progress < 0.015) progress / 0.015 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val cel1 = sin(2.0 * PI * freq * t)
                                val cel2 = 0.54 * sin(2.0 * PI * (freq + 2.2) * t)
                                val bellOver = 0.28 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-2.4 * progress)
                                val subPad = 0.20 * sin(2.0 * PI * (freq * 0.5) * t) * exp(-1.6 * progress)
                                ((cel1 + cel2 + bellOver + subPad) / 2.02) * attack * decay
                            }

                            // #9 Golden Music Box (Crystal-clear soothing music box tine waltz)
                            "STUDIO_ALERT" -> {
                                val attack = if (progress < 0.008) progress / 0.008 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val tineClick = 0.22 * sin(2.0 * PI * (freq * 3.98) * t) * exp(-22.0 * progress)
                                val m1 = sin(2.0 * PI * freq * t)
                                val m2 = 0.28 * sin(2.0 * PI * (freq * 2.0) * t) * exp(-3.2 * progress)
                                val waltzBass = 0.30 * sin(2.0 * PI * (freq * 0.5) * t) * exp(-1.7 * progress)
                                ((m1 + m2 + tineClick + waltzBass) / 1.80) * attack * decay
                            }

                            // #10 Sweet Santoor & Piano Breeze (Silky hammered acoustic string & warm chord)
                            "TEMPLE_CHIME" -> {
                                val attack = if (progress < 0.012) progress / 0.012 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val s1 = sin(2.0 * PI * freq * t)
                                val s2 = 0.46 * sin(2.0 * PI * (freq * 2.002) * t) * exp(-1.9 * progress)
                                val s3 = 0.22 * sin(2.0 * PI * (freq * 3.0) * t) * exp(-3.2 * progress)
                                val warmChord = 0.22 * sin(2.0 * PI * (freq * 0.5) * t) * exp(-1.5 * progress)
                                ((s1 + s2 + s3 + warmChord) / 1.90) * attack * decay
                            }

                            else -> {
                                val attack = if (progress < 0.04) progress / 0.04 else 1.0
                                val decay = exp(-option.decayFactor * progress)
                                val fundamental = sin(2.0 * PI * freq * t)
                                val overtone2 = 0.38 * sin(2.0 * PI * (freq * 2.0) * t)
                                val overtone3 = 0.18 * sin(2.0 * PI * (freq * 3.0) * t)
                                ((fundamental + overtone2 + overtone3) / 1.56) * attack * decay
                            }
                        }

                        val sampleVal = (rawWave * edgeSmooth * 27800.0).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                        noteBuffer.putShort(sampleVal)
                    }
                }
                pcmStream.write(noteBuffer.array())
            }
        }
        return pcmStream.toByteArray()
    }

    private fun getOrCreateSynthesizedWavFile(
        context: Context,
        option: DefaultAlarmSoundOption
    ): File? {
        return try {
            val cacheDir = File(context.cacheDir, WAV_CACHE_DIR_NAME)
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val targetFile = File(cacheDir, "${option.id.lowercase()}_v13.wav")
            if (targetFile.exists() && targetFile.length() > 1024L) {
                return targetFile
            }

            val sampleRate = 44100
            val pcmBytes = buildPcmBytesForOption(option, sampleRate)
            writeWavFile(targetFile, pcmBytes, sampleRate)
            targetFile
        } catch (_: Throwable) {
            null
        }
    }

    private fun writeWavFile(destFile: File, pcmData: ByteArray, sampleRate: Int) {
        val totalDataLen = pcmData.size + 36
        val byteRate = sampleRate * 2 // 16-bit mono
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(totalDataLen)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16)
        header.putShort(1)
        header.putShort(1)
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort(2)
        header.putShort(16)
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(pcmData.size)

        FileOutputStream(destFile).use { fos ->
            fos.write(header.array())
            fos.write(pcmData)
        }
    }

    fun stopAllPlayback(forceStopAlarm: Boolean = true) {
        if (isAlarmCurrentlyRinging && !forceStopAlarm) {
            return
        }
        timerDurationStopRunnable?.let { mainHandler.removeCallbacks(it) }
        timerDurationStopRunnable = null
        isAlarmCurrentlyRinging = false
        currentPlaybackSessionId++
        isLoopingAudioTrack = false
        try {
            activeMediaPlayer?.let { mp ->
                mp.setOnCompletionListener(null)
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Throwable) {
        } finally {
            activeMediaPlayer = null
        }

        try {
            activeRingtone?.stop()
        } catch (_: Throwable) {
        } finally {
            activeRingtone = null
        }

        try {
            activeAudioTrack?.let { track ->
                track.pause()
                track.flush()
                track.release()
            }
        } catch (_: Throwable) {
        } finally {
            activeAudioTrack = null
        }

        try {
            lastVibratorContext?.let { ctx ->
                getVibrator(ctx)?.cancel()
            }
        } catch (_: Throwable) {
        }
    }

    fun playSuccessChime(context: Context) {
        val chimeOption = DefaultAlarmSoundOption(
            id = "CHIME_ACK",
            numberBengali = "০",
            titleBengali = "চাইম",
            subtitleBengali = "",
            categoryBadgeBengali = "",
            accentColorHex = 0xFF082D35L,
            melodyNotes = listOf(587.33 to 120, 880.0 to 160)
        )
        val wav = getOrCreateSynthesizedWavFile(context, chimeOption)
        if (wav != null && playFileOrUriWithMediaPlayer(context, wav.absolutePath, loop = false, isAlarmRinging = false, onComplete = null)) {
            return
        }
        playSynthesizedPcmDirectly(context, chimeOption, loop = false, isAlarmRinging = false, sessionId = currentPlaybackSessionId, onComplete = null)
    }

    private fun getVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
