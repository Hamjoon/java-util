package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBDTest {

    @Test
    public void testGetArraySubset() {
        // Normal case – extract a middle range
        String[] source = {"a", "b", "c", "d", "e"};
        String[] subset = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, subset);

        // Verify the original array is unchanged
        assertArrayEquals(new String[]{"a", "b", "c", "d", "e"}, source);

        // Edge case – start == end should return an empty array
        String[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals(0, empty.length);

        // Null input should throw NullPointerException
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException expected) {
            // expected
        }

        // Negative start index should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException for negative start");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // End index greater than array length should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, 1, 6);
            fail("Expected ArrayIndexOutOfBoundsException for end beyond length");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // Start greater than end should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected ArrayIndexOutOfBoundsException for start > end");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }
    }
}
