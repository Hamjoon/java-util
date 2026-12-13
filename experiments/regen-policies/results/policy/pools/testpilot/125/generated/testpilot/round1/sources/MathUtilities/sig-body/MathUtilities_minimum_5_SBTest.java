package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values, mixed signs
        BigInteger[] mixed = {
                new BigInteger("5"),
                new BigInteger("2"),
                new BigInteger("9"),
                new BigInteger("-1"),
                BigInteger.ZERO
        };
        assertEquals(new BigInteger("-1"), MathUtilities.minimum(mixed));

        // Single element case
        BigInteger[] single = { new BigInteger("42") };
        assertEquals(new BigInteger("42"), MathUtilities.minimum(single));

        // Null entry in array should throw IllegalArgumentException
        try {
            MathUtilities.minimum(new BigInteger[]{new BigInteger("1"), null, new BigInteger("3")});
            fail("Expected IllegalArgumentException for null array entry");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to minimum()", e.getMessage());
        }

        // Passing a single null (i.e., varargs with one null) should also throw IllegalArgumentException
        try {
            MathUtilities.minimum((BigInteger) null);
            fail("Expected IllegalArgumentException for single null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to minimum()", e.getMessage());
        }
    }
}
