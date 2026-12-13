package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class MathUtilities_maximum_6_SBDUTest {

    @Test
    public void testMaximum() {
        // Multiple values – should return the greatest element
        BigInteger[] many = {
                BigInteger.valueOf(5),
                BigInteger.TEN,
                BigInteger.valueOf(3)
        };
        assertEquals(BigInteger.TEN, MathUtilities.maximum(many));

        // Single value – should return that element unchanged
        BigInteger[] single = {BigInteger.valueOf(42)};
        assertEquals(BigInteger.valueOf(42), MathUtilities.maximum(single));

        // Null entry – should throw IllegalArgumentException with the expected message
        BigInteger[] withNull = {BigInteger.ONE, null, BigInteger.TEN};
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException for null entry");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to maximum()", e.getMessage());
        }

        // Empty array – the implementation accesses values[0] and thus throws
        // ArrayIndexOutOfBoundsException; we verify that this exception is thrown.
        BigInteger[] empty = new BigInteger[0];
        try {
            MathUtilities.maximum(empty);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception – test passes
        }
    }
}
