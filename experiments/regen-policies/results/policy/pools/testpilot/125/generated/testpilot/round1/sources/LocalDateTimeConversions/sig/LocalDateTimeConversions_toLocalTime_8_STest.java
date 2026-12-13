package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // 1. Convert from a correctly formatted String
        String timeString = "23:45:01.123";
        LocalTime expectedFromString = LocalTime.of(23, 45, 1, 123_000_000);
        LocalTime actualFromString = LocalDateTimeConversions.toLocalTime(timeString, null);
        assertEquals("String conversion failed", expectedFromString, actualFromString);

        // 2. Convert from an existing LocalTime (should return the same instance/value)
        LocalTime sourceTime = LocalTime.of(9, 15, 30, 500_000_000);
        LocalTime actualFromLocalTime = LocalDateTimeConversions.toLocalTime(sourceTime, null);
        assertEquals("LocalTime conversion failed", sourceTime, actualFromLocalTime);

        // 3. Convert from a java.util.Date (uses the system default zone)
        // Create a Date that represents 12:34:56.789 on the epoch day in the default zone
        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 12, 34, 56, 789_000_000);
        Instant instant = ldt.atZone(ZoneId.systemDefault()).toInstant();
        Date date = Date.from(instant);
        LocalTime expectedFromDate = LocalTime.of(12, 34, 56, 789_000_000);
        LocalTime actualFromDate = LocalDateTimeConversions.toLocalTime(date, null);
        assertEquals("Date conversion failed", expectedFromDate, actualFromDate);

        // 4. Verify that an unsupported type results in an IllegalArgumentException
        try {
            LocalDateTimeConversions.toLocalTime(Integer.valueOf(42), null);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            // expected path
            assertThat(e.getMessage(), Matchers.containsString("cannot be converted to LocalTime"));
        }
    }
}
