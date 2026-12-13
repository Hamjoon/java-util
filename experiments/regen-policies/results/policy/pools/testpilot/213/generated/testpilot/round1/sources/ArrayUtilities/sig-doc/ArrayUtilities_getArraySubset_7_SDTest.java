package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_getArraySubset_7_SDTest {

    @Test
    public void testGetArraySubset() {
        // ----- Normal operation -------------------------------------------------
        Integer[] source = {10, 20, 30, 40, 50};

        // Subset from index 1 (inclusive) to 4 (exclusive) -> {20,30,40}
        Integer[] subset = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(new Integer[]{20, 30, 40}, subset);
        // ensure a new array is created (not the same reference)
        assertNotSame(source, subset);

        // Full copy (start=0, end=source.length)
        Integer[] fullCopy = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, fullCopy);
        assertNotSame(source, fullCopy);

        // ----- Edge cases -------------------------------------------------------
        // Empty subset (start == end)
        Integer[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertArrayEquals(new Integer[]{}, empty);
        assertEquals(0, empty.length);

        // ----- Exception handling ------------------------------------------------
        // 1. start < 0
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException for negative start");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // 2. end > length
        try {
            ArrayUtilities.getArraySubset(source, 1, source.length + 1);
            fail("Expected ArrayIndexOutOfBoundsException for end beyond array length");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // 3. start > end
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected ArrayIndexOutOfBoundsException for start greater than end");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // 4. null array
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null input array");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
