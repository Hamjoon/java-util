package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_8_SBTest {

    @Test
    public void testConvert2BigDecimal() {
        // null input should return BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));

        // Integer conversion
        assertEquals(new BigDecimal("123"), Converter.convert2BigDecimal(Integer.valueOf(123)));

        // Long conversion
        assertEquals(new BigDecimal("9876543210"), Converter.convert2BigDecimal(Long.valueOf(9876543210L)));

        // Double conversion (use string constructor to avoid binary rounding issues)
        assertEquals(new BigDecimal("12.34"), Converter.convert2BigDecimal(Double.valueOf(12.34)));

        // String conversion
        assertEquals(new BigDecimal("56.78"), Converter.convert2BigDecimal("56.78"));

        // Already a BigDecimal – should be returned unchanged (or equal)
        BigDecimal original = new BigDecimal("99.99");
        assertEquals(original, Converter.convert2BigDecimal(original));
    }
}
