package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SDTest {

    @Test
    public void testMinimum() {
        // Arrange: create an array with a mixture of positive, negative and zero values,
        // including duplicate minimum values to ensure the method correctly identifies the smallest.
        BigInteger[] values = new BigInteger[] {
                new BigInteger("42"),
                new BigInteger("-17"),
                BigInteger.ZERO,
                new BigInteger("-17"),
                new BigInteger("100")
        };

        // Act: invoke the method under test.
        BigInteger result = MathUtilities.minimum(values);

        // Assert: the minimum should be -17.
        assertEquals(new BigInteger("-17"), result);

        // Additional sanity checks within the same test method.
        // Single‑element array should return that element.
        assertEquals(BigInteger.ONE, MathUtilities.minimum(new BigInteger[] { BigInteger.ONE }));

        // All equal elements should return that element.
        BigInteger[] allEqual = new BigInteger[] {
                new BigInteger("5"),
                new BigInteger("5"),
                new BigInteger("5")
        };
        assertEquals(new BigInteger("5"), MathUtilities.minimum(allEqual));
    }
}
