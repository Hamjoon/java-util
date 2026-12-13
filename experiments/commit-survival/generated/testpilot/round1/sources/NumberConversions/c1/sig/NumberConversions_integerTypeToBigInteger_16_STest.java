package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#integerTypeToBigInteger(Object, Converter)}.
 */
public class NumberConversions_integerTypeToBigInteger_16_STest {

    @Test
    public void testIntegerTypeToBigInteger() {
        // A mock Converter – the method under test should not invoke any conversion
        Converter converter = Mockito.mock(Converter.class);

        Object[][] cases = {
                { (byte) 5,               BigInteger.valueOf(5) },
                { (short) 7,              BigInteger.valueOf(7) },
                { 10,                     BigInteger.valueOf(10) },
                { 123L,                   BigInteger.valueOf(123L) },
                { new BigInteger("456"),  new BigInteger("456") },
                { null,                   null }
        };

        for (Object[] c : cases) {
            Object input = c[0];
            BigInteger expected = (BigInteger) c[1];
            BigInteger result = NumberConversions.integerTypeToBigInteger(input, converter);
            assertEquals("Incorrect conversion for input: " + input, expected, result);
        }

        // Ensure the mock Converter was never used
        Mockito.verifyZeroInteractions(converter);
    }
}
