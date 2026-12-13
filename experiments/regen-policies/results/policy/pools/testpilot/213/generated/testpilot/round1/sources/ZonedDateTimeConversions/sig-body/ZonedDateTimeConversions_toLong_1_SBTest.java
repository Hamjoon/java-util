package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLong(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // Test with a UTC ZonedDateTime that includes nanoseconds (they should be truncated to milliseconds)
        ZonedDateTime utcDateTime = ZonedDateTime.of(
                2020, 5, 15,               // year, month, day
                12, 30, 45,                // hour, minute, second
                123_456_789,               // nanosecond (will be truncated to 123 ms)
                ZoneId.of("UTC"));
        long expectedUtcMillis = utcDateTime.toInstant().toEpochMilli();
        long actualUtcMillis = ZonedDateTimeConversions.toLong(utcDateTime, null);
        assertEquals("UTC ZonedDateTime should convert to correct epoch milliseconds", expectedUtcMillis, actualUtcMillis);

        // Test with a non‑UTC zone to ensure the conversion uses the instant (i.e., absolute point in time)
        ZonedDateTime parisDateTime = ZonedDateTime.of(
                2020, 5, 15,
                14, 30, 45,
                0,
                ZoneId.of("Europe/Paris")); // Paris is UTC+2 in May (CEST)
        long expectedParisMillis = parisDateTime.toInstant().toEpochMilli();
        long actualParisMillis = ZonedDateTimeConversions.toLong(parisDateTime, null);
        assertEquals("ZonedDateTime with offset should convert to the same instant milliseconds", expectedParisMillis, actualParisMillis);
    }
}
