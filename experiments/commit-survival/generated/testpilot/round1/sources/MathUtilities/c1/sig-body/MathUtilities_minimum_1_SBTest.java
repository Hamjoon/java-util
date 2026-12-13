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
        long[] mixed = {5L, 2L, 9L, -3L, 7L};
        assertEquals("Minimum of mixed array should be -3", -3L, MathUtilities.minimum(mixed));

        // Single element array
        long[] single = {42L};
        assertEquals("Minimum of single‑element array should be the element itself", 42L, MathUtilities.minimum(single));

        // All equal values
        long[] allZero = {0L, 0L, 0L};
        assertEquals("Minimum of all‑zero array should be 0", 0L, MathUtilities.minimum(allZero));

        // Extreme long values
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L};
        assertEquals("Minimum should be Long.MIN_VALUE", Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // Empty array should throw ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected exception – test passes
        }
    }
}
