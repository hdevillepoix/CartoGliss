package app.cartogliss.geo

import app.cartogliss.settings.AngleFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Coordinate formatting. Signed decimal degrees by default; the other formats use ASCII ' and " (the
 * same characters the input fields produce), with the hemisphere letter first:
 *  - SIGNED: 45.12346, -6.12345
 *  - DD:  N 45.12346°
 *  - DDM: N 45°07.408'
 *  - DMS: N 45°07'24.5"
 */
object Coords {
    fun formatLat(lat: Double, f: AngleFormat): String =
        if (f == AngleFormat.SIGNED) signed(lat) else (if (lat < 0) "S " else "N ") + angle(abs(lat), f, 2)
    fun formatLon(lon: Double, f: AngleFormat): String =
        if (f == AngleFormat.SIGNED) signed(lon) else (if (lon < 0) "W " else "E ") + angle(abs(lon), f, 3)

    fun format(lat: Double, lon: Double, f: AngleFormat): String =
        if (f == AngleFormat.SIGNED) "${signed(lat)}, ${signed(lon)}" else "${formatLat(lat, f)}  ${formatLon(lon, f)}"

    /** "lat,lon" in decimal degrees with 6 decimals, whatever the angle format: for copying and links. */
    fun plain(lat: Double, lon: Double): String {
        fun d(v: Double) = String.format(Locale.ROOT, "%.6f", v).let { if (it.trimStart('-').all { c -> c == '0' || c == '.' }) it.trimStart('-') else it }
        return "${d(lat)},${d(lon)}"
    }

    /** A Google Maps link that drops a pin at the position (Maps URLs, api=1). */
    fun googleMapsUrl(lat: Double, lon: Double): String = "https://www.google.com/maps/search/?api=1&query=${plain(lat, lon)}"

    private fun signed(v: Double): String {
        val s = String.format(Locale.ROOT, "%.5f", v)
        return if (s.trimStart('-').all { it == '0' || it == '.' }) s.trimStart('-') else s // no "-0.00000"
    }

    private fun angle(v: Double, f: AngleFormat, degDigits: Int): String = when (f) {
        AngleFormat.SIGNED -> error("handled by signed()")
        AngleFormat.DD -> String.format(Locale.ROOT, "%.5f°", v)
        AngleFormat.DDM -> {
            // Work in integer thousandths of a minute so 59.9996' rounds up into the next degree.
            val total = (v * 60_000).roundToLong()
            val deg = total / 60_000
            val m = (total % 60_000) / 1000.0
            String.format(Locale.ROOT, "%0${degDigits}d°%06.3f'", deg, m)
        }
        AngleFormat.DMS -> {
            val total = (v * 36_000).roundToLong() // tenths of a second
            val deg = total / 36_000
            val min = (total % 36_000) / 600
            val sec = (total % 600) / 10.0
            String.format(Locale.ROOT, "%0${degDigits}d°%02d'%04.1f\"", deg, min, sec)
        }
    }
}
