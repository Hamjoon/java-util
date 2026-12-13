package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SUTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values, mixed signs
        BigInteger[] mixed = {
                BigInteger.valueOf(10),
                BigInteger.valueOf(-5),
                BigInteger.ZERO,
                BigInteger.valueOf(3)
        };
        BigInteger minMixed = MathUtilities.minimum(mixed);
        assertEquals("Minimum of mixed values should be -5", BigInteger.valueOf(-5), minMixed);

        // Single element array should return that element
        BigInteger[] single = { BigInteger.valueOf(42) };
        assertEquals("Minimum of single-element array should be the element itself",
                BigInteger.valueOf(42), MathUtilities.minimum(single));

        // Null varargs (i.e., null array) must throw IllegalArgumentException
        try {
            MathUtilities.minimum((BigInteger[]) null);
            fail("Expected IllegalArgumentException when passing null array");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Array containing a null element must also throw IllegalArgumentException
        try {
            MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
            fail("Expected IllegalArgumentException when array contains null element");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
