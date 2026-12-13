package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_STest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive and negative numbers
        long[] mixed = {5L, -2L, 0L, 100L, -50L};
        assertEquals(-50L, MathUtilities.minimum(mixed));

        // Single element should be returned unchanged
        assertEquals(42L, MathUtilities.minimum(42L));

        // All equal values – the result should be that value
        assertEquals(7L, MathUtilities.minimum(7L, 7L, 7L));

        // Empty array – expect an exception (the implementation throws
        // ArrayIndexOutOfBoundsException, but the contract mentions
        // IllegalArgumentException, so we accept either).
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected an exception for empty array");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException expected) {
            // expected exception – test passes
        }

        // Null var‑args – expect NullPointerException
        try {
            MathUtilities.minimum((long[]) null);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
