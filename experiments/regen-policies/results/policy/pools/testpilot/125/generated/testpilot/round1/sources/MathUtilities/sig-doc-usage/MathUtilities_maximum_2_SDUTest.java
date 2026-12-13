package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_2_SDUTest {

    @Test
    public void testMaximum() {
        // Mixed positive, zero and negative values
        long[] mixed = {5L, 2L, 9L, -3L, 0L};
        assertEquals("Maximum of mixed array should be 9", 9L, MathUtilities.maximum(mixed));

        // Single‑element array – the element itself is the maximum
        long[] single = {42L};
        assertEquals("Maximum of single‑element array should be the element itself", 42L, MathUtilities.maximum(single));

        // All negative values – the least negative (closest to zero) is the maximum
        long[] allNegative = {-10L, -5L, -20L};
        assertEquals("Maximum of all‑negative array should be -5", -5L, MathUtilities.maximum(allNegative));
    }
}
