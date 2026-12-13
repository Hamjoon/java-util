package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_STest {

    @Test
    public void testGetArraySubset() {
        // Normal subset extraction
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] expected = {2, 3, 4};
        Integer[] result = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals("Subset should contain elements 2,3,4", expected, result);
        // The returned array should be a new instance, not the original
        assertNotSame("Returned array must be a new instance", source, result);

        // Full range should produce a copy equal to the original
        Integer[] fullCopy = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals("Full copy should be equal to original", source, fullCopy);
        assertNotSame("Full copy must be a new instance", source, fullCopy);

        // Edge case: empty subset (start == end)
        Integer[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals("Empty subset should have length 0", 0, empty.length);

        // Invalid indices should result in an IndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected IndexOutOfBoundsException for negative start index");
        } catch (IndexOutOfBoundsException | ArrayIndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            ArrayUtilities.getArraySubset(source, 1, 6);
            fail("Expected IndexOutOfBoundsException for end index beyond array length");
        } catch (IndexOutOfBoundsException | ArrayIndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
