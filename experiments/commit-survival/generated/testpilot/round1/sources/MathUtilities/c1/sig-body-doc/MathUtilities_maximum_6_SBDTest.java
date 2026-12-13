package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SBDTest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive and negative values
        BigInteger[] mixed = {
                new BigInteger("5"),
                new BigInteger("10"),
                new BigInteger("-3")
        };
        assertEquals(new BigInteger("10"), MathUtilities.maximum(mixed));

        // Single‑element array should return that element unchanged
        BigInteger[] single = { new BigInteger("42") };
        assertEquals(new BigInteger("42"), MathUtilities.maximum(single));

        // Array containing duplicate maximum values
        BigInteger[] duplicates = {
                new BigInteger("7"),
                new BigInteger("7"),
                new BigInteger("3")
        };
        assertEquals(new BigInteger("7"), MathUtilities.maximum(duplicates));

        // Null entry must cause IllegalArgumentException
        BigInteger[] withNull = {
                new BigInteger("1"),
                null,
                new BigInteger("2")
        };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null BigInteger is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigInteger"));
        }
    }
}
