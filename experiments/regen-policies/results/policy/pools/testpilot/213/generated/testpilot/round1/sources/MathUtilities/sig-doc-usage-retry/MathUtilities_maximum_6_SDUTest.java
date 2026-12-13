package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#maximum(BigInteger...)}.
 */
public class MathUtilities_maximum_6_SDUTest {

    @Test
    public void testMaximum() {
        // Typical case with positive, negative and zero values
        BigInteger[] mixed = {
                BigInteger.ONE,
                new BigInteger("10"),
                new BigInteger("-5"),
                BigInteger.ZERO
        };
        assertEquals(new BigInteger("10"), MathUtilities.maximum(mixed));

        // Single element array should return that element
        assertEquals(BigInteger.ZERO, MathUtilities.maximum(new BigInteger[]{BigInteger.ZERO}));

        // All equal values – the result should be that value
        BigInteger[] equal = {
                new BigInteger("7"),
                new BigInteger("7"),
                new BigInteger("7")
        };
        assertEquals(new BigInteger("7"), MathUtilities.maximum(equal));

        // Null array should result in an IllegalArgumentException (as per current implementation)
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Expected IllegalArgumentException for null array");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Array containing a null element should also throw IllegalArgumentException
        try {
            MathUtilities.maximum(new BigInteger[]{BigInteger.ONE, null});
            fail("Expected IllegalArgumentException for array containing null element");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
