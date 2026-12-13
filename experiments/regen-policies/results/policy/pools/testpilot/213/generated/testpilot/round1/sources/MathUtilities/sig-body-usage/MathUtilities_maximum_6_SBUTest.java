package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SBUTest {

    @Test
    public void testMaximum() {
        // Normal case with several values
        BigInteger[] many = new BigInteger[] { BigInteger.ONE, new BigInteger("5"), BigInteger.TEN };
        assertEquals(BigInteger.TEN, MathUtilities.maximum(many));

        // Single‑element array should return that element
        BigInteger[] single = new BigInteger[] { new BigInteger("42") };
        assertEquals(new BigInteger("42"), MathUtilities.maximum(single));

        // Null entry must cause IllegalArgumentException with the expected message
        BigInteger[] withNull = new BigInteger[] { BigInteger.ONE, null, BigInteger.TEN };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException for null entry");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to maximum()", e.getMessage());
        }

        // Empty array triggers an ArrayIndexOutOfBoundsException (values[0] is accessed)
        BigInteger[] empty = new BigInteger[0];
        try {
            MathUtilities.maximum(empty);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected – no further validation needed
        }
    }
}
