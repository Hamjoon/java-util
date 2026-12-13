package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link NumberConversions#integerTypeToBigInteger(Object, Converter)}.
 */
public class NumberConversions_integerTypeToBigInteger_16_SBTest {

    @Test
    public void testIntegerTypeToBigInteger() {
        // Values covering the supported integer types
        Object[] inputs = new Object[] {
                (byte) 7,
                (short) 12345,
                0,
                -42,
                9876543210L,
                BigInteger.valueOf(-9999999999L)
        };

        // Expected BigInteger results
        BigInteger[] expected = new BigInteger[] {
                BigInteger.valueOf(7L),
                BigInteger.valueOf(12345L),
                BigInteger.ZERO,
                BigInteger.valueOf(-42L),
                BigInteger.valueOf(9876543210L),
                BigInteger.valueOf(-9999999999L)
        };

        // A mock Converter that will fail the test if its methods are invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new AssertionError("Converter should not be used for integer types"))
               .when(mockConverter).convert(Mockito.any(), Mockito.any());

        for (int i = 0; i < inputs.length; i++) {
            BigInteger result = NumberConversions.integerTypeToBigInteger(inputs[i], mockConverter);
            assertEquals("Failed for input: " + inputs[i], expected[i], result);
        }
    }
}
