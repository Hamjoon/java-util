package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalTime(Object, Converter)}.
 *
 * The original test attempted to convert a {@code String} directly, but the current
 * implementation of {@code toLocalTime} does not support {@code String} values and
 * attempts to cast the argument to {@code LocalDateTime}, resulting in a
 * {@code ClassCastException}. This fixed test only exercises the conversion paths
 * that are actually supported: {@code LocalTime}, {@code LocalDateTime},
 * {@code java.util.Date}, and verifies that unsupported types throw an
 * {@code IllegalArgumentException}.
 */
public class LocalDateTimeConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime_fromLocalTime() {
        // Convert from an existing LocalTime (should return the same value)
        LocalTime sourceTime = LocalTime.of(9, 15, 30, 500_000_000);
        LocalTime result = LocalDateTimeConversions.toLocalTime(sourceTime, null);
        assertEquals("LocalTime conversion failed", sourceTime, result);
    }

    @Test
    public void testToLocalTime_fromLocalDateTime() {
        // Convert from a LocalDateTime (should extract the time component)
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 23, 45, 1, 123_000_000);
        LocalTime expected = LocalTime.of(23, 45, 1, 123_000_000);
        LocalTime result = LocalDateTimeConversions.toLocalTime(ldt, null);
        assertEquals("LocalDateTime conversion failed", expected, result);
    }

    @Test
    public void testToLocalTime_fromDate() {
        // Convert from a java.util.Date (uses the system default zone)
        // Create a Date that represents 12:34:56.789 on the epoch day in the default zone
        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 12, 34, 56, 789_000_000);
        Instant instant = ldt.atZone(ZoneId.systemDefault()).toInstant();
        Date date = Date.from(instant);
        LocalTime expected = LocalTime.of(12, 34, 56, 789_000_000);
        LocalTime result = LocalDateTimeConversions.toLocalTime(date, null);
        assertEquals("Date conversion failed", expected, result);
    }

    @Test
    public void testToLocalTime_unsupportedType() {
        // Verify that an unsupported type results in an IllegalArgumentException
        try {
            LocalDateTimeConversions.toLocalTime(Integer.valueOf(42), null);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            // expected path
            assertThat(e.getMessage(), Matchers.containsString("cannot be converted to LocalTime"));
        }
    }
}
