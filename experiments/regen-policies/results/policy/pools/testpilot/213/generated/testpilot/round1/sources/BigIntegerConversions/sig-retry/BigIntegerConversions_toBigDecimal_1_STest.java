package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link BigIntegerConversions#toBigDecimal(Object, Converter)}.
 */
public class BigIntegerConversions_toBigDecimal_1_STest {

    @Test
    public void testDirectConversionFromBigInteger() {
        // Direct conversion from BigInteger should succeed without using a Converter
        BigInteger bigInt = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(bigInt);
        BigDecimal actual = BigIntegerConversions.toBigDecimal(bigInt, null);
        assertEquals("BigInteger should be converted to an equivalent BigDecimal", expected, actual);
    }

    @Test
    public void testDelegationForUnsupportedString() {
        // When the value is a String (unsupported directly), the method should delegate to the provided Converter
        String numericString = "98765.4321";
        BigDecimal expected = new BigDecimal(numericString);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(numericString, BigDecimal.class)).thenReturn(expected);

        BigDecimal actual = BigIntegerConversions.toBigDecimal(numericString, mockConverter);
        assertSame("The result should be the exact object returned by the mock Converter", expected, actual);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(numericString, BigDecimal.class);
    }

    @Test
    public void testDelegationForUnsupportedDouble() {
        // When the value is a Double (unsupported directly), the method should delegate to the provided Converter
        Double doubleValue = 12345.6789;
        BigDecimal expected = BigDecimal.valueOf(doubleValue);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(doubleValue, BigDecimal.class)).thenReturn(expected);

        BigDecimal actual = BigIntegerConversions.toBigDecimal(doubleValue, mockConverter);
        assertSame("The result should be the exact object returned by the mock Converter", expected, actual);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(doubleValue, BigDecimal.class);
    }

    @Test
    public void testDelegationForCompletelyUnknownType() {
        // For a type that the method does not understand at all, it should still delegate to the Converter
        Object unknown = new Object();
        BigDecimal expected = new BigDecimal("555.55");

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, BigDecimal.class)).thenReturn(expected);

        BigDecimal actual = BigIntegerConversions.toBigDecimal(unknown, mockConverter);
        assertSame("When type is not directly supported, the method should delegate to the Converter",
                expected, actual);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, BigDecimal.class);
    }
}
