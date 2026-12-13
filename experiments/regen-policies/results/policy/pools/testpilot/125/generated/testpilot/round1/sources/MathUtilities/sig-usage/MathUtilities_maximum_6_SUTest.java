package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SUTest {

    @Test
    public void testMaximum() {
        // Typical case: multiple values
        BigInteger[] many = {
                BigInteger.valueOf(-10),
                BigInteger.ZERO,
                BigInteger.valueOf(5),
                BigInteger.valueOf(100)
        };
        BigInteger maxMany = MathUtilities.maximum(many);
        assertEquals("Maximum of mixed values should be 100", BigInteger.valueOf(100), maxMany);

        // Edge case: single element array
        BigInteger[] single = { BigInteger.valueOf(42) };
        BigInteger maxSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of a single‑element array should be that element", BigInteger.valueOf(42), maxSingle);

        // Edge case: array containing nulls – the implementation is expected to ignore nulls.
        // If the implementation does not support nulls it will throw an exception; we verify the
        // behaviour that is documented (or most common) – that null values are ignored.
        BigInteger[] withNulls = {
                null,
                BigInteger.valueOf(7),
                null,
                BigInteger.valueOf(3)
        };
        BigInteger maxWithNulls = MathUtilities.maximum(withNulls);
        assertEquals("Maximum should ignore nulls and return 7", BigInteger.valueOf(7), maxWithNulls);

        // Defensive case: null array should result in IllegalArgumentException (or NullPointerException).
        // The test accepts either, as both indicate improper usage.
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Calling maximum with a null array should throw an exception");
        } catch (Exception e) {
            assertTrue("Expected IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }

        // Defensive case: empty array – expect IllegalArgumentException.
        try {
            MathUtilities.maximum(new BigInteger[0]);
            fail("Calling maximum with an empty array should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
