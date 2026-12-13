package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link NumberConversions#integerTypeToBigInteger(Object, Converter)}.
 */
public class NumberConversions_integerTypeToBigInteger_16_SBTest {

    @Test
    public void testIntegerTypeToBigInteger() {
        // Prepare a set of integer-like inputs and their expected BigInteger results.
        Object[] inputs = {
                Byte.valueOf((byte) 5),
                Short.valueOf((short) -7),
                Integer.valueOf(12345),
                Long.valueOf(-9876543210L)
        };

        BigInteger[] expected = {
                BigInteger.valueOf(5L),
                BigInteger.valueOf(-7L),
                BigInteger.valueOf(12345L),
                BigInteger.valueOf(-9876543210L)
        };

        // Verify that each input is correctly converted to a BigInteger.
        for (int i = 0; i < inputs.length; i++) {
            BigInteger actual = NumberConversions.integerTypeToBigInteger(inputs[i], null);
            assertEquals("Conversion failed for input: " + inputs[i], expected[i], actual);
        }
    }
}
