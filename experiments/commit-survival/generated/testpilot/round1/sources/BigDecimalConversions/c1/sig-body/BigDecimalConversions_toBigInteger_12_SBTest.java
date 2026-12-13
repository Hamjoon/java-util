package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link BigDecimalConversions#toBigInteger(Object, Converter)}.
 */
public class BigDecimalConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Normal conversion – fractional part is discarded
        BigDecimal bd = new BigDecimal("12345.678");
        BigInteger expected = bd.toBigInteger(); // = 12345
        assertEquals(expected, BigDecimalConversions.toBigInteger(bd, mockConverter));

        // Zero value
        assertEquals(BigInteger.ZERO, BigDecimalConversions.toBigInteger(BigDecimal.ZERO, mockConverter));

        // Negative value – also truncates toward zero
        BigDecimal neg = new BigDecimal("-10.9");
        assertEquals(new BigInteger("-10"), BigDecimalConversions.toBigInteger(neg, mockConverter));

        // Null input should throw NullPointerException
        try {
            BigDecimalConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Non‑BigDecimal input should throw ClassCastException
        try {
            BigDecimalConversions.toBigInteger("123", mockConverter);
            fail("Expected ClassCastException for non‑BigDecimal input");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
