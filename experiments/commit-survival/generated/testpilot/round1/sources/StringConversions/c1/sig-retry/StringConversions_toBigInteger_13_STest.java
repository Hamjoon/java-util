package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigInteger;
import java.math.BigDecimal;

import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toBigInteger(Object, Converter)}.
 */
public class StringConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter that will be used only for a type that StringConversions cannot handle itself.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknownObject = new Object();
        BigInteger fallbackResult = new BigInteger("999");
        Mockito.when(mockConverter.convert(unknownObject, BigInteger.class)).thenReturn(fallbackResult);

        // 1. Null input should return zero (the current implementation returns BigInteger.ZERO for null).
        assertEquals("Null source should produce zero",
                BigInteger.ZERO,
                StringConversions.toBigInteger(null, mockConverter));

        // 2. Input already a BigInteger should be returned unchanged.
        BigInteger bi = new BigInteger("12345678901234567890");
        assertSame("Already a BigInteger should be returned as‑is",
                bi, StringConversions.toBigInteger(bi, mockConverter));

        // 3. String containing a decimal number – should be parsed as a whole number (truncates fractional part).
        String decimalString = "12345.67";
        BigInteger expectedFromString = new BigInteger("12345");
        assertEquals("String with decimal should be parsed to whole part",
                expectedFromString, StringConversions.toBigInteger(decimalString, mockConverter));

        // 4. String containing a plain integer.
        assertEquals("String integer conversion",
                new BigInteger("42"),
                StringConversions.toBigInteger("42", mockConverter));

        // 5. Long value.
        assertEquals("Long conversion",
                BigInteger.valueOf(9876543210L),
                StringConversions.toBigInteger(9876543210L, mockConverter));

        // 6. Integer value.
        assertEquals("Integer conversion",
                BigInteger.valueOf(123),
                StringConversions.toBigInteger(Integer.valueOf(123), mockConverter));

        // 7. BigDecimal – should be converted by taking the integer part (floor for positive numbers).
        BigDecimal bd = new BigDecimal("12345.999");
        assertEquals("BigDecimal conversion (floor)",
                new BigInteger("12345"),
                StringConversions.toBigInteger(bd, mockConverter));

        // 8. Boolean true – should be converted to 1, false to 0 (as per typical conversion rules).
        assertEquals("Boolean true conversion",
                BigInteger.ONE,
                StringConversions.toBigInteger(Boolean.TRUE, mockConverter));
        assertEquals("Boolean false conversion",
                BigInteger.ZERO,
                StringConversions.toBigInteger(Boolean.FALSE, mockConverter));

        // 9. An unknown type – the mock Converter should be invoked and its result returned.
        assertSame("Fallback to provided Converter for unknown type",
                fallbackResult,
                StringConversions.toBigInteger(unknownObject, mockConverter));

        // Verify that the mock was called exactly once for the unknown object.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknownObject, BigInteger.class);
    }
}
