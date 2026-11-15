package com.example.util

import java.util.Calendar

object BengaliUtils {
    private val englishToBengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val bengaliToEnglishMap = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )

    val dayShortLabels = listOf("শ", "র", "সো", "ম", "বু", "বৃ", "শু")
    val dayShortLabelsEn = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
    val daySingleCharEn = listOf("S", "S", "M", "T", "W", "T", "F")
    val dayFullLabels = listOf("শনিবার", "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার")
    val dayFullLabelsEn = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday")

    fun dayShortLabels(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.ENGLISH) dayShortLabelsEn else dayShortLabels

    fun dayChipLabels(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.ENGLISH) dayShortLabelsEn else dayShortLabels

    fun dayFullLabels(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.ENGLISH) dayFullLabelsEn else dayFullLabels

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(englishToBengaliDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBengaliDigits(number: Int): String = toBengaliDigits(number.toString())

    fun toBengaliDigits(number: Long): String = toBengaliDigits(number.toString())

    fun formatDigits(input: String, lang: AppLanguage): String =
        if (lang == AppLanguage.BENGALI) toBengaliDigits(input) else toEnglishDigits(input)

    fun formatNumber(number: Int, lang: AppLanguage): String =
        formatDigits(number.toString(), lang)

    fun formatNumber(number: Long, lang: AppLanguage): String =
        formatDigits(number.toString(), lang)

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(bengaliToEnglishMap[ch] ?: ch)
        }
        return sb.toString()
    }

    fun toEnglishInt(bengaliOrEnglish: String): Int? {
        if (bengaliOrEnglish.isBlank()) return null
        val sb = StringBuilder()
        for (ch in bengaliOrEnglish.trim()) {
            when {
                ch in '0'..'9' -> sb.append(ch)
                bengaliToEnglishMap.containsKey(ch) -> sb.append(bengaliToEnglishMap[ch]!!)
                ch == '-' && sb.isEmpty() -> sb.append(ch)
            }
        }
        return sb.toString().toIntOrNull()
    }

    fun formatTwoDigits(value: Int, lang: AppLanguage = AppLanguage.BENGALI): String {
        val padded = value.coerceAtLeast(0).toString().padStart(2, '0')
        return if (lang == AppLanguage.BENGALI) toBengaliDigits(padded) else padded
    }

    fun formatSnoozeDurationLabel(totalMinutes: Int, lang: AppLanguage = AppLanguage.BENGALI): String {
        val safe = totalMinutes.coerceAtLeast(1)
        val hours = safe / 60
        val remMins = safe % 60
        return if (lang == AppLanguage.ENGLISH) {
            when {
                hours > 0 && remMins == 0 -> "${hours} hr"
                hours > 0 -> "${hours} hr ${remMins} min"
                else -> "${safe} min"
            }
        } else {
            when {
                hours > 0 && remMins == 0 -> "${toBengaliDigits(hours)} ঘণ্টা"
                hours > 0 -> "${toBengaliDigits(hours)} ঘণ্টা ${toBengaliDigits(remMins)} মিনিট"
                else -> "${toBengaliDigits(safe)} মিনিট"
            }
        }
    }

    fun formatSnoozeDurationShort(totalMinutes: Int, lang: AppLanguage = AppLanguage.BENGALI): String {
        val safe = totalMinutes.coerceAtLeast(1)
        val hours = safe / 60
        val remMins = safe % 60
        return if (lang == AppLanguage.ENGLISH) {
            when {
                hours > 0 && remMins == 0 -> "${hours}h"
                hours > 0 -> "${hours}h ${remMins}m"
                else -> "${safe}m"
            }
        } else {
            when {
                hours > 0 && remMins == 0 -> "${toBengaliDigits(hours)} ঘণ্টা"
                hours > 0 -> "${toBengaliDigits(hours)} ঘঃ ${toBengaliDigits(remMins)} মিঃ"
                else -> "${toBengaliDigits(safe)} মিঃ"
            }
        }
    }

    fun formatAlarmTime12Hr(
        hour24: Int,
        minute: Int,
        lang: AppLanguage = AppLanguage.BENGALI
    ): Pair<String, String> {
        val isPm = hour24 >= 12
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val timeStr = "${formatTwoDigits(hour12, lang)}:${formatTwoDigits(minute, lang)}"
        val amPm = if (isPm) "PM" else "AM"
        return timeStr to amPm
    }

    fun formatCountdownHMS(totalMillis: Long, lang: AppLanguage = AppLanguage.BENGALI): String {
        val totalSeconds = if (totalMillis <= 0L) 0L else ((totalMillis + 999) / 1000).coerceAtLeast(0)
        val hours = (totalSeconds / 3600).toInt()
        val minutes = ((totalSeconds % 3600) / 60).toInt()
        val seconds = (totalSeconds % 60).toInt()
        return "${formatTwoDigits(hours, lang)}:${formatTwoDigits(minutes, lang)}:${formatTwoDigits(seconds, lang)}"
    }

    fun formatStopwatchMain(elapsedMillis: Long, lang: AppLanguage = AppLanguage.BENGALI): String {
        val totalSeconds = (elapsedMillis / 1000).coerceAtLeast(0)
        val minutes = (totalSeconds / 60).toInt()
        val seconds = (totalSeconds % 60).toInt()
        return "${formatTwoDigits(minutes, lang)}:${formatTwoDigits(seconds, lang)}"
    }

    fun formatStopwatchCentiseconds(elapsedMillis: Long, lang: AppLanguage = AppLanguage.BENGALI): String {
        val centis = ((elapsedMillis % 1000) / 10).toInt().coerceIn(0, 99)
        return ".${formatTwoDigits(centis, lang)}"
    }

    fun formatLapDuration(elapsedMillis: Long, lang: AppLanguage = AppLanguage.BENGALI): String {
        val main = formatStopwatchMain(elapsedMillis, lang)
        val centis = formatStopwatchCentiseconds(elapsedMillis, lang)
        return "$main$centis"
    }

    fun calendarDayIndex(cal: Calendar): Int = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SATURDAY -> 0
        Calendar.SUNDAY -> 1
        Calendar.MONDAY -> 2
        Calendar.TUESDAY -> 3
        Calendar.WEDNESDAY -> 4
        Calendar.THURSDAY -> 5
        Calendar.FRIDAY -> 6
        else -> 0
    }

    fun computeAlarmRemainingMillis(
        hour24: Int,
        minute: Int,
        daysSet: Set<Int> = emptySet(),
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        for (dayOffset in 0..7) {
            val candidate = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val dayIdx = calendarDayIndex(candidate)
            val dayMatches = daysSet.isEmpty() || daysSet.contains(dayIdx)
            if (dayMatches && candidate.timeInMillis > nowMillis) {
                return (candidate.timeInMillis - nowMillis).coerceAtLeast(0L)
            }
        }
        return 24L * 3600_000L
    }

    fun formatAlarmLiveCountdown(
        remainingMillis: Long,
        compact: Boolean = false,
        lang: AppLanguage = AppLanguage.BENGALI
    ): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val days = (totalSeconds / 86400L).toInt()
        val hours = ((totalSeconds % 86400L) / 3600L).toInt()
        val minutes = ((totalSeconds % 3600L) / 60L).toInt()
        val seconds = (totalSeconds % 60L).toInt()

        if (lang == AppLanguage.ENGLISH) {
            if (compact) {
                return when {
                    days > 0 -> "In ${days}d ${hours}h ${formatTwoDigits(minutes, lang)}m"
                    hours > 0 -> "In ${hours}h ${formatTwoDigits(minutes, lang)}m ${formatTwoDigits(seconds, lang)}s"
                    minutes > 0 -> "In ${minutes}m ${formatTwoDigits(seconds, lang)}s"
                    else -> "In ${formatTwoDigits(seconds, lang)}s"
                }
            }
            return when {
                days > 0 -> "In $days days ${hours}h ${formatTwoDigits(minutes, lang)}m ${formatTwoDigits(seconds, lang)}s"
                hours > 0 -> "In $hours hr ${formatTwoDigits(minutes, lang)} min ${formatTwoDigits(seconds, lang)} sec"
                minutes > 0 -> "In $minutes min ${formatTwoDigits(seconds, lang)} sec"
                else -> "In ${formatTwoDigits(seconds, lang)} sec"
            }
        }

        if (compact) {
            return when {
                days > 0 ->
                    "বাকি: ${toBengaliDigits(days)}দিঃ ${toBengaliDigits(hours)}ঘঃ ${formatTwoDigits(minutes)}মিঃ"
                hours > 0 ->
                    "বাকি: ${toBengaliDigits(hours)}ঘঃ ${formatTwoDigits(minutes)}মিঃ ${formatTwoDigits(seconds)}সেঃ"
                minutes > 0 ->
                    "বাকি: ${toBengaliDigits(minutes)}মিঃ ${formatTwoDigits(seconds)}সেঃ"
                else ->
                    "বাকি: ${formatTwoDigits(seconds)} সেঃ"
            }
        }

        return when {
            days > 0 ->
                "বাকি আছে: ${toBengaliDigits(days)} দিন ${toBengaliDigits(hours)} ঘণ্টা ${formatTwoDigits(minutes)} মিনিট ${formatTwoDigits(seconds)} সেঃ"
            hours > 0 ->
                "বাকি আছে: ${toBengaliDigits(hours)} ঘণ্টা ${formatTwoDigits(minutes)} মিনিট ${formatTwoDigits(seconds)} সেকেন্ড"
            minutes > 0 ->
                "বাকি আছে: ${toBengaliDigits(minutes)} মিনিট ${formatTwoDigits(seconds)} সেকেন্ড"
            else ->
                "বাকি আছে: ${formatTwoDigits(seconds)} সেকেন্ড"
        }
    }

    fun formatAlarmHeroCountdown(
        remainingMillis: Long,
        lang: AppLanguage = AppLanguage.BENGALI
    ): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val days = (totalSeconds / 86400L).toInt()
        val hours = ((totalSeconds % 86400L) / 3600L).toInt()
        val minutes = ((totalSeconds % 3600L) / 60L).toInt()
        val seconds = (totalSeconds % 60L).toInt()

        if (lang == AppLanguage.ENGLISH) {
            return when {
                days > 0 -> "$days d $hours hr ${formatTwoDigits(minutes, lang)} min ${formatTwoDigits(seconds, lang)} sec"
                hours > 0 -> "$hours hr ${formatTwoDigits(minutes, lang)} min ${formatTwoDigits(seconds, lang)} sec"
                minutes > 0 -> "$minutes min ${formatTwoDigits(seconds, lang)} sec"
                else -> "${formatTwoDigits(seconds, lang)} sec"
            }
        }

        return when {
            days > 0 ->
                "${toBengaliDigits(days)} দিন ${toBengaliDigits(hours)} ঘণ্টা ${formatTwoDigits(minutes)} মিনিট ${formatTwoDigits(seconds)} সেকেন্ড"
            hours > 0 ->
                "${toBengaliDigits(hours)} ঘণ্টা ${formatTwoDigits(minutes)} মিনিট ${formatTwoDigits(seconds)} সেকেন্ড"
            minutes > 0 ->
                "${toBengaliDigits(minutes)} মিনিট ${formatTwoDigits(seconds)} সেকেন্ড"
            else ->
                "${formatTwoDigits(seconds)} সেকেন্ড"
        }
    }

    fun formatDaysSummary(daysSet: Set<Int>, lang: AppLanguage = AppLanguage.BENGALI): String {
        if (lang == AppLanguage.ENGLISH) {
            if (daysSet.isEmpty()) return "One-time alarm"
            if (daysSet.size == 7) return "Every day"
            val sorted = daysSet.sorted()
            if (sorted == listOf(0, 1, 2, 3, 4, 5)) return "Sat – Thu"
            if (sorted == listOf(1, 2, 3, 4, 5)) return "Sun – Thu"
            if (sorted == listOf(0, 6)) return "Weekends (Sat, Fri)"
            val isContiguous = sorted.size >= 3 && (sorted.last() - sorted.first() == sorted.size - 1)
            if (isContiguous) {
                return "${dayShortLabelsEn[sorted.first()]} – ${dayShortLabelsEn[sorted.last()]}"
            }
            return sorted.joinToString(", ") { dayShortLabelsEn[it.coerceIn(0, 6)] }
        }

        if (daysSet.isEmpty()) return "একবার বাজবে"
        if (daysSet.size == 7) return "প্রতিদিন (শনি - শুক্র)"
        val sorted = daysSet.sorted()
        if (sorted == listOf(0, 1, 2, 3, 4, 5)) return "শনি - বৃহঃ"
        if (sorted == listOf(1, 2, 3, 4, 5)) return "রবি - বৃহঃ"
        if (sorted == listOf(0, 6)) return "সপ্তাহান্তে (শনি, শুক্র)"
        val isContiguous = sorted.size >= 3 && (sorted.last() - sorted.first() == sorted.size - 1)
        if (isContiguous) {
            val startFull = shortRangeName(sorted.first())
            val endFull = shortRangeName(sorted.last())
            return "$startFull - $endFull"
        }
        return sorted.joinToString(", ") { dayShortLabels[it.coerceIn(0, 6)] }
    }

    private fun shortRangeName(dayIndex: Int): String = when (dayIndex) {
        0 -> "শনি"
        1 -> "রবি"
        2 -> "সোম"
        3 -> "মঙ্গল"
        4 -> "বুধ"
        5 -> "বৃহঃ"
        6 -> "শুক্র"
        else -> "শনি"
    }

    private val presetAlarmLabelPairs = listOf(
        "ভোরের শুরু" to "Morning Start",
        "ফজর" to "Fajr Prayer",
        "অফিস" to "Office",
        "পড়াশোনা" to "Study",
        "ব্যায়াম" to "Workout",
        "ওষুধ" to "Medicine",
        "ঘুম থেকে ওঠা" to "Wake Up"
    )

    fun presetAlarmLabels(lang: AppLanguage): List<String> =
        if (lang == AppLanguage.ENGLISH) {
            presetAlarmLabelPairs.map { it.second }
        } else {
            presetAlarmLabelPairs.map { it.first }
        }

    fun localizeAlarmLabel(rawLabel: String, lang: AppLanguage): String {
        val trimmed = rawLabel.trim()
        if (lang == AppLanguage.BENGALI) {
            presetAlarmLabelPairs.firstOrNull { it.second.equals(trimmed, ignoreCase = true) }?.let {
                return it.first
            }
            return when (trimmed) {
                "Work & Focus" -> "অফিস ও স্টুডিও"
                "Evening Study" -> "রাতের পাঠচক্র"
                "Alarm" -> "অ্যালার্ম"
                else -> rawLabel
            }
        }
        presetAlarmLabelPairs.firstOrNull { it.first == trimmed }?.let {
            return it.second
        }
        return when (trimmed) {
            "অফিস ও স্টুডিও" -> "Work & Focus"
            "রাতের পাঠচক্র" -> "Evening Study"
            "অ্যালার্ম" -> "Alarm"
            else -> rawLabel
        }
    }

    fun localizeTimerLabel(rawLabel: String, lang: AppLanguage): String {
        if (lang == AppLanguage.BENGALI) {
            return when (rawLabel) {
                "Focus Timer" -> "ফোকাস টাইমার"
                "Custom Timer" -> "কাস্টম টাইমার"
                else -> rawLabel
            }
        }
        return when (rawLabel) {
            "ফোকাস টাইমার" -> "Focus Timer"
            "কাস্টম টাইমার" -> "Custom Timer"
            else -> rawLabel
        }
    }
}
