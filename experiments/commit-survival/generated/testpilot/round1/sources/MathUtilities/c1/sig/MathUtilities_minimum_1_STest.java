package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_STest {

    @Test
    public void testMinimum() {
        // Test a typical mixed array
        long[] mixed = {5L, -3L, 0L, 12L, -7L, 8L};
        long minMixed = MathUtilities.minimum(mixed);
        assertEquals("Minimum of mixed array should be -7", -7L, minMixed);

        // Test an array with all positive numbers
        long[] positives = {42L, 17L, 99L, 3L, 58L};
        long minPos = MathUtilities.minimum(positives);
        assertEquals("Minimum of all‑positive array should be 3", 3L, minPos);

        // Test an array with all negative numbers
        long[] negatives = {-10L, -200L, -3L, -50L};
        long minNeg = MathUtilities.minimum(negatives);
        assertEquals("Minimum of all‑negative array should be -200", -200L, minNeg);

        // Test a single‑element array
        long[] single = {123456789L};
        long minSingle = MathUtilities.minimum(single);
        assertEquals("Minimum of single‑element array should be the element itself", 123456789L, minSingle);
    }
}
