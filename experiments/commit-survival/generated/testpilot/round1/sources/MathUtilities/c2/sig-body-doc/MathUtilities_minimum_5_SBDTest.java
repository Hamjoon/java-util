package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBDTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values, expect the smallest one.
        BigInteger[] mixed = {
                new BigInteger("10"),
                new BigInteger("-5"),
                new BigInteger("0")
        };
        BigInteger result = MathUtilities.minimum(mixed);
        assertEquals(new BigInteger("-5"), result);

        // Single element case: should return the element itself.
        BigInteger single = new BigInteger("42");
        assertEquals(single, MathUtilities.minimum(single));

        // Null entry case: should throw IllegalArgumentException.
        try {
            MathUtilities.minimum(new BigInteger("1"), null, new BigInteger("2"));
            fail("Expected IllegalArgumentException when a null BigInteger is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigInteger"));
        }
    }
}
