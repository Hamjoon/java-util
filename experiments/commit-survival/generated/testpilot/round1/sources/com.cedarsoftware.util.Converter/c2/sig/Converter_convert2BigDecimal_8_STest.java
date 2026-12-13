package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_8_STest {

    @Test
    public void testConvert2BigDecimal() {
        // null input should return null
        assertNull(Converter.convert2BigDecimal(null));

        // numeric types
        assertEquals(new BigDecimal("5"), Converter.convert2BigDecimal(Integer.valueOf(5)));
        assertEquals(new BigDecimal("1234567890123"), Converter.convert2BigDecimal(Long.valueOf(1234567890123L)));
        assertEquals(new BigDecimal("2.5"), Converter.convert2BigDecimal(Double.valueOf(2.5)));

        // String representations
        assertEquals(new BigDecimal("123.45"), Converter.convert2BigDecimal("123.45"));
        assertEquals(new BigDecimal("10"), Converter.convert2BigDecimal(" 10 "));

        // Already a BigDecimal – should be returned unchanged (same instance)
        BigDecimal original = new BigDecimal("99.99");
        assertSame(original, Converter.convert2BigDecimal(original));

        // Invalid string should cause NumberFormatException
        try {
            Converter.convert2BigDecimal("abc");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
