package com.cedarsoftware.util;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_10_SBTest {

    @Test
    public void testConvert2BigDecimal() {
        // ----- 1. Verify null handling returns BigDecimal.ZERO -----
        BigDecimal nullResult = Converter.convert2BigDecimal(null);
        assertEquals("Null input should return BigDecimal.ZERO", BigDecimal.ZERO, nullResult);

        // ----- 2. Verify non‑null handling performs the conversion correctly -----
        BigDecimal expected = new BigDecimal("12345.67");
        BigDecimal actual = Converter.convert2BigDecimal("12345.67");
        assertEquals("Non‑null input should be converted to the expected BigDecimal",
                     expected, actual);
    }
}
