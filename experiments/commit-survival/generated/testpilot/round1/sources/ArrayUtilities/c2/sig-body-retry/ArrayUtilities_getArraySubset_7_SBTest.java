package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBTest {

    @Test
    public void testGetArraySubset() {
        // Normal case: extract a middle sub‑array
        Integer[] source = new Integer[]{1, 2, 3, 4, 5};
        Integer[] middle = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(new Integer[]{2, 3, 4}, middle);

        // Edge case: start == end should yield an empty array (length 0)
        Integer[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertNotNull(empty);
        assertEquals(0, empty.length);

        // IllegalArgumentException when start > end
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // IllegalArgumentException when start is negative
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected IllegalArgumentException when start is negative");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // IllegalArgumentException when end exceeds array length
        try {
            ArrayUtilities.getArraySubset(source, 1, 6);
            fail("Expected IllegalArgumentException when end exceeds array length");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
