package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator
import com.example.model.NumeralFormat
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.localizedDigits(format: NumeralFormat): String {
    if (format == NumeralFormat.ENGLISH) return this
    val sb = StringBuilder(length)
    for (ch in this) {
        if (ch in '0'..'9') {
            sb.append(PERSIAN_DIGITS[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun Int.formatNum(format: NumeralFormat, withGrouping: Boolean = false): String {
    val raw = if (withGrouping) {
        NumberFormat.getIntegerInstance(Locale.US).format(this).let {
            if (format == NumeralFormat.PERSIAN) it.replace(",", "٬") else it
        }
    } else {
        this.toString()
    }
    return raw.localizedDigits(format)
}

fun formatClockHms(totalSeconds: Int, format: NumeralFormat): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hrs = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs).localizedDigits(format)
}

fun formatClockMs(totalSeconds: Int, format: NumeralFormat): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs).localizedDigits(format)
}

fun formatDurationLabelFa(totalSeconds: Int, format: NumeralFormat): String {
    val hrs = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    return when {
        hrs > 0 && mins > 0 -> "${hrs.formatNum(format)} ساعت و ${mins.formatNum(format)} دقیقه"
        hrs > 0 -> "${hrs.formatNum(format)} ساعت"
        else -> "${mins.formatNum(format)} دقیقه"
    }
}

fun todayIso(): String {
    val cal = Calendar.getInstance()
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH) + 1
    val d = cal.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
}

fun isoDaysAgo(daysAgo: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_MONTH, -daysAgo)
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH) + 1
    val d = cal.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
}

data class JalaliDate(val year: Int, val month: Int, val day: Int)

private val JALALI_MONTH_NAMES = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
)

private val GREGORIAN_MONTH_NAMES = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private val PERSIAN_WEEKDAYS = mapOf(
    Calendar.SATURDAY to "شنبه",
    Calendar.SUNDAY to "یک‌شنبه",
    Calendar.MONDAY to "دوشنبه",
    Calendar.TUESDAY to "سه‌شنبه",
    Calendar.WEDNESDAY to "چهارشنبه",
    Calendar.THURSDAY to "پنج‌شنبه",
    Calendar.FRIDAY to "جمعه",
)

fun JalaliDate.monthName(): String = JALALI_MONTH_NAMES.getOrElse(month - 1) { "آبان" }

fun JalaliDate.isLeapYear(): Boolean {
    val mod = year % 33
    return mod == 1 || mod == 5 || mod == 9 || mod == 13 || mod == 17 || mod == 22 || mod == 26 || mod == 30
}

fun jalaliMonthLength(year: Int, month: Int): Int = when {
    month <= 6 -> 31
    month <= 11 -> 30
    JalaliDate(year, 1, 1).isLeapYear() -> 30
    else -> 29
}

fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
    val gDM = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gDM[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + (days / 31)
        jd = 1 + (days % 31)
    } else {
        jm = 7 + ((days - 186) / 30)
        jd = 1 + ((days - 186) % 30)
    }
    return JalaliDate(jy, jm, jd)
}

fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
    var jyAdj = jy + 1595
    var days = -355668 + (365 * jyAdj) + ((jyAdj / 33) * 8) + (((jyAdj % 33) + 3) / 4) + jd +
        if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186
    var gy = 400 * (days / 146097)
    days %= 146097
    if (days > 36524) {
        gy += 100 * (--days / 36524)
        days %= 36524
        if (days >= 365) days++
    }
    gy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        gy += (days - 1) / 365
        days = (days - 1) % 365
    }
    var gd = days + 1
    val salA = intArrayOf(
        0, 31, if ((gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0) 29 else 28,
        31, 30, 31, 30, 31, 31, 30, 31, 30, 31,
    )
    var gm = 0
    while (gm < 13 && gd > salA[gm]) {
        gd -= salA[gm]
        gm++
    }
    return Triple(gy, gm, gd)
}

fun formatDualDateHeader(jalali: JalaliDate, format: NumeralFormat): Pair<String, String> {
    val (gy, gm, gd) = jalaliToGregorian(jalali.year, jalali.month, jalali.day)
    val cal = Calendar.getInstance().apply {
        set(gy, gm - 1, gd)
    }
    val weekday = PERSIAN_WEEKDAYS[cal.get(Calendar.DAY_OF_WEEK)] ?: "پنج‌شنبه"
    val faTitle = "$weekday ${jalali.day.formatNum(format)} ${jalali.monthName()} ${jalali.year.formatNum(format)}"
    val gregSub = "${gd.formatNum(NumeralFormat.ENGLISH)} ${GREGORIAN_MONTH_NAMES.getOrElse(gm - 1) { "November" }} $gy"
    return faTitle to gregSub
}

fun currentJalali(): JalaliDate {
    val cal = Calendar.getInstance()
    return gregorianToJalali(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
    )
}

fun jalaliFirstDayOffset(year: Int, month: Int): Int {
    val (gy, gm, gd) = jalaliToGregorian(year, month, 1)
    val cal = Calendar.getInstance().apply { set(gy, gm - 1, gd) }
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SATURDAY -> 0
        Calendar.SUNDAY -> 1
        Calendar.MONDAY -> 2
        Calendar.TUESDAY -> 3
        Calendar.WEDNESDAY -> 4
        Calendar.THURSDAY -> 5
        Calendar.FRIDAY -> 6
        else -> 0
    }
}

fun formatJalaliShortFromIso(dateIso: String, format: NumeralFormat): String {
    val parts = dateIso.split("-")
    if (parts.size != 3) return dateIso
    val gy = parts[0].toIntOrNull() ?: return dateIso
    val gm = parts[1].toIntOrNull() ?: return dateIso
    val gd = parts[2].toIntOrNull() ?: return dateIso
    val j = gregorianToJalali(gy, gm, gd)
    val y = j.year.formatNum(format)
    val m = String.format(Locale.US, "%02d", j.month).localizedDigits(format)
    val d = String.format(Locale.US, "%02d", j.day).localizedDigits(format)
    return "$y/$m/$d"
}

fun formatJalaliShortFromMillis(millis: Long, format: NumeralFormat): String {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    val j = gregorianToJalali(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
    )
    val hour = String.format(Locale.US, "%02d", cal.get(Calendar.HOUR_OF_DAY)).localizedDigits(format)
    val min = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE)).localizedDigits(format)
    return "${j.day.formatNum(format)} ${j.monthName()} ${j.year.formatNum(format)} • $hour:$min"
}

fun playVictoryChime(enabled: Boolean) {
    if (!enabled) return
    try {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 50)
        tone.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        tone.release()
    } catch (_: Exception) {
        // Ignore audio errors in headless/muted environments
    }
}
