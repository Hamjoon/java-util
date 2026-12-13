package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;

/**
 * Tests for {@link DurationConversions#toDouble(Object, Converter)}.
 */
public class DurationConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // The Converter argument is not used by the implementation, so we can safely pass null.
        Converter dummyConverter = null;

        // Test a set of durations and their expected double values.
        Object[][] cases = new Object[][]{
                // {Duration, expected double}
                {Duration.ofSeconds(0), 0.0},
                {Duration.ofSeconds(5), 5.0},
                {Duration.ofSeconds(-3), -3.0},
                {Duration.ofMillis(1500), 1.5},
                {Duration.ofNanos(123456789), 0.123456789},
                {Duration.ofSeconds(2, 500_000_000), 2.5},
                {Duration.ofSeconds(-2, -500_000_000), -2.5},
                {Duration.ofMinutes(1).plusSeconds(30).plusNanos(250_000_000), 90.25},
                {Duration.ofHours(1).plusMinutes(15).plusSeconds(30).plusNanos(750_000_000), 4530.75}
        };

        for (Object[] c : cases) {
            Duration dur = (Duration) c[0];
            double expected = (double) c[1];
            double actual = DurationConversions.toDouble(dur, dummyConverter);
            // Use a small delta to account for floating‑point rounding.
            assertEquals("Failed for duration: " + dur, expected, actual, 1e-12);
        }
    }
}
