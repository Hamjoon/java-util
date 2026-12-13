package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.TimeZone;

/**
 * Tests for {@link InstantConversions#toLocalTime(Object, Converter)}.
 */
public class InstantConversions_toLocalTime_15_SBTest {

    @Test
    public void testToLocalTime() {
        // Preserve the original default time zone so we can restore it after the test.
        TimeZone originalDefault = TimeZone.getDefault();
        try {
            // Force a known default zone (UTC) to make the Instant conversion deterministic.
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1. Pass a ZonedDateTime – the method should simply return its LocalTime component.
            ZonedDateTime zoned = ZonedDateTime.of(
                    2023, 5, 10,
                    12, 34, 56, 0,
                    ZoneId.of("America/New_York"));
            LocalTime fromZoned = InstantConversions.toLocalTime(zoned, null);
            assertEquals(LocalTime.of(12, 34, 56), fromZoned);

            // 2. Pass an Instant – with the default zone set to UTC the resulting LocalTime
            //    must match the instant's UTC time-of-day.
            Instant instant = Instant.parse("2023-05-10T12:34:56Z");
            LocalTime fromInstant = InstantConversions.toLocalTime(instant, null);
            assertEquals(LocalTime.of(12, 34, 56), fromInstant);
        } finally {
            // Restore the original default time zone.
            TimeZone.setDefault(originalDefault);
        }
    }
}
