package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values, expect the smallest one
        BigInteger[] many = {
                new BigInteger("10"),
                new BigInteger("-5"),
                new BigInteger("3")
        };
        assertEquals(new BigInteger("-5"), MathUtilities.minimum(many));

        // Single non‑null element should be returned unchanged
        BigInteger[] single = { new BigInteger("42") };
        assertEquals(new BigInteger("42"), MathUtilities.minimum(single));

        // Null entry among values must cause IllegalArgumentException
        BigInteger[] withNull = {
                new BigInteger("1"),
                null,
                new BigInteger("2")
        };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException for null entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigInteger"));
        }

        // Single null element must also cause IllegalArgumentException
        BigInteger[] singleNull = { null };
        try {
            MathUtilities.minimum(singleNull);
            fail("Expected IllegalArgumentException for single null entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigInteger"));
        }
    }
}
