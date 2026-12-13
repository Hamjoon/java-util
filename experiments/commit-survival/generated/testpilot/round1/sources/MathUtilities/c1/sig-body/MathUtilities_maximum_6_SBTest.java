package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SBTest {

    @Test
    public void testMaximum() {
        // Normal case: multiple values
        BigInteger[] many = {
                new BigInteger("-10"),
                new BigInteger("0"),
                new BigInteger("42"),
                new BigInteger("7")
        };
        BigInteger expected = new BigInteger("42");
        assertEquals("Maximum of multiple values should be the greatest element",
                expected, MathUtilities.maximum(many));

        // Single element case
        BigInteger single = new BigInteger("12345678901234567890");
        assertSame("Maximum of a single-element array should return the same instance",
                single, MathUtilities.maximum(single));

        // Null entry in array should throw IllegalArgumentException
        try {
            MathUtilities.maximum(new BigInteger[]{new BigInteger("1"), null, new BigInteger("2")});
            fail("Expected IllegalArgumentException for null entry in array");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null BigInteger entry"));
        }

        // Single null element should also throw IllegalArgumentException
        try {
            MathUtilities.maximum((BigInteger) null);
            fail("Expected IllegalArgumentException for single null argument");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null BigInteger entry"));
        }
    }
}
