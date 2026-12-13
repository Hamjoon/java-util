package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_1_SBDTest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        long[] mixed = {5L, 3L, 9L, -2L, 7L};
        assertEquals(-2L, MathUtilities.minimum(mixed));

        // Single‑element array
        long[] single = {42L};
        assertEquals(42L, MathUtilities.minimum(single));

        // All elements equal
        long[] equal = {10L, 10L, 10L};
        assertEquals(10L, MathUtilities.minimum(equal));

        // Extreme long values
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L};
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // Empty array should trigger an ArrayIndexOutOfBoundsException
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
