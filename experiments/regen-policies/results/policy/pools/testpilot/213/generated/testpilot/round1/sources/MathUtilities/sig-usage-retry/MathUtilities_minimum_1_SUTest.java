package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SUTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive, negative and duplicate values
        long[] mixed = {5L, -3L, 9L, -3L, 0L};
        assertEquals("Minimum of mixed array should be -3", -3L, MathUtilities.minimum(mixed));

        // Single‑element array should return that element
        assertEquals("Minimum of single‑element array should be the element itself",
                42L, MathUtilities.minimum(new long[]{42L}));

        // Null array – the implementation is expected to reject this with an IllegalArgumentException or NPE
        try {
            MathUtilities.minimum((long[]) null);
            fail("Expected IllegalArgumentException or NullPointerException when passing null array");
        } catch (IllegalArgumentException | NullPointerException ignored) {
            // Expected path – either IllegalArgumentException or NullPointerException is acceptable
        }

        // Empty array – implementation throws IllegalArgumentException or ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new long[]{});
            fail("Expected IllegalArgumentException or ArrayIndexOutOfBoundsException when passing an empty array");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException ignored) {
            // Expected exception
        }
    }
}
