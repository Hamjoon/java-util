package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class YearConversions_toBigDecimal_10_SBTest {

    @Test
    public void testToBigDecimal() {
        // Direct integer input – should be converted to a BigDecimal with the same value
        assertEquals(BigDecimal.valueOf(2020), YearConversions.toBigDecimal(2020, null));

        // String that represents a valid integer – should be parsed and converted
        assertEquals(BigDecimal.valueOf(1999), YearConversions.toBigDecimal("1999", null));

        // Negative integer – ensure sign is preserved
        assertEquals(BigDecimal.valueOf(-42), YearConversions.toBigDecimal(-42, null));

        // Zero – edge case
        assertEquals(BigDecimal.ZERO, YearConversions.toBigDecimal(0, null));

        // Very large integer – verify that the conversion does not overflow
        long large = 9_223_372_036_854_775_807L; // Long.MAX_VALUE
        assertEquals(BigDecimal.valueOf(large), YearConversions.toBigDecimal(large, null));
    }
}
