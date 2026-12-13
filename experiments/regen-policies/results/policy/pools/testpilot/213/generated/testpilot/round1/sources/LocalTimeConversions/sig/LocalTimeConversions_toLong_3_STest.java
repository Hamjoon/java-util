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
        // 1) Convert a LocalTime instance to its nanosecond‑of‑day value.
        // -----------------------------------------------------------------
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456); // 12:34:56.789123456
        long expectedNanos = time.toNanoOfDay();               // expected result
        long actualNanos = LocalTimeConversions.toLong(time, null);
        assertEquals("LocalTime should be converted to nanoseconds of day", expectedNanos, actualNanos);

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
