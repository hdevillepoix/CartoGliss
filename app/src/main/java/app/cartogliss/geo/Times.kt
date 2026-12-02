package app.cartogliss.geo

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object Times {
    /** ISO 8601 with the zone offset, to the second: 2026-12-02T14:32:05+08:00. */
    fun isoLocal(t: Instant, zone: ZoneId): String =
        DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(t.truncatedTo(ChronoUnit.SECONDS).atZone(zone))

    /** ISO 8601 in UTC, to the second: 2026-12-02T06:32:05Z. */
    fun isoUtc(t: Instant): String = t.truncatedTo(ChronoUnit.SECONDS).toString()
}
