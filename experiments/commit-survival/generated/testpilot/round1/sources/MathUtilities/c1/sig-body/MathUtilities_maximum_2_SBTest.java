package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MathUtilities_maximum_2_SBTest {

    @Test
    public void testMaximum() {
        // typical case – max in the middle
        long[] mixed = {1L, 5L, 3L, 9L, 2L};
        assertEquals(9L, MathUtilities.maximum(mixed));

        // all negative values – max is the least negative
        long[] negatives = {-10L, -5L, -20L, -3L};
        assertEquals(-3L, MathUtilities.maximum(negatives));

        // single‑element array – should return that element
        long[] single = {42L};
        assertEquals(42L, MathUtilities.maximum(single));

        // max at the beginning of the array
        long[] maxFirst = {100L, 1L, 2L, 3L};
        assertEquals(100L, MathUtilities.maximum(maxFirst));

        // max at the end of the array
        long[] maxLast = {1L, 2L, 3L, 200L};
        assertEquals(200L, MathUtilities.maximum(maxLast));

        // empty array – should throw ArrayIndexOutOfBoundsException
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty input");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
