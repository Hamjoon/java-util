package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_1_SBTest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        long[] mixedValues = {5L, 2L, 9L, -3L, 0L};
        assertEquals("Minimum of mixed values should be -3", -3L, MathUtilities.minimum(mixedValues));

        // Single element array
        long[] single = {42L};
        assertEquals("Minimum of single-element array should be the element itself", 42L, MathUtilities.minimum(single));

        // All equal values
        long[] allEqual = {7L, 7L, 7L};
        assertEquals("Minimum when all elements are equal should be that value", 7L, MathUtilities.minimum(allEqual));

        // Extreme long values
        long[] extreme = {Long.MAX_VALUE, Long.MIN_VALUE, 0L, 123L};
        assertEquals("Minimum with extreme values should be Long.MIN_VALUE", Long.MIN_VALUE, MathUtilities.minimum(extreme));

        // Empty array should throw ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
