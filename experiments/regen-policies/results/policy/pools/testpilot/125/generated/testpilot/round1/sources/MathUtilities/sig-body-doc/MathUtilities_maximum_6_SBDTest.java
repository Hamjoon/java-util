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
        // Single element array – should return the element itself
        BigInteger single = new BigInteger("42");
        assertEquals("Maximum of a single-element array should be the element itself",
                     single,
                     MathUtilities.maximum(single));

        // Multiple elements – mixed positive, negative and large numbers
        BigInteger[] many = {
                new BigInteger("-5"),
                new BigInteger("0"),
                new BigInteger("12345678901234567890"),
                new BigInteger("999"),
                new BigInteger("-999")
        };
        assertEquals("Maximum should be the largest value in the array",
                     new BigInteger("12345678901234567890"),
                     MathUtilities.maximum(many));

        // Array containing a null entry – should throw IllegalArgumentException
        try {
            MathUtilities.maximum(new BigInteger("1"), null, new BigInteger("2"));
            fail("Expected IllegalArgumentException when a null BigInteger is passed");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should mention null BigInteger",
                       e.getMessage(),
                       Matchers.containsString("null BigInteger"));
        }
    }
}
