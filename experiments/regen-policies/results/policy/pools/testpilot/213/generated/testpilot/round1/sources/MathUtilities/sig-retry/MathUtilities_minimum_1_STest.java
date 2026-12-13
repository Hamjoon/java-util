package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.MathUtilities
// public static long minimum(long... values)
public class MathUtilities_minimum_1_STest {

    @Test
    public void testMinimum() {
        // Typical unsorted array containing positive, zero and negative numbers
        long[] mixed = {5L, 2L, 9L, -3L, 2L};
        assertEquals(-3L, MathUtilities.minimum(mixed));

        // Single element array – the element itself is the minimum
        assertEquals(42L, MathUtilities.minimum(42L));

        // All elements equal – any element is the minimum
        assertEquals(7L, MathUtilities.minimum(7L, 7L, 7L));

        // Extreme values – Long.MIN_VALUE should be returned
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(Long.MAX_VALUE, Long.MIN_VALUE, 0L));

        // Empty array – the method throws an exception (ArrayIndexOutOfBoundsException in current implementation)
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected an exception for empty input");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected path – test passes
        }
    }
}
