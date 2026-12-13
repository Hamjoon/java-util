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
        // ----- normal case: mixed positive, zero and negative values -----
        BigInteger[] mixed = {
                new BigInteger("-10"),
                BigInteger.ZERO,
                new BigInteger("5"),
                new BigInteger("100")
        };
        BigInteger maxMixed = MathUtilities.maximum(mixed);
        assertEquals(new BigInteger("100"), maxMixed);

        // ----- single element array should return that element unchanged -----
        BigInteger single = new BigInteger("42");
        assertEquals(single, MathUtilities.maximum(new BigInteger[]{single}));

        // ----- null entry must cause IllegalArgumentException -----
        try {
            MathUtilities.maximum(new BigInteger[]{BigInteger.ONE, null, BigInteger.TEN});
            fail("Expected IllegalArgumentException when a null BigInteger is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot passed null BigInteger entry to maximum()"));
        }
    }
}
