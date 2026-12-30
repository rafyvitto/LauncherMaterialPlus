package com.rafyvitto.MotoFoldcher.fold

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class WeatherGlyph {
    SUNNY,
    PARTLY_CLOUDY,
    CLOUDY,
    RAIN,
    STORM,
    SNOW,
    FOG,
}

@Immutable
data class FlexWeatherSnapshot(
    val tempC: Double,
    val highC: Double,
    val lowC: Double,
    val condition: String,
    val city: String,
    val glyph: WeatherGlyph,
    val fetchedAtMs: Long,
)

@Immutable
data class FlexCalendarEvent(
    val id: Long,
    val title: String,
    val startMs: Long,
    val endMs: Long,
    val allDay: Boolean,
    val colorInt: Int,
)

/** Pure helpers for Flex StandBy Weather & Calendar formatting (unit-tested). */
object FlexStandByCardsMath {
    private val FAHRENHEIT_COUNTRIES = setOf("US", "BS", "BZ", "KY", "PW", "LR", "MH", "FM")

    fun prefersFahrenheit(locale: Locale = Locale.getDefault()): Boolean =
        locale.country.uppercase(Locale.ROOT) in FAHRENHEIT_COUNTRIES

    fun formatTemperature(tempC: Double, useFahrenheit: Boolean): String {
        val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
        return "${value.roundToInt()}°"
    }

    fun describeWmoCode(code: Int): Pair<String, WeatherGlyph> = when (code) {
        0 -> "Clear" to WeatherGlyph.SUNNY
        1, 2 -> "Partly Cloudy" to WeatherGlyph.PARTLY_CLOUDY
        3 -> "Overcast" to WeatherGlyph.CLOUDY
        45, 48 -> "Foggy" to WeatherGlyph.FOG
        51, 53, 55, 56, 57 -> "Drizzle" to WeatherGlyph.RAIN
        61, 63, 65, 66, 67, 80, 81, 82 -> "Rain" to WeatherGlyph.RAIN
        71, 73, 75, 77, 85, 86 -> "Snow" to WeatherGlyph.SNOW
        95, 96, 99 -> "Storm" to WeatherGlyph.STORM
        else -> "Fair" to WeatherGlyph.PARTLY_CLOUDY
    }

    fun glyphFromConditionText(text: String): WeatherGlyph {
        val low = text.lowercase(Locale.ROOT)
        return when {
            "thunder" in low || "storm" in low -> WeatherGlyph.STORM
            "snow" in low || "sleet" in low || "ice" in low || "blizzard" in low -> WeatherGlyph.SNOW
            "rain" in low || "drizzle" in low || "shower" in low -> WeatherGlyph.RAIN
            "fog" in low || "mist" in low || "haze" in low -> WeatherGlyph.FOG
            "partly" in low || "few" in low -> WeatherGlyph.PARTLY_CLOUDY
            "cloud" in low || "overcast" in low -> WeatherGlyph.CLOUDY
            else -> WeatherGlyph.SUNNY
        }
    }

    fun formatEventStart(
        startMs: Long,
        allDay: Boolean,
        is24Hour: Boolean,
        nowMs: Long,
        locale: Locale = Locale.getDefault(),
    ): String {
        if (allDay) return "All day"
        val dayFmt = SimpleDateFormat("yyyyDDD", locale)
        val isToday = dayFmt.format(Date(startMs)) == dayFmt.format(Date(nowMs))
        val timePattern = if (is24Hour) "HH:mm" else "h:mm a"
        return if (isToday) {
            SimpleDateFormat(timePattern, locale).format(Date(startMs))
        } else {
            SimpleDateFormat("EEE $timePattern", locale).format(Date(startMs))
        }
    }
}

/**
 * Fetches current local weather without requiring GPS/location permissions (uses IP-derived city
 * via Open-Meteo / wttr.in fallback) and caches results in memory for 15 minutes.
 */
object FlexWeatherRepository {
    private const val CACHE_TTL_MS = 15 * 60 * 1000L

    @Volatile
    private var cached: FlexWeatherSnapshot? = null

    fun peekCached(): FlexWeatherSnapshot? = cached

    suspend fun loadWeather(forceRefresh: Boolean = false): FlexWeatherSnapshot? {
        val now = System.currentTimeMillis()
        val existing = cached
        if (!forceRefresh && existing != null && (now - existing.fetchedAtMs) < CACHE_TTL_MS) {
            return existing
        }
        return withContext(Dispatchers.IO) {
            val fresh = fetchViaIpGeoAndOpenMeteo(now) ?: fetchViaWttr(now)
            if (fresh != null) {
                cached = fresh
                fresh
            } else {
                existing
            }
        }
    }

