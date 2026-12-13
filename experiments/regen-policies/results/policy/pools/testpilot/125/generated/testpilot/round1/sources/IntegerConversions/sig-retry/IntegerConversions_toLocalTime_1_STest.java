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

        // Integer interpreted as milliseconds since midnight
        // 123 456 ms = 2 min 3 sec 456 ms
        LocalTime timeFromMillis123456 = IntegerConversions.toLocalTime(123456, null);
        assertEquals(LocalTime.of(0, 2, 3, 456_000_000), timeFromMillis123456);

        // 235 959 ms = 3 min 55 sec 959 ms
        LocalTime timeFromMillis235959 = IntegerConversions.toLocalTime(235959, null);
        assertEquals(LocalTime.of(0, 3, 55, 959_000_000), timeFromMillis235959);

        // Invalid value (greater than the number of milliseconds in a day) should result in an IllegalArgumentException
        try {
            // 86 400 001 ms is one millisecond beyond a full day
            IntegerConversions.toLocalTime(86_400_001, null);
            fail("Expected IllegalArgumentException for out‑of‑range time value");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
