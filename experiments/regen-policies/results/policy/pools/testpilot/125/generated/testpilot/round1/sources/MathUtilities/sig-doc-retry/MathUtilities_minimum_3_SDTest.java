package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SDTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive and negative numbers, including duplicates
        double[] mixed = {5.2, -3.1, 0.0, 7.8, -3.1};
        double minMixed = MathUtilities.minimum(mixed);
        assertEquals(-3.1, minMixed, 1e-9);

        // Single‑element array – the element itself is the minimum
        double[] single = {42.0};
        double minSingle = MathUtilities.minimum(single);
        assertEquals(42.0, minSingle, 0.0);

        // Array containing NaN – the contract of MathUtilities.minimum is to return NaN
        double[] withNaN = {Double.NaN, 1.0, -2.0};
        double minWithNaN = MathUtilities.minimum(withNaN);
        assertTrue("Result should be NaN when any element is NaN", Double.isNaN(minWithNaN));

        // Empty array – should throw an exception (the current implementation throws
        // ArrayIndexOutOfBoundsException, but we accept either that or IllegalArgumentException)
        try {
            MathUtilities.minimum(new double[]{});
            fail("Expected an exception for empty array");
        } catch (Exception e) {
            // Accept either IllegalArgumentException or ArrayIndexOutOfBoundsException
            assertTrue("Unexpected exception type: " + e.getClass(),
                    e instanceof IllegalArgumentException || e instanceof ArrayIndexOutOfBoundsException);
        }
    }
}
