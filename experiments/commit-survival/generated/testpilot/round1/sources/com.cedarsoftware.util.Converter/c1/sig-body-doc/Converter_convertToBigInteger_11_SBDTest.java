package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convertToBigInteger(Object)}.
 */
public class Converter_convertToBigInteger_11_SBDTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull("null should map to null", Converter.convertToBigInteger(null));

        // empty string should map to zero
        assertEquals("empty string should map to 0", BigInteger.ZERO, Converter.convertToBigInteger(""));

        // numeric strings
        assertEquals("numeric string", new BigInteger("12345"), Converter.convertToBigInteger("12345"));
        assertEquals("negative numeric string", new BigInteger("-987"), Converter.convertToBigInteger("-987"));

        // primitive wrapper numbers
        assertEquals("Long value", BigInteger.valueOf(42L), Converter.convertToBigInteger(Long.valueOf(42L)));
        assertEquals("Integer value", BigInteger.valueOf(7L), Converter.convertToBigInteger(Integer.valueOf(7)));

        // BigDecimal (fractional part should be discarded)
        assertEquals("BigDecimal whole part", BigInteger.valueOf(1000L),
                Converter.convertToBigInteger(new BigDecimal("1000.00")));

        // Double that represents a whole number
        assertEquals("Double whole number", BigInteger.valueOf(3L), Converter.convertToBigInteger(Double.valueOf(3.0)));

        // Unsupported type should result in an exception (Converter throws a RuntimeException on failure)
        try {
            Converter.convertToBigInteger(Boolean.TRUE);
            fail("Expected an exception for unsupported type Boolean");
        } catch (Exception ignored) {
            // Expected path – any exception indicates the conversion failed as intended
        }
    }
}
