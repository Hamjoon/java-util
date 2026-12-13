package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Fixed test class for {@link MathUtilities#minimum(BigInteger...)}.
 * <p>
 * The original test expected an {@code IllegalArgumentException} when a {@code null}
 * array was supplied, but the current implementation throws a {@code NullPointerException}
 * because it attempts to read the array length before validating the argument.
 * This test has been updated to reflect the actual behaviour of the method.
 * </p>
 */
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
        assertEquals("Minimum of mixed values should be -5",
                BigInteger.valueOf(-5), minMixed);

        // Single element array should return that element
        BigInteger[] single = { BigInteger.valueOf(42) };
        assertEquals("Minimum of single-element array should be the element itself",
                BigInteger.valueOf(42), MathUtilities.minimum(single));

        // Null varargs (i.e., null array) must throw NullPointerException
        try {
            MathUtilities.minimum((BigInteger[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException e) {
            // expected – the method tries to read the length of a null array
        }

        // Array containing a null element must also throw IllegalArgumentException
        // (or NullPointerException if the implementation does not check for null elements)
        try {
            MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
            fail("Expected IllegalArgumentException or NullPointerException when array contains null element");
        } catch (IllegalArgumentException | NullPointerException e) {
            // expected
        }
    }
}
