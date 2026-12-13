package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_maximum_2_SBTest {

    @Test
    public void testMaximum() {
        // Typical case – max in the middle
        long[] mixed = {1L, 5L, 3L, 9L, 2L};
        assertEquals(9L, MathUtilities.maximum(mixed));

        // All negative values – max is the least negative
        long[] negatives = {-10L, -3L, -7L, -1L};
        assertEquals(-1L, MathUtilities.maximum(negatives));

        // Single‑element array – should return that element
        long[] single = {42L};
        assertEquals(42L, MathUtilities.maximum(single));

        // Max at the start of the array
        long[] maxFirst = {100L, 20L, 30L};
        assertEquals(100L, MathUtilities.maximum(maxFirst));

        // Max at the end of the array
        long[] maxLast = {5L, 10L, 15L};
        assertEquals(15L, MathUtilities.maximum(maxLast));

        // Empty array – should throw ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
