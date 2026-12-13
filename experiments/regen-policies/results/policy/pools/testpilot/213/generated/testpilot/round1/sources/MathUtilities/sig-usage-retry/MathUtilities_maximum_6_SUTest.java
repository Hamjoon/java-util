package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SUTest {

    @Test
    public void testMaximum() {
        // Typical case: multiple values
        BigInteger[] many = {
                BigInteger.ONE,
                new BigInteger("100"),
                BigInteger.TEN,
                new BigInteger("-50")
        };
        assertEquals(new BigInteger("100"), MathUtilities.maximum(many));

        // Single element array should return that element
        BigInteger[] single = { new BigInteger("-5") };
        assertEquals(new BigInteger("-5"), MathUtilities.maximum(single));

        // Null array – expect an IllegalArgumentException or NullPointerException
        try {
            MathUtilities.maximum((BigInteger[]) null);
            fail("Expected an exception for null array");
        } catch (Exception e) {
            // Accept either IllegalArgumentException or NullPointerException as a sign of defensive handling
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }

        // Empty array – the current implementation throws ArrayIndexOutOfBoundsException,
        // but we also accept IllegalArgumentException if the implementation changes.
        try {
            MathUtilities.maximum(new BigInteger[0]);
            fail("Expected an exception for empty array");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException ||
                       e instanceof ArrayIndexOutOfBoundsException);
        }
    }
}
