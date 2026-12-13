package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SBTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive, zero and negative numbers
        long[] mixed = {5L, 2L, 9L, -3L, 0L};
        assertEquals(-3L, MathUtilities.minimum(mixed));

        // Single‑element array – the element itself is the minimum
        long[] single = {42L};
        assertEquals(42L, MathUtilities.minimum(single));

        // Array containing extreme long values
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L};
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // Empty array – the implementation accesses values[0] and should throw
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
