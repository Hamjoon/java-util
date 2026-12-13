package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#minimum(BigInteger...)}.
 */
public class MathUtilities_minimum_5_SUTest {

    @Test
    public void testMinimum() {
        // Normal case: mixed positive, negative and zero values
        BigInteger[] values = new BigInteger[] {
                BigInteger.valueOf(10),
                BigInteger.valueOf(-5),
                BigInteger.ZERO,
                BigInteger.valueOf(3)
        };
        BigInteger min = MathUtilities.minimum(values);
        assertEquals("The minimum value should be -5", BigInteger.valueOf(-5), min);

        // Edge case: single element array returns that element
        BigInteger single = BigInteger.valueOf(42);
        assertEquals("Single element array should return the element itself",
                single, MathUtilities.minimum(single));

        // IllegalArgumentException should be thrown for a null argument
        try {
            MathUtilities.minimum((BigInteger) null);
            fail("Expected IllegalArgumentException when passing null to minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }

        // IllegalArgumentException should also be thrown when the var‑args array contains a null element
        try {
            MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
            fail("Expected IllegalArgumentException when array contains null");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
