package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_getArraySubset_7_SDUTest {

    @Test
    public void testGetArraySubset() {
        // Normal case – typical range
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);
        // ensure a new array is created (not the same reference)
        assertNotSame(full, sub);

        // Edge case – full copy (start = 0, end = length)
        Integer[] numbers = {1, 2, 3, 4, 5};
        Integer[] copy = ArrayUtilities.getArraySubset(numbers, 0, numbers.length);
        assertArrayEquals(numbers, copy);
        assertNotSame(numbers, copy);

        // Exception case – start negative
        try {
            ArrayUtilities.getArraySubset(full, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException for negative start");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // Exception case – end greater than length
        try {
            ArrayUtilities.getArraySubset(full, 1, 6);
            fail("Expected ArrayIndexOutOfBoundsException for end > length");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // Exception case – start greater than end
        try {
            ArrayUtilities.getArraySubset(full, 4, 2);
            fail("Expected ArrayIndexOutOfBoundsException for start > end");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }

        // Exception case – null array
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException e) {
            // expected
        }

        // Additional verification using Hamcrest matcher (optional)
        String[] sub2 = ArrayUtilities.getArraySubset(full, 2, 5);
        assertThat(sub2, Matchers.arrayContaining("c", "d", "e"));
    }
}
