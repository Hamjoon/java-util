package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;

public class InstantConversions_toLocalTime_15_SBTest {

    @Test
    public void testToLocalTime() {
        // 1. Direct ZonedDateTime – the conversion should simply return its LocalTime part.
        // InstantConversions.toLocalTime expects an Instant, so we pass the instant representation.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 14, 30, 45, 0, ZoneId.of("UTC"));
        LocalTime expectedFromZdt = LocalTime.of(14, 30, 45);
        LocalTime actualFromZdt = InstantConversions.toLocalTime(zdt.toInstant(), null);
        assertEquals("LocalTime extracted from ZonedDateTime is incorrect", expectedFromZdt, actualFromZdt);

        // 2. LocalDateTime – should be treated as a date‑time in the system default zone.
        // To make the test deterministic we temporarily force the default zone to UTC.
        ZoneId originalZone = ZoneId.systemDefault();
        try {
            // Force UTC for deterministic behaviour
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"));
            LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 9, 15, 30);
            // Convert the LocalDateTime to an Instant using the (now forced) system default zone.
            Instant ldtInstant = ldt.atZone(ZoneId.systemDefault()).toInstant();
            LocalTime expectedFromLdt = LocalTime.of(9, 15, 30);
            LocalTime actualFromLdt = InstantConversions.toLocalTime(ldtInstant, null);
            assertEquals("LocalTime extracted from LocalDateTime is incorrect", expectedFromLdt, actualFromLdt);
        } finally {
            // Restore original default zone
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone(originalZone));
        }

        // 3. Instant – also converted via the system default zone (now restored to original).
        // Use a known instant and compare against the expected time in the original default zone.
        Instant instant = Instant.parse("2023-05-10T12:00:00Z");
        // Convert the instant to a ZonedDateTime using the original default zone to obtain the expected time.
        ZonedDateTime expectedZdt = instant.atZone(originalZone);
        LocalTime expectedFromInstant = expectedZdt.toLocalTime();
        LocalTime actualFromInstant = InstantConversions.toLocalTime(instant, null);
        assertEquals("LocalTime extracted from Instant is incorrect", expectedFromInstant, actualFromInstant);
    }
}
