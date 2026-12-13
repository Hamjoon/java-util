package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_11_SBDTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBigDecimal(null));

        // empty string should be treated as zero
        BigDecimal emptyResult = Converter.convertToBigDecimal("");
        assertNotNull("empty string should not return null", emptyResult);
        assertEquals("empty string should be converted to 0", BigDecimal.ZERO, emptyResult);

        // numeric string
        BigDecimal fromString = Converter.convertToBigDecimal("123.456");
        assertEquals("String numeric conversion failed", new BigDecimal("123.456"), fromString);

        // integer input
        BigDecimal fromInt = Converter.convertToBigDecimal(42);
        assertEquals("Integer conversion failed", new BigDecimal("42"), fromInt);

        // double input (note: double may have binary representation issues, use string ctor for expected)
        BigDecimal fromDouble = Converter.convertToBigDecimal(3.14);
        assertEquals("Double conversion failed", new BigDecimal("3.14"), fromDouble);

        // already a BigDecimal – should return the same value (not necessarily same instance)
        BigDecimal original = new BigDecimal("987.65");
        BigDecimal fromBigDecimal = Converter.convertToBigDecimal(original);
        assertEquals("BigDecimal input conversion failed", original, fromBigDecimal);
    }
}
