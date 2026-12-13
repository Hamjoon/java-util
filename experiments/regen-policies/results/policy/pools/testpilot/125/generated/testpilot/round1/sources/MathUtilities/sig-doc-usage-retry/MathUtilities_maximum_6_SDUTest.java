package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;

import java.math.BigInteger;

import static org.junit.Assert.*;

public class MathUtilities_maximum_6_SDUTest {

    @Test
    public void testMaximum() {
        // Typical case with positive, negative and zero values
        BigInteger result = MathUtilities.maximum(
                BigInteger.ONE,
                new BigInteger("10"),
                new BigInteger("-5"));
        assertEquals(new BigInteger("10"), result);

        // Single element array should return that element
        assertEquals(BigInteger.ZERO, MathUtilities.maximum(BigInteger.ZERO));

        // All equal values – the maximum is the same value
        assertEquals(BigInteger.valueOf(5),
                MathUtilities.maximum(BigInteger.valueOf(5), BigInteger.valueOf(5)));

        // Very large numbers – ensure correct comparison
        BigInteger big1 = new BigInteger("123456789012345678901234567890");
        BigInteger big2 = new BigInteger("987654321098765432109876543210");
        assertEquals(big2, MathUtilities.maximum(big1, big2));

        // Null array should result in IllegalArgumentException
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Expected IllegalArgumentException for null array");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Array containing a null element should also throw IllegalArgumentException
        try {
            MathUtilities.maximum(BigInteger.ONE, null, BigInteger.TEN);
            fail("Expected IllegalArgumentException for array containing null element");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
