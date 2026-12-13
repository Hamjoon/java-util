package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_STest {

    @Test
    public void testMinimum() {
        // Simple positive numbers
        BigInteger[] pos = {new BigInteger("5"), new BigInteger("2"), new BigInteger("9")};
        assertEquals(new BigInteger("2"), MathUtilities.minimum(pos));

        // Negative numbers
        BigInteger[] neg = {new BigInteger("-10"), new BigInteger("-5"), BigInteger.ZERO};
        assertEquals(new BigInteger("-10"), MathUtilities.minimum(neg));

        // Mixed large values
        BigInteger largePos = new BigInteger("123456789012345678901234567890");
        BigInteger largeNeg = new BigInteger("-123456789012345678901234567890");
        BigInteger[] mixed = {BigInteger.ZERO, largePos, largeNeg};
        assertEquals(largeNeg, MathUtilities.minimum(mixed));

        // Single element array
        BigInteger[] single = {new BigInteger("42")};
        assertEquals(new BigInteger("42"), MathUtilities.minimum(single));

        // Null array should throw IllegalArgumentException (as per current implementation)
        try {
            MathUtilities.minimum((BigInteger[]) null);
            fail("Expected IllegalArgumentException when passing null array");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Array containing a null element should also throw IllegalArgumentException
        try {
            MathUtilities.minimum(new BigInteger[]{BigInteger.ONE, null, new BigInteger("2")});
            fail("Expected IllegalArgumentException when array contains null element");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
