package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SBUTest {

    @Test
    public void testMaximum() {
        // Typical case with increasing values
        assertEquals(3L, MathUtilities.maximum(1L, 2L, 3L));

        // Include negative numbers
        assertEquals(5L, MathUtilities.maximum(-10L, 5L, 0L));

        // Single element array should return that element
        assertEquals(42L, MathUtilities.maximum(42L));

        // All duplicate values – result should be that value
        assertEquals(7L, MathUtilities.maximum(7L, 7L, 7L));

        // Mix of extreme long values
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(Long.MIN_VALUE, Long.MAX_VALUE, 0L));

        // Empty array should throw ArrayIndexOutOfBoundsException (as per implementation)
        try {
            MathUtilities.maximum(new long[]{});
            fail("Expected ArrayIndexOutOfBoundsException for empty input");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
