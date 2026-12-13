package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_maximum_4_SDTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        double[] mixed = { -2.5, 0.0, 3.14, 2.718 };
        assertEquals("Maximum of mixed array should be 3.14", 3.14, MathUtilities.maximum(mixed), 1e-9);

        // Single element array
        double[] single = { -123.456 };
        assertEquals("Maximum of single‑element array should be the element itself", -123.456, MathUtilities.maximum(single), 1e-9);

        // All negative values
        double[] allNegative = { -10.0, -20.0, -5.0 };
        assertEquals("Maximum of all‑negative array should be the least negative value", -5.0, MathUtilities.maximum(allNegative), 1e-9);
    }
}
