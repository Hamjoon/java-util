package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Year;

import static org.junit.Assert.*;

public class YearConversions_toBigDecimal_10_SBTest {

    @Test
    public void testToBigDecimal() {
        // Integer input
        assertEquals(BigDecimal.valueOf(2023),
                YearConversions.toBigDecimal(Integer.valueOf(2023), null));

        // String input
        assertEquals(BigDecimal.valueOf(1999),
                YearConversions.toBigDecimal("1999", null));

        // java.time.Year input
        assertEquals(BigDecimal.valueOf(2005),
                YearConversions.toBigDecimal(Year.of(2005), null));

        // Invalid input should result in IllegalArgumentException
        try {
            YearConversions.toBigDecimal(new Object(), null);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // test passes
        }
    }
}
