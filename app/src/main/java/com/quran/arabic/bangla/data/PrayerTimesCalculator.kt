package com.quran.arabic.bangla.data

import androidx.compose.runtime.Immutable
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

@Immutable
data class PrayerMethod(
    val id: String,
    val nameBn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutesAfterMaghrib: Int = 0
)

@Immutable
data class PrayerSchedule(
    val fajrMin: Int,
    val sunriseMin: Int,
    val dhuhrMin: Int,
    val asrMin: Int,
    val maghribMin: Int,
    val ishaMin: Int,
    val sahriEndMin: Int,
    val iftarMin: Int
) {
    data class Slot(val id: String, val nameBn: String, val minuteOfDay: Int)

    fun slots(): List<Slot> = listOf(
        Slot("fajr", "ফজর", fajrMin),
        Slot("sunrise", "সূর্যোদয়", sunriseMin),
        Slot("dhuhr", "যোহর", dhuhrMin),
        Slot("asr", "আসর", asrMin),
        Slot("maghrib", "মাগরিব", maghribMin),
        Slot("isha", "ইশা", ishaMin)
    )

    fun nextPrayer(nowMinOfDay: Int): Pair<Slot, Int> {
        val prayers = listOf(
            Slot("fajr", "ফজর", fajrMin),
            Slot("dhuhr", "যোহর", dhuhrMin),
            Slot("asr", "আসর", asrMin),
            Slot("maghrib", "মাগরিব", maghribMin),
            Slot("isha", "ইশা", ishaMin)
        )
        for (p in prayers) {
            if (p.minuteOfDay > nowMinOfDay) {
                return p to (p.minuteOfDay - nowMinOfDay)
            }
        }
        return prayers.first() to (24 * 60 - nowMinOfDay + prayers.first().minuteOfDay)
    }
}

/**
 * Offline astronomical Prayer Times & Qibla Bearing calculator.
 * Standard solar position equations (Jean Meeus / PrayTimes convention).
 */
object PrayerTimesCalculator {

    const val KAABA_LAT = 21.4225
    const val KAABA_LON = 39.8262

    val METHODS: List<PrayerMethod> = listOf(
        PrayerMethod("karachi", "ইসলামিক ফাউন্ডেশন / করাচি (১৮° / ১৮°)", 18.0, 18.0),
        PrayerMethod("mwl", "মুসলিম ওয়ার্ল্ড লিগ (১৮° / ১৭°)", 18.0, 17.0),
        PrayerMethod("umm_al_qura", "উম্মুল কুরা, মক্কা (১৮.৫° / ৯০ মি.)", 18.5, 0.0, 90),
        PrayerMethod("egypt", "মিশরীয় জরিপ কর্তৃপক্ষ (১৯.৫° / ১৭.৫°)", 19.5, 17.5)
    )

    fun getMethod(id: String): PrayerMethod =
        METHODS.firstOrNull { it.id == id } ?: METHODS.first()

    fun calculate(
        lat: Double,
        lon: Double,
        methodId: String,
        asrHanafi: Boolean,
        calendar: Calendar = Calendar.getInstance()
    ): PrayerSchedule {
        val method = getMethod(methodId)
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = calendar.timeZone.getOffset(calendar.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd)

        val dhuhrHours = fixHour(12.0 + tzOffsetHours - lon / 15.0 - eqt)
        val fajrOffset = sunAngleTime(method.fajrAngle, lat, decl)
        val sunriseOffset = sunAngleTime(0.833, lat, decl)
        val asrShadowFactor = if (asrHanafi) 2.0 else 1.0
        val asrOffset = asrTime(asrShadowFactor, lat, decl)
        val ishaOffset = if (method.ishaFixedMinutesAfterMaghrib > 0) 0.0 else sunAngleTime(method.ishaAngle, lat, decl)

        val fajr = dhuhrHours - fajrOffset
        val sunrise = dhuhrHours - sunriseOffset
        val dhuhr = dhuhrHours
        val asr = dhuhrHours + asrOffset
        val maghrib = dhuhrHours + sunriseOffset
        val isha = if (method.ishaFixedMinutesAfterMaghrib > 0) {
            maghrib + method.ishaFixedMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHours + ishaOffset
        }

        val toMin = { h: Double -> (Math.round(fixHour(h) * 60.0).toInt()).coerceIn(0, 1439) }
        val fajrM = toMin(fajr)
        val maghribM = toMin(maghrib)
        return PrayerSchedule(
            fajrMin = fajrM,
            sunriseMin = toMin(sunrise),
            dhuhrMin = toMin(dhuhr),
            asrMin = toMin(asr),
            maghribMin = maghribM,
            ishaMin = toMin(isha),
            sahriEndMin = (fajrM - 3).coerceAtLeast(0), // 3-minute precaution margin
            iftarMin = maghribM
        )
    }

    /** Great-circle bearing angle (0°=North, 90°=East, 180°=South, 270°=West) from (lat, lon) to Kaaba. */
    fun qiblaBearingDegrees(lat: Double, lon: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLambda = Math.toRadians(KAABA_LON - lon)
        val y = sin(dLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(dLambda)
        val deg = Math.toDegrees(atan2(y, x))
        return (deg + 360.0) % 360.0
    }

    fun formatMinuteOfDay(
        minuteOfDay: Int,
        use24Hour: Boolean = false,
        useBanglaDigits: Boolean = true
    ): String {
        val safe = ((minuteOfDay % 1440) + 1440) % 1440
        val h = safe / 60
        val m = safe % 60
        val raw = if (use24Hour) {
            String.format(Locale.US, "%02d:%02d", h, m)
        } else {
            val period = if (h < 12) "AM" else "PM"
            val h12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            String.format(Locale.US, "%02d:%02d %s", h12, m, period)
        }
        return QuranText.formatDigits(raw, useBanglaDigits)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dSin(g) + 0.020 * dSin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = dAtan2(dCos(e) * dSin(l), dCos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = dAsin(dSin(e) * dSin(l))
        return decl to eqt
    }

    private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
        val num = -dSin(angle) - dSin(lat) * dSin(decl)
        val den = dCos(lat) * dCos(decl)
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        return dAcos(ratio) / 15.0
    }

    private fun asrTime(factor: Double, lat: Double, decl: Double): Double {
        val angle = -dAcot(factor + dTan(kotlin.math.abs(lat - decl)))
        return sunAngleTime(angle, lat, decl)
    }

    private fun dSin(d: Double) = sin(d * PI / 180.0)
    private fun dCos(d: Double) = cos(d * PI / 180.0)
    private fun dTan(d: Double) = tan(d * PI / 180.0)
    private fun dAsin(x: Double) = asin(x) * 180.0 / PI
    private fun dAcos(x: Double) = acos(x) * 180.0 / PI
    private fun dAtan2(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun dAcot(x: Double) = atan(1.0 / x) * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }
    private fun fixHour(h: Double): Double {
        val r = h - 24.0 * floor(h / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}
