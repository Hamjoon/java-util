package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

public class BigDecimalConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive value with fractional part – should truncate toward zero
        BigDecimal positive = new BigDecimal("123.456");
        assertEquals(BigInteger.valueOf(123),
                BigDecimalConversions.toBigInteger(positive, mockConverter));

        // Negative value with fractional part – should truncate toward zero
        BigDecimal negative = new BigDecimal("-123.456");
        assertEquals(BigInteger.valueOf(-123),
                BigDecimalConversions.toBigInteger(negative, mockConverter));

        // Zero value – should return ZERO
        BigDecimal zero = new BigDecimal("0");
        assertEquals(BigInteger.ZERO,
                BigDecimalConversions.toBigInteger(zero, mockConverter));

        // Null input – should throw NullPointerException
        try {
            BigDecimalConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Non‑BigDecimal input – should throw ClassCastException
        try {
            BigDecimalConversions.toBigInteger(Integer.valueOf(5), mockConverter);
            fail("Expected ClassCastException for non‑BigDecimal input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
