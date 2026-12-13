package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_getArraySubset_7_SBTest {

    @Test
    public void testGetArraySubset() {
        // Normal subset extraction
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] expectedSubset = {2, 3, 4};
        Integer[] actualSubset = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals("Subset from index 1 to 4 should be {2,3,4}", expectedSubset, actualSubset);

        // Empty subset when start == end
        Integer[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertArrayEquals("Empty subset when start equals end", new Integer[]{}, empty);

        // Full array extraction
        Integer[] full = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals("Full array extraction should return the original array", source, full);

        // Negative start index should throw an exception
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected IndexOutOfBoundsException for negative start index");
        } catch (IndexOutOfBoundsException | ArrayIndexOutOfBoundsException ignored) {
            // Expected exception
        }

        // End index beyond array length should throw an exception
        try {
            ArrayUtilities.getArraySubset(source, 1, 10);
            fail("Expected IndexOutOfBoundsException for end index beyond array length");
        } catch (IndexOutOfBoundsException | ArrayIndexOutOfBoundsException ignored) {
            // Expected exception
        }

        // Null array should throw NullPointerException
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null array argument");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
