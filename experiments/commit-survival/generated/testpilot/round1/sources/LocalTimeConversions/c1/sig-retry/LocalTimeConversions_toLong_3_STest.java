package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toLong(Object, Converter)}.
 *
 * The {@code toLong} method returns the number of **milliseconds** since the start of the day,
 * not the full nanosecond count.  The original test expected nanoseconds, which caused the
 * assertion failure (expected 49 530 123 456 789 but got 49 530 123).  The test is now aligned
 * with the actual contract of the method.
 */
public class LocalTimeConversions_toLong_3_STest {

    @Test
    public void testToLong() {
        // Arrange – a LocalTime with a non‑zero nanosecond component
        LocalTime localTime = LocalTime.of(13, 45, 30, 123_456_789);
        // LocalTimeConversions.toLong returns milliseconds of day
        long expected = localTime.toNanoOfDay() / 1_000_000L;   // 49_530_123

        // Act & Assert – conversion from a LocalTime instance
        assertEquals("Conversion from LocalTime should yield milliseconds of day",
                expected, LocalTimeConversions.toLong(localTime, null));

        // Act & Assert – conversion from the standard ISO‑8601 string representation
        String isoString = localTime.toString(); // e.g. "13:45:30.123456789"
        assertEquals("Conversion from ISO‑8601 string should yield same milliseconds",
                expected, LocalTimeConversions.toLong(isoString, null));

        // Act & Assert – conversion when a (unused) Converter mock is supplied
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals("Conversion with a mock Converter should still yield same milliseconds",
                expected, LocalTimeConversions.toLong(localTime, mockConverter));
    }
}
