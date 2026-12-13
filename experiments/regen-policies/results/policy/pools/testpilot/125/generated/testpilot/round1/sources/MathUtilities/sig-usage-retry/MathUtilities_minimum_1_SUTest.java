package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SUTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed values
        long[] mixed = {5L, -2L, 10L, 0L};
        assertEquals(-2L, MathUtilities.minimum(mixed));

        // Single‑element array should return that element
        assertEquals(42L, MathUtilities.minimum(new long[]{42L}));

        // All equal values – the minimum is that value
        assertEquals(3L, MathUtilities.minimum(new long[]{3L, 3L, 3L}));

        // Null array – expect an IllegalArgumentException or NullPointerException
        try {
            MathUtilities.minimum((long[]) null);
            fail("Expected an exception for null array");
        } catch (IllegalArgumentException | NullPointerException ignored) {
            // Expected path
        }

        // Empty array – implementation throws ArrayIndexOutOfBoundsException (or IllegalArgumentException)
        try {
            MathUtilities.minimum(new long[]{});
            fail("Expected an exception for empty array");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException ignored) {
            // Expected path
        }
    }
}
