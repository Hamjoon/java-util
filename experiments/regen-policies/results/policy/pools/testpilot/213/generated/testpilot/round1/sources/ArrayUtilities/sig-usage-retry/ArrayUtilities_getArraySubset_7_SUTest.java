package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SUTest {

    @Test
    public void testGetArraySubset() {
        // Normal subset extraction
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);

        // Full copy (start = 0, end = length)
        String[] copy = ArrayUtilities.getArraySubset(full, 0, full.length);
        assertArrayEquals(full, copy);

        // Empty subset (start == end)
        String[] empty = ArrayUtilities.getArraySubset(full, 2, 2);
        assertEquals(0, empty.length);

        // Invalid start (negative)
        try {
            ArrayUtilities.getArraySubset(full, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException for negative start index");
        } catch (ArrayIndexOutOfBoundsException ignored) {
            // expected
        }

        // Invalid end (greater than array length)
        try {
            ArrayUtilities.getArraySubset(full, 1, 6);
            fail("Expected ArrayIndexOutOfBoundsException for end index beyond array length");
        } catch (ArrayIndexOutOfBoundsException ignored) {
            // expected
        }

        // Invalid range (start > end)
        try {
            ArrayUtilities.getArraySubset(full, 4, 2);
            fail("Expected IllegalArgumentException for start index greater than end index");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
