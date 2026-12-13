package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

public class LongConversions_toLocalTime_1_STest {

    @Test
    public void testToLocalTime() {
        // 1) Convert a Long representing seconds‑of‑day to LocalTime
        Long seconds = 3661L; // 1 hour, 1 minute, 1 second
        LocalTime expected = LocalTime.ofSecondOfDay(seconds);
        LocalTime result = LongConversions.toLocalTime(seconds, null);
        assertEquals("Conversion from Long seconds to LocalTime failed", expected, result);

        // 2) If the input is already a LocalTime, the same instance should be returned
        LocalTime now = LocalTime.now().withNano(0); // strip nanos for deterministic equality
        LocalTime result2 = LongConversions.toLocalTime(now, null);
        assertSame("Should return the same LocalTime instance when already LocalTime", now, result2);

        // 3) Null input should yield null
        assertNull("Null input should return null", LongConversions.toLocalTime(null, null));
    }
}
