package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBDTest {

    @Test
    public void testGetArraySubset() {
        // Normal case – extract a middle sub‑range
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] middle = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(new Integer[]{2, 3, 4}, middle);

        // Original array must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, source);

        // Empty range (start == end) should yield an empty array
        Integer[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals(0, empty.length);

        // Full range (0 to length) should return a copy equal to the original
        Integer[] full = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, full);

        // Negative start index – expect ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException for negative start index");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }

        // End index beyond array length – expect ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, 2, 6);
            fail("Expected ArrayIndexOutOfBoundsException for end index > length");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }

        // Start greater than end – expect ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected ArrayIndexOutOfBoundsException for start > end");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }

        // Null array – expect NullPointerException
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null input array");
        } catch (NullPointerException ignored) {
        }
    }
}
