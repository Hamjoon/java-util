package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toLong(Object, Converter)}.
 */
public class LocalTimeConversions_toLong_3_STest {

    @Test
    public void testToLong() {
        // Arrange – a LocalTime instance with a non‑zero nanosecond component
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        long expected = time.toNanoOfDay();   // the value that toLong should return

        // Act & Assert – conversion from a LocalTime object
        long fromLocalTime = LocalTimeConversions.toLong(time, null);
        assertEquals("Conversion from LocalTime should yield nanoseconds of day",
                     expected, fromLocalTime);

        // Act & Assert – conversion from a String representation of the same time
        String timeString = time.toString(); // e.g. "13:45:30.123456789"
        long fromString = LocalTimeConversions.toLong(timeString, null);
        assertEquals("Conversion from String should yield the same nanoseconds of day",
                     expected, fromString);
    }
}
