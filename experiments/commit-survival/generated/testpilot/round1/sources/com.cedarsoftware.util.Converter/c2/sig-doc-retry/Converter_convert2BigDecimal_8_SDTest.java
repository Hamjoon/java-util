package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_8_SDTest {

    @Test
    public void testConvert2BigDecimal() {
        // null and empty string should return BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(null));
        assertEquals(BigDecimal.ZERO, Converter.convert2BigDecimal(""));

        // numeric String
        assertEquals(new BigDecimal("123.45"), Converter.convert2BigDecimal("123.45"));

        // Integer, Long and Double values
        assertEquals(BigDecimal.valueOf(10L), Converter.convert2BigDecimal(Integer.valueOf(10)));
        assertEquals(BigDecimal.valueOf(1234567890123L), Converter.convert2BigDecimal(Long.valueOf(1234567890123L)));
        assertEquals(BigDecimal.valueOf(2.5d), Converter.convert2BigDecimal(Double.valueOf(2.5d)));

        // BigDecimal input should be returned unchanged (same instance)
        BigDecimal original = new BigDecimal("99.99");
        assertSame(original, Converter.convert2BigDecimal(original));

        // non‑numeric String should cause an IllegalArgumentException
        try {
            Converter.convert2BigDecimal("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }
}