    private fun fetchViaIpGeoAndOpenMeteo(nowMs: Long): FlexWeatherSnapshot? = runCatching {
        val geoJson = httpGet("https://ipwho.is/") ?: return@runCatching null
        val geo = JSONObject(geoJson)
        if (!geo.optBoolean("success", true)) return@runCatching null
        val lat = geo.optDouble("latitude", Double.NaN)
        val lon = geo.optDouble("longitude", Double.NaN)
        if (lat.isNaN() || lon.isNaN()) return@runCatching null
        val city = geo.optString("city").ifBlank { geo.optString("region") }.ifBlank { "Local" }

        val weatherUrl =
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min" +
                "&timezone=auto&forecast_days=1"
        val meteoJson = httpGet(weatherUrl) ?: return@runCatching null
        val root = JSONObject(meteoJson)
        val current = root.getJSONObject("current")
        val tempC = current.getDouble("temperature_2m")
        val code = current.optInt("weather_code", 0)
        val daily = root.optJSONObject("daily")
        val highC = daily?.optJSONArray("temperature_2m_max")?.optDouble(0, tempC) ?: tempC
        val lowC = daily?.optJSONArray("temperature_2m_min")?.optDouble(0, tempC) ?: tempC
        val (condition, glyph) = FlexStandByCardsMath.describeWmoCode(code)

        FlexWeatherSnapshot(
            tempC = tempC,
            highC = highC,
            lowC = lowC,
            condition = condition,
            city = city,
            glyph = glyph,
            fetchedAtMs = nowMs,
        )
    }.getOrNull()

    private fun fetchViaWttr(nowMs: Long): FlexWeatherSnapshot? = runCatching {
        val raw = httpGet("https://wttr.in/?format=j1") ?: return@runCatching null
        val root = JSONObject(raw)
        val cur = root.getJSONArray("current_condition").getJSONObject(0)
        val tempC = cur.optString("temp_C").toDoubleOrNull() ?: return@runCatching null
        val desc = cur.optJSONArray("weatherDesc")?.optJSONObject(0)?.optString("value").orEmpty()
            .ifBlank { "Fair" }
        val area = root.optJSONArray("nearest_area")?.optJSONObject(0)
        val city = area?.optJSONArray("areaName")?.optJSONObject(0)?.optString("value").orEmpty()
            .ifBlank { "Local" }
        val today = root.optJSONArray("weather")?.optJSONObject(0)
        val highC = today?.optString("maxtempC")?.toDoubleOrNull() ?: tempC
        val lowC = today?.optString("mintempC")?.toDoubleOrNull() ?: tempC

        FlexWeatherSnapshot(
            tempC = tempC,
            highC = highC,
            lowC = lowC,
            condition = desc,
            city = city,
            glyph = FlexStandByCardsMath.glyphFromConditionText(desc),
            fetchedAtMs = nowMs,
        )
    }.getOrNull()

    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "LauncherMaterialPlus/1.7")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}

/** Reads upcoming calendar events from on-device [CalendarContract.Instances] when granted. */
object FlexCalendarRepository {
    fun hasCalendarPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun loadUpcomingEvents(
        context: Context,
        nowMs: Long = System.currentTimeMillis(),
        limit: Int = 3,
    ): List<FlexCalendarEvent> {
        if (!hasCalendarPermission(context)) return emptyList()
        return withContext(Dispatchers.IO) {
            runCatching {
                val windowEnd = nowMs + 48L * 60L * 60L * 1000L
                val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
                ContentUris.appendId(builder, nowMs - 15L * 60L * 1000L)
                ContentUris.appendId(builder, windowEnd)

                val projection = arrayOf(
                    CalendarContract.Instances.EVENT_ID,
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.BEGIN,
                    CalendarContract.Instances.END,
                    CalendarContract.Instances.ALL_DAY,
                    CalendarContract.Instances.DISPLAY_COLOR,
                )
                val out = mutableListOf<FlexCalendarEvent>()
                context.contentResolver.query(
                    builder.build(),
                    projection,
                    null,
                    null,
                    "${CalendarContract.Instances.BEGIN} ASC",
                )?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_ID)
                    val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                    val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                    val endIdx = cursor.getColumnIndex(CalendarContract.Instances.END)
                    val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                    val colorIdx = cursor.getColumnIndex(CalendarContract.Instances.DISPLAY_COLOR)
                    while (cursor.moveToNext() && out.size < limit) {
                        val title = cursor.getString(titleIdx)?.trim().orEmpty()
                        if (title.isBlank()) continue
                        val end = cursor.getLong(endIdx)
                        val allDay = cursor.getInt(allDayIdx) != 0
                        if (!allDay && end > 0L && end < nowMs) continue
                        out.add(
                            FlexCalendarEvent(
                                id = cursor.getLong(idIdx),
                                title = title,
                                startMs = cursor.getLong(beginIdx),
                                endMs = end,
                                allDay = allDay,
                                colorInt = if (colorIdx >= 0) cursor.getInt(colorIdx) else 0,
                            ),
                        )
                    }
                }
                out
            }.getOrDefault(emptyList())
        }
    }
}
