package app.cartogliss.location

import org.junit.Assert.assertEquals
import org.junit.Test

class BaroTest {
    @Test
    fun standardAtmosphere() {
        assertEquals(0.0, Baro.altitude(1013.25, Baro.STANDARD_HPA), 1e-9)
        // ISA: ~898.7 hPa at 1000 m, ~795 hPa at 2000 m.
        assertEquals(1000.0, Baro.altitude(898.75, Baro.STANDARD_HPA), 5.0)
        assertEquals(2000.0, Baro.altitude(795.0, Baro.STANDARD_HPA), 10.0)
    }

    @Test
    fun calibrationRoundTrip() {
        val p = 952.3
        for (alt in listOf(-30.0, 0.0, 412.0, 2650.0)) {
            val ref = Baro.seaLevelPressure(p, alt)
            assertEquals(alt, Baro.altitude(p, ref), 1e-6)
        }
    }
}
