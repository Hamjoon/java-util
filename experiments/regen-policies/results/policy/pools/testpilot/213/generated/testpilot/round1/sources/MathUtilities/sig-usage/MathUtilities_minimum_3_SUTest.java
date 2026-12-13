package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_3_SUTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values, mixed signs
        double[] mixed = {5.0, -1.2, 3.3, 0.0, 2.2};
        double minMixed = MathUtilities.minimum(mixed);
        assertEquals("Minimum of mixed array should be -1.2", -1.2, minMixed, 0.0);

        // Single‑element array should return that element
        double[] single = {42.0};
        double minSingle = MathUtilities.minimum(single);
        assertEquals("Minimum of single‑element array should be the element itself", 42.0, minSingle, 0.0);

        // Empty array should trigger an IllegalArgumentException (as per typical contract)
        try {
            MathUtilities.minimum(new double[0]);
            fail("Expected IllegalArgumentException for empty array");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
