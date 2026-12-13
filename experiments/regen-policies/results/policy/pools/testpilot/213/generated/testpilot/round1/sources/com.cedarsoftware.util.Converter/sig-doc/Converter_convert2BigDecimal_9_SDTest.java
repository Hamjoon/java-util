package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_9_SDTest {

    @Test
    public void testConvert2BigDecimal() {
        // null and empty string should yield BigDecimal.ZERO
        assertEquals("null should convert to 0", BigDecimal.ZERO, Converter.convert2BigDecimal(null));
        assertEquals("empty string should convert to 0", BigDecimal.ZERO, Converter.convert2BigDecimal(""));

        // String containing a valid decimal representation
        BigDecimal fromString = Converter.convert2BigDecimal("123.45");
        assertEquals("String \"123.45\" should convert correctly", new BigDecimal("123.45"), fromString);

        // Integer value
        BigDecimal fromInt = Converter.convert2BigDecimal(123);
        assertEquals("Integer 123 should convert correctly", new BigDecimal("123"), fromInt);

        // Double value (note: double -> string conversion may introduce rounding, use compareTo for safety)
        BigDecimal fromDouble = Converter.convert2BigDecimal(123.45);
        assertEquals("Double 123.45 should convert correctly", 0,
                new BigDecimal("123.45").compareTo(fromDouble));

        // Already a BigDecimal – should be returned unchanged (or equal)
        BigDecimal original = new BigDecimal("99.99");
        BigDecimal fromBigDecimal = Converter.convert2BigDecimal(original);
        assertEquals("BigDecimal instance should be returned unchanged", original, fromBigDecimal);
    }
}
