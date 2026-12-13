package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SBDUTest {

    @Test
    public void testMaximum() {
        // Normal case: multiple values
        BigInteger[] many = {
                BigInteger.valueOf(5),
                BigInteger.TEN,
                BigInteger.valueOf(3)
        };
        assertEquals("Maximum of {5,10,3} should be 10",
                BigInteger.TEN, MathUtilities.maximum(many));

        // Single element case
        BigInteger[] single = { BigInteger.valueOf(7) };
        assertEquals("Maximum of single-element array should be that element",
                BigInteger.valueOf(7), MathUtilities.maximum(single));

        // Null entry should cause IllegalArgumentException
        BigInteger[] withNull = { BigInteger.ONE, null, BigInteger.TEN };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null BigInteger is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("null BigInteger"));
        }
    }
}
