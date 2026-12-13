package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

public class LongConversions_toLocalTime_1_SBTest {

    @Test
    public void testToLocalTime() {
        // ---- Normal conversion ----
        Long validMillis = 12_345L; // 12,345 milliseconds = 12.345 seconds
        LocalTime expected = LocalTime.ofNanoOfDay(validMillis * 1_000_000L);
        LocalTime actual = LongConversions.toLocalTime(validMillis, null);
        assertEquals("Conversion of valid millis should match expected LocalTime", expected, actual);

        // ---- Edge case: maximum valid millis (23:59:59.999) ----
        Long maxMillis = 86_399_999L; // one millisecond before next day
        LocalTime expectedMax = LocalTime.ofNanoOfDay(maxMillis * 1_000_000L);
        LocalTime actualMax = LongConversions.toLocalTime(maxMillis, null);
        assertEquals("Conversion of max valid millis should match expected LocalTime", expectedMax, actualMax);

        // ---- Invalid conversion: negative millis ----
        Long negativeMillis = -1L;
        try {
            LongConversions.toLocalTime(negativeMillis, null);
            fail("Expected IllegalArgumentException for negative millis");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the invalid value",
                    e.getMessage().contains("[" + negativeMillis + "]"));
        }

        // ---- Invalid conversion: millis beyond a day ----
        Long overflowMillis = 86_400_000L; // exactly 24 hours, out of range
        try {
            LongConversions.toLocalTime(overflowMillis, null);
            fail("Expected IllegalArgumentException for overflow millis");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the invalid value",
                    e.getMessage().contains("[" + overflowMillis + "]"));
        }
    }
}
