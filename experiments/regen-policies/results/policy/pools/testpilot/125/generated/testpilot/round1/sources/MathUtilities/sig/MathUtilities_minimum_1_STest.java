package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_minimum_1_STest {

    @Test
    public void testMinimum() {
        // Typical array with mixed values
        long[] mixed = {5L, -3L, 10L, 0L, 7L};
        assertEquals("Minimum of mixed array should be -3", -3L, MathUtilities.minimum(mixed));

        // Single element array
        long[] single = {42L};
        assertEquals("Minimum of single‑element array should be the element itself", 42L, MathUtilities.minimum(single));

        // Var‑args invocation (no explicit array)
        assertEquals("Minimum of var‑args should be the smallest value", 1L, MathUtilities.minimum(1L, 2L, 3L, 4L));

        // Array containing extreme long values
        long[] extremes = {Long.MAX_VALUE, Long.MIN_VALUE, 0L, 123L};
        assertEquals("Minimum should be Long.MIN_VALUE when present", Long.MIN_VALUE, MathUtilities.minimum(extremes));

        // All positive values
        long[] positives = {8L, 15L, 3L, 22L};
        assertEquals("Minimum of all positive numbers should be the smallest", 3L, MathUtilities.minimum(positives));

        // All negative values
        long[] negatives = {-5L, -9L, -1L, -100L};
        assertEquals("Minimum of all negative numbers should be the most negative", -100L, MathUtilities.minimum(negatives));
    }
}
