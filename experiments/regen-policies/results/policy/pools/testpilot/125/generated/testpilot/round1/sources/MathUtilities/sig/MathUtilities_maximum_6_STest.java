package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_STest {

    @Test
    public void testMaximum() {
        // Normal case with mixed positive, negative and large numbers
        BigInteger[] mixed = {
                new BigInteger("-10"),
                BigInteger.ZERO,
                new BigInteger("12345678901234567890"),
                new BigInteger("42")
        };
        BigInteger maxMixed = MathUtilities.maximum(mixed);
        assertEquals(new BigInteger("12345678901234567890"), maxMixed);

        // Single‑element array should return that element
        assertEquals(BigInteger.TEN, MathUtilities.maximum(new BigInteger[]{BigInteger.TEN}));

        // Null argument – the implementation is expected to return null rather than throw
        assertNull(MathUtilities.maximum((BigInteger[]) null));

        // Empty array – also expected to return null
        assertNull(MathUtilities.maximum(new BigInteger[]{}));

        // Array containing a null element – should raise NPE (the contract of the method does not allow nulls)
        try {
            MathUtilities.maximum(new BigInteger[]{null, BigInteger.ONE});
            fail("Expected NullPointerException when array contains null element");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
