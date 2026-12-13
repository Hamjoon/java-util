package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_STest {

    @Test
    public void testMaximum() {
        // Typical case with mixed values, including duplicates
        long[] mixed = {5L, 3L, 9L, -2L, 9L};
        assertEquals("Maximum of mixed array should be 9", 9L, MathUtilities.maximum(mixed));

        // Single‑element array
        long[] single = {42L};
        assertEquals("Maximum of single‑element array should be the element itself", 42L, MathUtilities.maximum(single));

        // All negative values
        long[] allNegative = {-5L, -10L, -1L, -7L};
        assertEquals("Maximum of all‑negative array should be the least negative value", -1L, MathUtilities.maximum(allNegative));

        // Contains zero and negative values
        long[] zeroAndNegatives = {-3L, 0L, -1L};
        assertEquals("Maximum when zero is present should be zero", 0L, MathUtilities.maximum(zeroAndNegatives));

        // Includes Long.MAX_VALUE
        long[] withMax = {Long.MAX_VALUE, 0L, -100L};
        assertEquals("Maximum should correctly handle Long.MAX_VALUE", Long.MAX_VALUE, MathUtilities.maximum(withMax));
    }
}
