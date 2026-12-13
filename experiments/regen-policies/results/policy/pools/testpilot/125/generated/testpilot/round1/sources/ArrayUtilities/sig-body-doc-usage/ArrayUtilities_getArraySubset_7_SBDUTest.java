package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBDUTest {

    @Test
    public void testGetArraySubset() {
        // Normal case
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);
        // original array must stay unchanged
        assertArrayEquals(new String[]{"a", "b", "c", "d", "e"}, full);

        // Full range copy (different reference)
        String[] copy = ArrayUtilities.getArraySubset(full, 0, full.length);
        assertArrayEquals(full, copy);
        assertNotSame(full, copy);

        // start == end should return empty array
        String[] empty = ArrayUtilities.getArraySubset(full, 2, 2);
        assertEquals(0, empty.length);

        // Invalid start (negative)
        try {
            ArrayUtilities.getArraySubset(full, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException for negative start");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }

        // Invalid end (greater than length)
        try {
            ArrayUtilities.getArraySubset(full, 1, 6);
            fail("Expected ArrayIndexOutOfBoundsException for end > length");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }

        // start > end
        try {
            ArrayUtilities.getArraySubset(full, 4, 2);
            fail("Expected ArrayIndexOutOfBoundsException for start > end");
        } catch (ArrayIndexOutOfBoundsException ignored) {
        }

        // Null array
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException ignored) {
        }
    }
}
