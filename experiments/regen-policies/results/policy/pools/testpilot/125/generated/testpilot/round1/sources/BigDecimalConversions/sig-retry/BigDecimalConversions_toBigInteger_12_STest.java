package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class BigDecimalConversions_toBigInteger_12_STest {

    /**
     * Verify that a {@link BigDecimal} is correctly converted to a {@link BigInteger}
     * with the fractional part discarded.
     */
    @Test
    public void testToBigIntegerFromBigDecimal() {
        // 1) Direct conversion from a BigDecimal – the fractional part should be discarded.
        BigDecimal bd = new BigDecimal("123.987");
        BigInteger result = BigDecimalConversions.toBigInteger(bd, null);
        assertEquals(new BigInteger("123"), result);
    }

    /**
     * The current implementation of {@code BigDecimalConversions.toBigInteger(Object, Converter)}
     * expects the source object to be a {@link BigDecimal}. Supplying any other type results
     * in a {@link ClassCastException}. This test documents that behaviour.
     */
    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWithInvalidSourceThrowsClassCastException() {
        // 2) When the source object is not a BigDecimal, a ClassCastException is thrown.
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "delegatedString";

        // The method under test will attempt to cast the source to BigDecimal and fail.
        BigDecimalConversions.toBigInteger(source, mockConverter);
    }

    /**
     * Ensure that the converter is *not* invoked when the source is of an invalid type
     * (i.e., the method fails before reaching the delegation step).
     */
    @Test
    public void testConverterNotInvokedOnInvalidSource() {
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "delegatedString";

        try {
            BigDecimalConversions.toBigInteger(source, mockConverter);
            fail("Expected ClassCastException to be thrown");
        } catch (ClassCastException ignored) {
            // expected
        }

        // Verify that the mock converter was never used.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
