package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toLong(Object, Converter)}.
 */
public class LocalTimeConversions_toLong_3_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1) Convert a LocalTime instance to its millisecond‑of‑day value.
        // -----------------------------------------------------------------
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456); // 12:34:56.789123456
        // LocalTimeConversions.toLong returns the number of milliseconds since start of day.
        long expectedMillis = time.toNanoOfDay() / 1_000_000L;   // expected result
        long actualMillis = LocalTimeConversions.toLong(time, null);
        assertEquals("LocalTime should be converted to milliseconds of day", expectedMillis, actualMillis);

        // -----------------------------------------------------------------
        // 2) Verify that an unsupported source type results in an exception.
        // -----------------------------------------------------------------
        try {
            LocalTimeConversions.toLong("12:34:56", null);
            fail("Expected an IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException ignored) {
            // Expected path – the method should reject non‑LocalTime inputs.
        }
    }
}
