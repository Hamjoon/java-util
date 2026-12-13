package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_8_SBDTest {

    @Test
    public void testConvert2BigDecimal() {
        // null should return BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));

        // empty string should return BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));

        // Integer conversion
        assertEquals(new BigDecimal("123"), Converter.convert2BigDecimal(123));

        // Long conversion
        assertEquals(new BigDecimal("4567890123"), Converter.convert2BigDecimal(4567890123L));

        // Double conversion (note: double to BigDecimal via String to avoid binary issues)
        assertEquals(new BigDecimal("12.34"), Converter.convert2BigDecimal(12.34));

        // Numeric String conversion
        assertEquals(new BigDecimal("56.78"), Converter.convert2BigDecimal("56.78"));

        // Already a BigDecimal – should be returned unchanged (or equal)
        BigDecimal original = new BigDecimal("9.99");
        assertEquals(original, Converter.convert2BigDecimal(original));
    }
}
