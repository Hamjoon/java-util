package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#minimum(BigInteger...)}.
 */
public class MathUtilities_minimum_5_SDTest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        BigInteger[] mixed = {
                new BigInteger("10"),
                new BigInteger("-5"),
                BigInteger.ZERO,
                new BigInteger("3")
        };
        assertEquals("Minimum of mixed values should be -5", new BigInteger("-5"),
                MathUtilities.minimum(mixed));

        // Single element array – should return that element
        BigInteger[] single = { new BigInteger("42") };
        assertEquals("Minimum of single-element array should be the element itself",
                new BigInteger("42"), MathUtilities.minimum(single));

        // All equal values – should return that value
        BigInteger[] equal = {
                new BigInteger("7"),
                new BigInteger("7"),
                new BigInteger("7")
        };
        assertEquals("Minimum of all-equal values should be the repeated value",
                new BigInteger("7"), MathUtilities.minimum(equal));
    }
}
