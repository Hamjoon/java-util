package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SBDTest {

    @Test
    public void testMinimum() {
        // Typical case with several positive numbers
        long[] values1 = {5L, 2L, 9L, 1L, 3L};
        assertEquals("Minimum of mixed positive numbers should be 1", 1L, MathUtilities.minimum(values1));

        // Single element array
        long[] values2 = {42L};
        assertEquals("Minimum of single-element array should be the element itself", 42L, MathUtilities.minimum(values2));

        // Array containing negative numbers
        long[] values3 = {-10L, 0L, 10L, -20L, 5L};
        assertEquals("Minimum with negative numbers should be -20", -20L, MathUtilities.minimum(values3));

        // Array with extreme long values
        long[] values4 = {Long.MAX_VALUE, Long.MIN_VALUE, 0L};
        assertEquals("Minimum with Long.MAX_VALUE and Long.MIN_VALUE should be Long.MIN_VALUE", Long.MIN_VALUE, MathUtilities.minimum(values4));

        // Null array should throw NullPointerException
        try {
            MathUtilities.minimum((long[]) null); // cast to resolve overload ambiguity
            fail("Calling minimum with null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
