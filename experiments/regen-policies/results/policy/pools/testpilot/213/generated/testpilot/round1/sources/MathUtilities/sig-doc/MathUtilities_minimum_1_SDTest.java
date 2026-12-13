package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class MathUtilities_minimum_1_SDTest {

    @Test
    public void testMinimum() {
        // Typical mixed values
        assertEquals(-2L, MathUtilities.minimum(5L, -2L, 10L, 0L));

        // Single‑element array should return that element
        assertEquals(42L, MathUtilities.minimum(42L));

        // Array containing the extreme long values
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(Long.MAX_VALUE, Long.MIN_VALUE, 0L));
    }
}
