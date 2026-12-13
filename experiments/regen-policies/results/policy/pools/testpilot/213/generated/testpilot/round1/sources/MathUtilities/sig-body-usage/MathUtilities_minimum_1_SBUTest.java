package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_1_SBUTest {

    @Test
    public void testMinimum() {
        // Typical case with several positive numbers
        long[] mixed = {5L, 2L, 9L, 1L, 3L};
        assertEquals("Minimum of mixed positive numbers should be 1", 1L, MathUtilities.minimum(mixed));

        // Single element array – should return that element
        long[] single = {42L};
        assertEquals("Minimum of single-element array should be the element itself", 42L, MathUtilities.minimum(single));

        // All negative numbers – the most negative value is the minimum
        long[] negatives = {-10L, -5L, -20L, -1L};
        assertEquals("Minimum of all-negative numbers should be -20", -20L, MathUtilities.minimum(negatives));

        // Mixed extreme values
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L, 123456789L};
        assertEquals("Minimum with Long.MAX_VALUE and Long.MIN_VALUE should be Long.MIN_VALUE",
                Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // Verify that an empty array triggers an exception (ArrayIndexOutOfBoundsException)
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty input array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected path – test passes
            assertThat(e.getMessage(), Matchers.anything());
        }
    }
}
