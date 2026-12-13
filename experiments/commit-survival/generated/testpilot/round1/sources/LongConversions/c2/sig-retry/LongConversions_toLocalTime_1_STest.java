package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

public class LongConversions_toLocalTime_1_STest {

    @Test
    public void testToLocalTime() {
        // 1) Convert a Long representing milliseconds‑of‑day to LocalTime
        // LongConversions.toLocalTime treats the Long as milliseconds, not seconds.
        Long millis = 3661L; // 3 seconds and 661 milliseconds
        // Build the expected LocalTime from the millisecond value
        long secondsPart = millis / 1000L;
        long nanosPart   = (millis % 1000L) * 1_000_000L;
        LocalTime expected = LocalTime.ofSecondOfDay(secondsPart).plusNanos(nanosPart);

        LocalTime result = LongConversions.toLocalTime(millis, null);
        assertEquals("Conversion from Long milliseconds to LocalTime failed", expected, result);

        // 2) If the input is already a LocalTime, the same instance should be returned
        LocalTime now = LocalTime.now().withNano(0); // strip nanos for deterministic equality
        LocalTime result2 = LongConversions.toLocalTime(now, null);
        assertSame("Should return the same LocalTime instance when already LocalTime", now, result2);

        // 3) Null input should yield null
        assertNull("Null input should return null", LongConversions.toLocalTime(null, null));
    }
}
