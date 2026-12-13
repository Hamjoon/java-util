package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.IntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

public class IntegerConversions_toLocalTime_1_STest {

    @Test
    public void testToLocalTime() {
        // Simple midnight conversion (0 -> 00:00)
        LocalTime midnight = IntegerConversions.toLocalTime(0, null);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        // HHmmss integer conversion
        LocalTime time123456 = IntegerConversions.toLocalTime(123456, null);
        assertEquals(LocalTime.of(12, 34, 56), time123456);

        // Edge of day conversion
        LocalTime time235959 = IntegerConversions.toLocalTime(235959, null);
        assertEquals(LocalTime.of(23, 59, 59), time235959);

        // Invalid value should result in an IllegalArgumentException
        try {
            IntegerConversions.toLocalTime(240000, null);
            fail("Expected IllegalArgumentException for out‑of‑range time value");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
