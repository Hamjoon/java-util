package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBUTest {

    @Test
    public void testGetArraySubset() {
        // Normal case: extract a middle slice
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);
        // Ensure a new array instance is returned (not the original)
        assertNotSame(full, sub);

        // Edge case: empty subset when start == end
        String[] empty = ArrayUtilities.getArraySubset(full, 2, 2);
        assertEquals(0, empty.length);

        // Edge case: full copy when start == 0 and end == length
        String[] copy = ArrayUtilities.getArraySubset(full, 0, full.length);
        assertArrayEquals(full, copy);
        assertNotSame(full, copy);

        // Invalid arguments – the implementation mirrors java.util.Arrays.copyOfRange,
        // which throws IndexOutOfBoundsException for out‑of‑range indices and
        // IllegalArgumentException when from > to.
        try {
            ArrayUtilities.getArraySubset(full, -1, 3);
            fail("Expected IndexOutOfBoundsException for negative start index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            ArrayUtilities.getArraySubset(full, 2, 6);
            fail("Expected IndexOutOfBoundsException for end index beyond array length");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            ArrayUtilities.getArraySubset(full, 4, 2);
            fail("Expected IllegalArgumentException for start > end");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
