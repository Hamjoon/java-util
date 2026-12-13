package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MathUtilities_maximum_6_SBTest {

    @Test
    public void testMaximum() {
        // Test with multiple values – should return the greatest one.
        BigInteger[] many = {
                new BigInteger("-10"),
                new BigInteger("0"),
                new BigInteger("12345678901234567890"),
                new BigInteger("42")
        };
        BigInteger result = MathUtilities.maximum(many);
        assertEquals(new BigInteger("12345678901234567890"), result);

        // Test with a single non‑null value – should return that value unchanged.
        BigInteger single = new BigInteger("999");
        assertEquals(single, MathUtilities.maximum(single));

        // Test that a null entry in the array causes IllegalArgumentException.
        try {
            MathUtilities.maximum(new BigInteger[]{BigInteger.ONE, null, BigInteger.TEN});
            fail("Expected IllegalArgumentException for null entry in array");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null BigInteger entry"));
        }

        // Test that a single null argument also causes IllegalArgumentException.
        try {
            MathUtilities.maximum((BigInteger) null);
            fail("Expected IllegalArgumentException for single null argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null BigInteger entry"));
        }
    }
}
