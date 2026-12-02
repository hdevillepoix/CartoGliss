package app.cartogliss.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CourseTrackerTest {
    private val s = 1_000_000_000L

    /** A fix [t] seconds in, [northM] / [eastM] metres from a start point near Perth. */
    private fun fix(t: Int, northM: Double, eastM: Double, speed: Float? = 1.4f, bearing: Float? = null) = Fix(
        lat = -31.95 + northM / 111_195.0,
        lon = 115.86 + eastM / (111_195.0 * Math.cos(Math.toRadians(-31.95))),
        altitudeM = null, accuracyM = 5f, speedMps = speed, bearingDeg = bearing,
        timeMs = t * 1000L, elapsedNanos = t * s,
    )

    private fun walkEast(tr: CourseTracker, seconds: Int, bearing: Float? = 90f) {
        for (t in 0..seconds) tr.add(fix(t, 0.0, 1.4 * t, bearing = bearing))
    }

    @Test
    fun steadyWalk_givesCourse() {
        val tr = CourseTracker()
        walkEast(tr, 15)
        assertEquals(90.0, tr.course(15 * s)!!, 0.5)
    }

    @Test
    fun windowNotYetCovered_noCourse() {
        val tr = CourseTracker()
        walkEast(tr, 5)
        assertNull(tr.course(5 * s))
    }

    @Test
    fun staleFix_noCourse() {
        val tr = CourseTracker()
        walkEast(tr, 15)
        assertNull(tr.course(30 * s))
    }

    @Test
    fun stoppedInWindow_noCourse() {
        val tr = CourseTracker()
        for (t in 0..15) tr.add(fix(t, 0.0, 1.4 * t, speed = if (t == 12) 0.1f else 1.4f, bearing = 90f))
        assertNull(tr.course(15 * s))
    }

    @Test
    fun wanderingBearings_noCourse() {
        val tr = CourseTracker()
        for (t in 0..15) tr.add(fix(t, 0.0, 1.4 * t, bearing = if (t % 2 == 0) 0f else 180f))
        assertNull(tr.course(15 * s))
    }

    @Test
    fun courseFollowsTheLastTenSeconds() {
        val tr = CourseTracker()
        // 20 s north, then 12 s east.
        for (t in 0..20) tr.add(fix(t, 1.4 * t, 0.0, bearing = 0f))
        for (t in 21..32) tr.add(fix(t, 28.0, 1.4 * (t - 20), bearing = 90f))
        assertEquals(90.0, tr.course(32 * s)!!, 1.0)
    }

    @Test
    fun noBearings_stillUsesPositions() {
        val tr = CourseTracker()
        walkEast(tr, 15, bearing = null)
        assertNotNull(tr.course(15 * s))
    }

    @Test
    fun signedDelta_leftIsNegative() {
        assertEquals(-30.0, CourseTracker.signedDelta(90.0, 60.0), 1e-9)
        assertEquals(20.0, CourseTracker.signedDelta(350.0, 10.0), 1e-9)
        assertEquals(-20.0, CourseTracker.signedDelta(10.0, 350.0), 1e-9)
        assertEquals(180.0, CourseTracker.signedDelta(0.0, 180.0), 1e-9)
    }

    @Test
    fun format() {
        assertEquals("← 23°", CourseTracker.formatCorrection(-23.4))
        assertEquals("→ 124°", CourseTracker.formatCorrection(123.6))
        assertEquals("↑ 0°", CourseTracker.formatCorrection(0.3))
    }

    @Test
    fun circularMean_wrapsNorth() {
        assertEquals(0.0, CourseTracker.circularMean(listOf(350.0, 10.0)).let { if (it > 180) it - 360 else it }, 1e-9)
    }
}
