package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

public class DurationConversions_toAtomicLong_3_SBTest {

    @Test
    public void testToAtomicLong() {
        // Normal conversion: Duration -> AtomicLong (millis)
        Duration duration = Duration.ofSeconds(5, 123_456_789); // 5.123456789 seconds
        long expectedMillis = duration.toMillis();

        AtomicLong result = DurationConversions.toAtomicLong(duration, null);
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong value should match duration in milliseconds",
                     expectedMillis, result.get());

        // Edge case: passing a non‑Duration should throw ClassCastException
        try {
            DurationConversions.toAtomicLong("not a duration", null);
            fail("Expected ClassCastException when converting a non‑Duration object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
