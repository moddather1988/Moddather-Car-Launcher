package com.dawly.carlauncher.data.repository

import com.dawly.carlauncher.data.model.PrayerDashboardState
import com.dawly.carlauncher.data.model.PrayerTimeItem
import java.util.*
import kotlin.math.*

class PrayerTimesRepository {

    private val duas = listOf(
        "رَبِّ زِدْنِي عِلْمًا",
        "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ",
        "اللَّهُمَّ بَارِكْ لَنَا فِي سَفَرِنَا هَٰذَا",
        "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
        "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ هَٰذَا الْيَوْمِ"
    )

    fun computeDashboardState(
        lat: Double,
        lng: Double,
        cityAr: String,
        hanafiAsr: Boolean
    ): PrayerDashboardState {
        val cal = Calendar.getInstance()
        val tzHours = cal.timeZone.getOffset(cal.timeInMillis) / 3600000.0
        val julianDate = julianDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        ) - lng / (15.0 * 24.0)

        val d = julianDate - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))

        val dhuhr = fixHour(12.0 + tzHours - lng / 15.0 - eqt)
        val fajr = dhuhr - hourAngle(19.5, lat, decl)
        val maghrib = dhuhr + hourAngle(0.833, lat, decl)
        val isha = dhuhr + hourAngle(17.5, lat, decl)

        val asrFactor = if (hanafiAsr) 2.0 else 1.0
        val asrAngle = -atanDeg(1.0 / (asrFactor + tanDeg(abs(lat - decl))))
        val asr = dhuhr + hourAngle(asrAngle, lat, decl)

        val list = listOf(
            buildPrayerItem("الفجر", fajr, cal),
            buildPrayerItem("الظهر", dhuhr, cal),
            buildPrayerItem("العصر", asr, cal),
            buildPrayerItem("المغرب", maghrib, cal),
            buildPrayerItem("العشاء", isha, cal)
        )

        val now = System.currentTimeMillis()
        val nextIndex = list.indexOfFirst { it.timestampMillis > now }
        val nextPrayer = if (nextIndex != -1) list[nextIndex] else {
            val tomorrowFajr = list.first()
            tomorrowFajr.copy(timestampMillis = tomorrowFajr.timestampMillis + 86_400_000L)
        }
        val prevPrayer = when {
            nextIndex > 0 -> list[nextIndex - 1]
            nextIndex == 0 -> list.last().copy(timestampMillis = list.last().timestampMillis - 86_400_000L)
            else -> list.last()
        }

        val duaIndex = (cal.get(Calendar.HOUR_OF_DAY) % duas.size)

        return PrayerDashboardState(
            cityAr = cityAr,
            duaAr = duas[duaIndex],
            nextPrayerName = nextPrayer.nameAr,
            nextPrayerTime = nextPrayer.timeFormatted,
            nextPrayerCountdown = formatDuration(nextPrayer.timestampMillis - now),
            previousPrayerName = prevPrayer.nameAr,
            previousPrayerTime = prevPrayer.timeFormatted,
            previousPrayerElapsed = formatDuration(now - prevPrayer.timestampMillis),
            allPrayers = list
        )
    }

    private fun buildPrayerItem(name: String, decimalHour: Double, baseCal: Calendar): PrayerTimeItem {
        val h24 = fixHour(decimalHour)
        val hour = floor(h24).toInt()
        val minute = floor((h24 - hour) * 60.0).toInt()
        val c = (baseCal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val formatted = String.format(Locale.US, "%02d:%02d", h12, minute)
        return PrayerTimeItem(name, formatted, c.timeInMillis)
    }

    private fun formatDuration(millis: Long): String {
        val totalSec = (millis / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    private fun hourAngle(angle: Double, lat: Double, decl: Double): Double {
        val num = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        return acosDeg((num / den).coerceIn(-1.0, 1.0)) / 15.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) { y -= 1; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun fixAngle(a: Double) = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double) = a - 24.0 * floor(a / 24.0)
    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double) = Math.toDegrees(acos(x))
    private fun atanDeg(x: Double) = Math.toDegrees(atan(x))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
}
