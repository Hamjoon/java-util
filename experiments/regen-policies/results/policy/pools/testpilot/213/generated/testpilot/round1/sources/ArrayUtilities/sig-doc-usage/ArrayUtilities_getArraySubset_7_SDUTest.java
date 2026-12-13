package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_getArraySubset_7_SDUTest {

    @Test
    public void testGetArraySubset() {
        // Normal case
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertNotNull("Result should not be null", sub);
        assertEquals("Subset length should be 3", 3, sub.length);
        assertArrayEquals("Subset should contain the expected elements", new String[]{"b", "c", "d"}, sub);
        // Ensure original array is unchanged
        assertArrayEquals("Original array must remain unchanged", new String[]{"a", "b", "c", "d", "e"}, full);

        // Edge case: start == 0, end == length (full copy)
        String[] copy = ArrayUtilities.getArraySubset(full, 0, full.length);
        assertArrayEquals("Full copy should be equal to original", full, copy);
        assertNotSame("Returned array should be a new instance", full, copy);

        // Exception cases
        // 1. Null array
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException e) {
            // expected
        }

        // 2. start > end
        try {
            ArrayUtilities.getArraySubset(full, 3, 2);
            fail("Expected ArrayIndexOutOfBoundsException when start > end");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // 3. start negative
        try {
            ArrayUtilities.getArraySubset(full, -1, 2);
            fail("Expected ArrayIndexOutOfBoundsException for negative start");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // 4. end greater than length
        try {
            ArrayUtilities.getArraySubset(full, 1, full.length + 1);
            fail("Expected ArrayIndexOutOfBoundsException for end > length");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }
}
