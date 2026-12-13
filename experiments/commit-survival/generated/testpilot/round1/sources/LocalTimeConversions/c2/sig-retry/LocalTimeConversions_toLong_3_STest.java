package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toLong(Object, Converter)}.
 *
 * The {@code toLong} conversion for {@link LocalTime} returns the number of **milliseconds**
 * since the start of the day (i.e., the value of {@code LocalTime.toNanoOfDay() / 1_000_000}).
 * The original test expected nanoseconds, which caused a mismatch.
 */
public class LocalTimeConversions_toLong_3_STest {

    @Test
    public void testToLong() {
        // Arrange – a LocalTime instance with a non‑zero nanosecond component
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        long expected = time.toNanoOfDay() / 1_000_000L;   // milliseconds of day

        // Act & Assert – conversion from a LocalTime object
        long fromLocalTime = LocalTimeConversions.toLong(time, null);
        assertEquals("Conversion from LocalTime should yield milliseconds of day",
                     expected, fromLocalTime);

        // Act & Assert – conversion from a String representation of the same time
        String timeString = time.toString(); // e.g. "13:45:30.123456789"
        long fromString = LocalTimeConversions.toLong(timeString, null);
        assertEquals("Conversion from String should yield the same milliseconds of day",
                     expected, fromString);
    }
}
