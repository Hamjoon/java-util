package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;

import java.math.BigInteger;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class BigIntegerConversions_toLocalTime_8_STest {

    @Test
    public void testToLocalTime() {
        // 0 should map to midnight
        LocalTime midnight = BigIntegerConversions.toLocalTime(BigInteger.ZERO, null);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        // 3600 seconds = 01:00
        LocalTime oneHour = BigIntegerConversions.toLocalTime(BigInteger.valueOf(3600), null);
        assertEquals(LocalTime.of(1, 0), oneHour);

        // 3661 seconds = 01:01:01
        LocalTime complex = BigIntegerConversions.toLocalTime(BigInteger.valueOf(3661), null);
        assertEquals(LocalTime.of(1, 1, 1), complex);

        // Non‑numeric input should result in null (converter is not used here)
        assertNull(BigIntegerConversions.toLocalTime("not a number", null));
    }
}
