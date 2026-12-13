package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SDTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        double[] mixed = { -2.5, 0.0, 3.14, 2.718 };
        double resultMixed = MathUtilities.maximum(mixed);
        assertEquals("Maximum of mixed values should be 3.14", 3.14, resultMixed, 1e-9);

        // Single element array
        double[] single = { 42.0 };
        double resultSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of single‑element array should be the element itself", 42.0, resultSingle, 0.0);

        // Empty array – the implementation is expected to return NEGATIVE_INFINITY
        double[] empty = {};
        double resultEmpty = MathUtilities.maximum(empty);
        assertEquals("Maximum of empty array should be NEGATIVE_INFINITY", Double.NEGATIVE_INFINITY, resultEmpty, 0.0);

        // Null argument – should throw NullPointerException
        try {
            MathUtilities.maximum((double[]) null); // cast to resolve overload ambiguity
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
