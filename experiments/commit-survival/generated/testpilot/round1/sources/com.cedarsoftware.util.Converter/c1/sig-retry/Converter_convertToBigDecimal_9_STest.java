package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_9_STest {

    @Test
    public void testConvertToBigDecimal() {
        // null should return null
        assertNull("null input must return null", Converter.convertToBigDecimal(null));

        // BigDecimal input should be returned unchanged (same instance)
        BigDecimal original = new BigDecimal("123.456");
        assertSame("BigDecimal input must be returned unchanged", original,
                Converter.convertToBigDecimal(original));

        // Integer conversion
        assertEquals("Integer conversion failed",
                new BigDecimal("42"),
                Converter.convertToBigDecimal(Integer.valueOf(42)));

        // Long conversion
        assertEquals("Long conversion failed",
                new BigDecimal("-10000000000"),
                Converter.convertToBigDecimal(Long.valueOf(-10_000_000_000L)));

        // Double conversion – uses the string representation to avoid binary‑floating‑point issues
        Double d = 12.34;
        assertEquals("Double conversion failed",
                new BigDecimal(d.toString()),
                Converter.convertToBigDecimal(d));

        // String numeric conversion
        assertEquals("String numeric conversion failed",
                new BigDecimal("9876.54321"),
                Converter.convertToBigDecimal("9876.54321"));

        // String with surrounding whitespace – should throw IllegalArgumentException
        assertThrows("Whitespace‑surrounded string must not be parseable",
                IllegalArgumentException.class,
                () -> Converter.convertToBigDecimal("  3.14  "));

        // Boolean conversion – true => 1, false => 0 (as defined by the library)
        assertEquals("Boolean TRUE conversion failed", BigDecimal.ONE,
                Converter.convertToBigDecimal(Boolean.TRUE));
        assertEquals("Boolean FALSE conversion failed", BigDecimal.ZERO,
                Converter.convertToBigDecimal(Boolean.FALSE));
    }
}
