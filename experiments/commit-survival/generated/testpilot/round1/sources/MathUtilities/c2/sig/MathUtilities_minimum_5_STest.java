package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#minimum(BigInteger...)}.
 */
public class MathUtilities_minimum_5_STest {

    @Test
    public void testMinimum() {
        // Normal case with mixed positive, negative and zero values
        BigInteger[] mixed = {
                new BigInteger("12345678901234567890"),
                BigInteger.ZERO,
                new BigInteger("-999999999999999999"),
                new BigInteger("42")
        };
        assertEquals(new BigInteger("-999999999999999999"), MathUtilities.minimum(mixed));

        // Single element array – should return that element unchanged
        BigInteger[] single = { new BigInteger("42") };
        assertSame(single[0], MathUtilities.minimum(single));

        // Array with duplicate minimum values – should still return the minimum value
        BigInteger[] duplicates = {
                new BigInteger("5"),
                new BigInteger("5"),
                new BigInteger("10")
        };
        assertEquals(new BigInteger("5"), MathUtilities.minimum(duplicates));

        // Empty array – the contract of the method is to throw IllegalArgumentException
        try {
            MathUtilities.minimum(new BigInteger[0]);
            fail("Expected IllegalArgumentException for empty input");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Null array – should throw NullPointerException
        try {
            MathUtilities.minimum((BigInteger[]) null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
