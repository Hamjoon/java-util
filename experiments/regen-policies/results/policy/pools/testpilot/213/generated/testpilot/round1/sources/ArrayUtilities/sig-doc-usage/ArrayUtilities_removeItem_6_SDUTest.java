package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_removeItem_6_SDUTest {

    @Test
    public void testRemoveItem() {
        // ----- Normal removal -----
        Integer[] original = {1, 2, 3, 4};
        Integer[] removed = ArrayUtilities.removeItem(original, 1); // remove element at index 1 (value 2)

        // Verify the new array content and length
        Integer[] expected = {1, 3, 4};
        assertArrayEquals("Array after removal should match expected", expected, removed);
        assertEquals("Resulting array length should be original length minus one", original.length - 1, removed.length);

        // Verify the original array is unchanged
        Integer[] stillOriginal = {1, 2, 3, 4};
        assertArrayEquals("Original array must remain unchanged", stillOriginal, original);

        // ----- Removal of first element -----
        Integer[] firstRemoved = ArrayUtilities.removeItem(original, 0);
        Integer[] expectedFirst = {2, 3, 4};
        assertArrayEquals("Removing first element should shift remaining elements left", expectedFirst, firstRemoved);

        // ----- Removal of last element -----
        Integer[] lastRemoved = ArrayUtilities.removeItem(original, original.length - 1);
        Integer[] expectedLast = {1, 2, 3};
        assertArrayEquals("Removing last element should drop the final element", expectedLast, lastRemoved);

        // ----- Out‑of‑bounds index (negative) -----
        try {
            ArrayUtilities.removeItem(original, -1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // ----- Out‑of‑bounds index (too large) -----
        try {
            ArrayUtilities.removeItem(original, original.length);
            fail("Expected ArrayIndexOutOfBoundsException for index equal to length");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // ----- Null array handling -----
        try {
            ArrayUtilities.removeItem(null, 0);
            fail("Expected NullPointerException when array is null");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
