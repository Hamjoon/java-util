package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SBTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive numbers
        double[] mixed = {5.2, 3.1, 7.8, 2.0};
        assertEquals(2.0, MathUtilities.minimum(mixed), 0.0);

        // Array containing negative numbers
        double[] negatives = {-1.5, -3.2, 0.0, 2.5};
        assertEquals(-3.2, MathUtilities.minimum(negatives), 0.0);

        // Single‑element array – the element itself is the minimum
        double[] single = {42.0};
        assertEquals(42.0, MathUtilities.minimum(single), 0.0);

        // Duplicate minimum values – should still return the correct minimum
        double[] duplicates = {4.0, 2.0, 2.0, 5.0};
        assertEquals(2.0, MathUtilities.minimum(duplicates), 0.0);

        // Null argument should result in a NullPointerException
        try {
            MathUtilities.minimum((double[]) null); // cast to resolve overload ambiguity
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
