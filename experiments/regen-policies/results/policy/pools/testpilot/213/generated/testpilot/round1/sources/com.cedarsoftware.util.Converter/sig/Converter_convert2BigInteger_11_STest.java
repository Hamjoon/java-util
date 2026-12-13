package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;

/**
 * Tests for {@link Converter#convert2BigInteger(Object)}.
 */
public class Converter_convert2BigInteger_11_STest {

    @Test
    public void testConvert2BigInteger() {
        // null input should return null
        assertNull("null should convert to null", Converter.convert2BigInteger(null));

        // Integer input
        Integer intVal = 123;
        BigInteger expectedInt = BigInteger.valueOf(123);
        assertEquals("Integer conversion failed", expectedInt, Converter.convert2BigInteger(intVal));

        // Long input
        Long longVal = 456L;
        BigInteger expectedLong = BigInteger.valueOf(456L);
        assertEquals("Long conversion failed", expectedLong, Converter.convert2BigInteger(longVal));

        // Double input – fractional part should be truncated
        Double doubleVal = 12.34;
        BigInteger expectedDouble = BigInteger.valueOf(12);
        assertEquals("Double conversion (truncation) failed", expectedDouble, Converter.convert2BigInteger(doubleVal));

        // String numeric input
        String strVal = "789";
        BigInteger expectedStr = BigInteger.valueOf(789);
        assertEquals("String conversion failed", expectedStr, Converter.convert2BigInteger(strVal));

        // String with surrounding whitespace – should be trimmed and parsed
        String spacedStr = "   321   ";
        BigInteger expectedSpaced = BigInteger.valueOf(321);
        assertEquals("String with whitespace conversion failed", expectedSpaced, Converter.convert2BigInteger(spacedStr));

        // Boolean true should become 1, false should become 0
        assertEquals("Boolean true conversion failed", BigInteger.ONE, Converter.convert2BigInteger(Boolean.TRUE));
        assertEquals("Boolean false conversion failed", BigInteger.ZERO, Converter.convert2BigInteger(Boolean.FALSE));

        // Character representing a digit
        assertEquals("Character digit conversion failed", BigInteger.valueOf(5), Converter.convert2BigInteger('5'));

        // Invalid numeric string should throw a NumberFormatException
        try {
            Converter.convert2BigInteger("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected
        }

        // An object that is not convertible should also throw a NumberFormatException
        try {
            Converter.convert2BigInteger(new Object());
            fail("Expected NumberFormatException for non‑convertible object");
        } catch (NumberFormatException ignored) {
            // expected
        }
    }
}
