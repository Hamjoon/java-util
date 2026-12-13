package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class BigIntegerConversions_toLocalTime_8_STest {

    // Helper to convert seconds to nanoseconds (the unit expected by BigIntegerConversions.toLocalTime)
    private static BigInteger secondsToNanos(long seconds) {
        return BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L));
    }

    @Test
    public void testToLocalTime() {
        // 0 should map to midnight
        LocalTime midnight = BigIntegerConversions.toLocalTime(BigInteger.ZERO, null);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        // 3600 seconds = 01:00 (converted to nanoseconds)
        LocalTime oneHour = BigIntegerConversions.toLocalTime(secondsToNanos(3600), null);
        assertEquals(LocalTime.of(1, 0), oneHour);

        // 3661 seconds = 01:01:01 (converted to nanoseconds)
        LocalTime complex = BigIntegerConversions.toLocalTime(secondsToNanos(3661), null);
        assertEquals(LocalTime.of(1, 1, 1), complex);

        // Non‑numeric input should result in null (converter is not used here)
        assertNull(BigIntegerConversions.toLocalTime("not a number", null));
    }
}
