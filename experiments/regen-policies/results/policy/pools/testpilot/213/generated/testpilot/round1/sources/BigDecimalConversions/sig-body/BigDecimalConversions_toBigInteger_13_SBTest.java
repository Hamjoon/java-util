package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toBigInteger(Object, Converter)}.
 */
public class BigDecimalConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – create a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive value with fractional part – should truncate toward zero
        BigDecimal pos = new BigDecimal("123.987");
        BigInteger expectedPos = new BigInteger("123");
        BigInteger actualPos = BigDecimalConversions.toBigInteger(pos, mockConverter);
        assertEquals("Positive BigDecimal should be truncated to its integer part", expectedPos, actualPos);

        // Negative value with fractional part – should truncate toward zero (i.e., -123)
        BigDecimal neg = new BigDecimal("-456.789");
        BigInteger expectedNeg = new BigInteger("-456");
        BigInteger actualNeg = BigDecimalConversions.toBigInteger(neg, mockConverter);
        assertEquals("Negative BigDecimal should be truncated toward zero", expectedNeg, actualNeg);

        // Zero value – should return zero
        BigDecimal zero = BigDecimal.ZERO;
        BigInteger expectedZero = BigInteger.ZERO;
        BigInteger actualZero = BigDecimalConversions.toBigInteger(zero, mockConverter);
        assertEquals("Zero BigDecimal should return zero", expectedZero, actualZero);

        // Verify that the converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
