package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBDUTest {

    @Test
    public void testMinimum() {
        // ----- Normal case: multiple values -----
        BigInteger[] many = {
                BigInteger.valueOf(10),
                BigInteger.valueOf(5),
                BigInteger.valueOf(20),
                BigInteger.valueOf(-3)
        };
        BigInteger expectedMinMany = BigInteger.valueOf(-3);
        assertEquals("Minimum of multiple values should be the smallest element",
                expectedMinMany, MathUtilities.minimum(many));

        // ----- Single element case -----
        BigInteger single = new BigInteger("-12345678901234567890");
        assertEquals("Minimum of a single-element array should return that element",
                single, MathUtilities.minimum(single));

        // ----- Null element should cause IllegalArgumentException -----
        try {
            MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
            fail("Expected IllegalArgumentException when a null BigInteger is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot passed null BigInteger entry to minimum()"));
        }

        // ----- Null array (varargs) results in NullPointerException before method body -----
        try {
            MathUtilities.minimum((BigInteger[]) null);
            fail("Expected NullPointerException when the varargs array itself is null");
        } catch (NullPointerException ignored) {
            // JUnit 4 does not have assertThrows, so we just verify the exception type.
        }
    }
}
