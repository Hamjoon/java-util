package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.LocalTime;

public class BigDecimalConversions_toLocalTime_4_SBTest {

    @Test
    public void testToLocalTime() {
        // Normal conversion: 1.5 seconds -> 00:00:01.500
        BigDecimal seconds = new BigDecimal("1.5");
        LocalTime expected = LocalTime.ofNanoOfDay(1_500_000_000L);
        LocalTime actual = BigDecimalConversions.toLocalTime(seconds, (Converter) null);
        assertEquals("Conversion of 1.5 seconds should yield 00:00:01.500", expected, actual);

        // Edge case: value exactly at the upper bound (86399.999999999 seconds)
        BigDecimal maxValid = new BigDecimal("86399.999999999");
        LocalTime maxExpected = LocalTime.MAX; // 23:59:59.999999999
        LocalTime maxActual = BigDecimalConversions.toLocalTime(maxValid, (Converter) null);
        assertEquals("Conversion of max valid seconds should yield LocalTime.MAX", maxExpected, maxActual);

        // Out‑of‑range value should throw IllegalArgumentException
        BigDecimal outOfRange = new BigDecimal("86400"); // 24 hours, exceeds the day
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> BigDecimalConversions.toLocalTime(outOfRange, (Converter) null)
        );
        assertTrue("Exception message should contain the offending value",
                thrown.getMessage().contains("86400"));
    }
}
