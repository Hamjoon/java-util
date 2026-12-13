package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBDTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values, expect the smallest
        BigInteger[] normal = {
                new BigInteger("10"),
                new BigInteger("5"),
                new BigInteger("20")
        };
        BigInteger result = MathUtilities.minimum(normal);
        assertEquals("Minimum of [10,5,20] should be 5", new BigInteger("5"), result);

        // Single element case: should return that element unchanged
        BigInteger[] single = { new BigInteger("42") };
        result = MathUtilities.minimum(single);
        assertEquals("Minimum of single-element array should be the element itself", new BigInteger("42"), result);

        // Null entry case: should throw IllegalArgumentException
        BigInteger[] withNull = {
                new BigInteger("1"),
                null,
                new BigInteger("10")
        };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException when array contains null");
        } catch (IllegalArgumentException e) {
            // Expected exception – verify message contains hint about null entry
            assertTrue(e.getMessage().contains("null BigInteger"));
        }
    }
}
