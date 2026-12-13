package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_9_SBDTest {

    @Test
    public void testConvert2BigDecimal() {
        // null should return ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));

        // empty string should return ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));

        // Integer conversion
        assertEquals(new BigDecimal("123"), Converter.convert2BigDecimal(123));

        // Long conversion
        assertEquals(new BigDecimal("1234567890123"), Converter.convert2BigDecimal(1234567890123L));

        // Double conversion (uses BigDecimal.valueOf to avoid binary floating‑point issues)
        assertEquals(BigDecimal.valueOf(12.34), Converter.convert2BigDecimal(12.34));

        // Numeric String conversion
        assertEquals(new BigDecimal("56.78"), Converter.convert2BigDecimal("56.78"));

        // Already a BigDecimal – should be returned unchanged (or equal)
        BigDecimal original = new BigDecimal("9.99");
        assertEquals(original, Converter.convert2BigDecimal(original));
    }
}
