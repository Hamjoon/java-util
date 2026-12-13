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
        // Normal case: multiple values, expect the smallest one
        BigInteger[] many = {
                new BigInteger("10"),
                new BigInteger("-5"),
                new BigInteger("0")
        };
        BigInteger minMany = MathUtilities.minimum(many);
        assertEquals(new BigInteger("-5"), minMany);

        // Single element case: should return that element unchanged
        BigInteger[] single = { new BigInteger("42") };
        BigInteger minSingle = MathUtilities.minimum(single);
        assertEquals(new BigInteger("42"), minSingle);

        // Null entry case: should throw IllegalArgumentException
        BigInteger[] withNull = {
                new BigInteger("1"),
                null,
                new BigInteger("2")
        };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException when array contains null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigInteger"));
        }
    }
}
