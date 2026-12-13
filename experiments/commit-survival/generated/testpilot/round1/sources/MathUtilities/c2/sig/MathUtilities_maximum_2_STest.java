package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_maximum_2_STest {

    @Test
    public void testMaximum() {
        // Simple mixed values
        assertEquals(5L, MathUtilities.maximum(1L, 5L, 3L));

        // All negative values
        assertEquals(-1L, MathUtilities.maximum(-5L, -1L, -3L));

        // Include Long.MIN_VALUE and Long.MAX_VALUE
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(Long.MIN_VALUE, Long.MAX_VALUE, 0L));

        // Single‑element array (varargs also accepts an explicit array)
        assertEquals(42L, MathUtilities.maximum(new long[]{42L}));

        // Passing a pre‑constructed array
        long[] values = {10L, 20L, 30L, 5L};
        assertEquals(30L, MathUtilities.maximum(values));

        // Duplicate maximum values
        assertEquals(7L, MathUtilities.maximum(7L, 7L, 7L));
    }
}
