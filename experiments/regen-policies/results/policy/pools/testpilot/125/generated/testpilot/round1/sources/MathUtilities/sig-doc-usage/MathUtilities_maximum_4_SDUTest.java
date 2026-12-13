package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SDUTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        double[] mixed = { -5.2, 0.0, 3.14, 2.71, 10.0 };
        double maxMixed = MathUtilities.maximum(mixed);
        assertEquals(10.0, maxMixed, 0.0);

        // All values are the same
        double[] duplicates = { 5.0, 5.0, 5.0 };
        double maxDup = MathUtilities.maximum(duplicates);
        assertEquals(5.0, maxDup, 0.0);

        // Single‑element array
        double[] single = { -42.0 };
        double maxSingle = MathUtilities.maximum(single);
        assertEquals(-42.0, maxSingle, 0.0);
    }
}
