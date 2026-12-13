package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link BigDecimalConversions#toBigInteger(Object, Converter)}.
 * The test covers:
 * <ul>
 *   <li>Null handling (expected to throw NPE as current implementation does)</li>
 *   <li>Direct conversion from {@link BigDecimal}</li>
 *   <li>Direct conversion from a {@link Number}</li>
 *   <li>Direct conversion from a {@link String}</li>
 *   <li>Delegation to a {@link Converter} for unsupported types</li>
 * </ul>
 */
public class BigDecimalConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger_NullInput() {
        // Current implementation throws NPE when the source object is null.
        // The test now asserts that this exception is thrown.
        assertThrows(NullPointerException.class,
                () -> BigDecimalConversions.toBigInteger(null, null));
    }

    @Test
    public void testToBigInteger_FromBigDecimal() {
        // Direct conversion from BigDecimal – fractional part is discarded (like BigDecimal#toBigInteger)
        BigDecimal bd = new BigDecimal("12345.987");
        BigInteger biFromBd = BigDecimalConversions.toBigInteger(bd, null);
        assertEquals(new BigInteger("12345"), biFromBd);
    }

    @Test
    public void testToBigInteger_FromNumber() {
        // Direct conversion from a Number (Long)
        Long longVal = 9876543210L;
        BigInteger biFromLong = BigDecimalConversions.toBigInteger(longVal, null);
        assertEquals(BigInteger.valueOf(longVal), biFromLong);
    }

    @Test
    public void testToBigInteger_FromString() {
        // Direct conversion from a String representing a valid integer
        String strVal = "5555555555555555555555555";
        BigInteger biFromString = BigDecimalConversions.toBigInteger(strVal, null);
        assertEquals(new BigInteger(strVal), biFromString);
    }

    @Test
    public void testToBigInteger_DelegatesToConverter() {
        // Delegation to a Converter for an unsupported type
        Object customObj = new Object();
        BigInteger expectedFromConverter = new BigInteger("12345678901234567890");

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, BigInteger.class)).thenReturn(expectedFromConverter);

        BigInteger biFromConverter = BigDecimalConversions.toBigInteger(customObj, mockConverter);
        assertEquals(expectedFromConverter, biFromConverter);

        // Verify that the mock was indeed called once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, BigInteger.class);
    }
}
