package app.cartogliss.location

import app.cartogliss.geo.Geo
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Average course over ground, from the fixes of the last [WINDOW_NS] (DESIGN.md, #4).
 *
 * The course is the great-circle bearing from the oldest fix in the window to the newest. It is
 * "established" only while moving steadily: the window is (almost) fully covered by fixes, every fix
 * in it is faster than [MIN_SPEED_MPS], and their GPS bearings stay within [MAX_SPREAD_DEG] of their
 * circular mean.
 */
class CourseTracker {
    private val fixes = ArrayDeque<Fix>()

    fun add(f: Fix) {
        if (fixes.lastOrNull()?.let { it.elapsedNanos >= f.elapsedNanos } == true) return
        fixes.addLast(f)
        // Keep one fix older than the window, so the window can be fully covered.
        while (fixes.size > 2 && f.elapsedNanos - fixes[1].elapsedNanos >= WINDOW_NS) fixes.removeFirst()
    }

    fun clear() = fixes.clear()

    /** The established average course in degrees (0 = north, clockwise), or null. */
    fun course(nowNanos: Long): Double? {
        val last = fixes.lastOrNull() ?: return null
        if (nowNanos - last.elapsedNanos > Fix.RECENT_MS * 1_000_000) return null
        val window = fixes.filter { last.elapsedNanos - it.elapsedNanos <= WINDOW_NS }
        val first = window.first()
        if (last.elapsedNanos - first.elapsedNanos < WINDOW_NS - COVER_SLACK_NS) return null
        if (window.any { (it.speedMps ?: 0f) < MIN_SPEED_MPS }) return null
        val bearings = window.mapNotNull { it.bearingDeg?.toDouble() }
        if (bearings.size >= 2) {
            val mean = circularMean(bearings)
            if (bearings.any { abs(signedDelta(mean, it)) > MAX_SPREAD_DEG }) return null
        }
        if (Geo.distance(first.lat, first.lon, last.lat, last.lon) < MIN_DISTANCE_M) return null
        return Geo.bearing(first.lat, first.lon, last.lat, last.lon)
    }

    companion object {
        const val WINDOW_NS = 10_000_000_000L
        /** Fix timing jitters; a window covered to within this counts as full. */
        const val COVER_SLACK_NS = 1_500_000_000L
        const val MIN_SPEED_MPS = 0.5f
        const val MAX_SPREAD_DEG = 45.0
        const val MIN_DISTANCE_M = 3.0

        /** Angle to turn from [from] to [to], in (-180, 180]: negative = left, positive = right. */
        fun signedDelta(from: Double, to: Double): Double {
            val d = ((to - from) % 360 + 360) % 360
            return if (d > 180) d - 360 else d
        }

        fun circularMean(degs: List<Double>): Double {
            val s = degs.sumOf { sin(Math.toRadians(it)) }
            val c = degs.sumOf { cos(Math.toRadians(it)) }
            return (Math.toDegrees(atan2(s, c)) + 360) % 360
        }

        /** "← 23°" (turn left), "→ 23°" (turn right), "↑ 0°" (on course). */
        fun formatCorrection(deltaDeg: Double): String {
            val n = Math.round(abs(deltaDeg))
            return when {
                n == 0L -> "↑ 0°"
                deltaDeg < 0 -> "← $n°"
                else -> "→ $n°"
            }
        }
    }
}
