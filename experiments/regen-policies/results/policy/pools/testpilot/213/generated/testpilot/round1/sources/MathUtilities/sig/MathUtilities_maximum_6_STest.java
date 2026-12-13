package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#maximum(BigInteger...)}.
 */
public class MathUtilities_maximum_6_STest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive, negative and large values
        BigInteger[] mixed = {
                new BigInteger("-10"),
                BigInteger.ZERO,
                new BigInteger("12345678901234567890"),
                new BigInteger("5")
        };
        BigInteger maxMixed = MathUtilities.maximum(mixed);
        assertEquals(new BigInteger("12345678901234567890"), maxMixed);

        // Single‑element array should return that element
        BigInteger[] single = { BigInteger.TEN };
        BigInteger maxSingle = MathUtilities.maximum(single);
        assertEquals(BigInteger.TEN, maxSingle);

        // Null array should throw NullPointerException (as per typical contract)
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
