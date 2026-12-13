package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SDTest {

    @Test
    public void testGetArraySubset() {
        // Normal case
        String[] source = {"apple", "banana", "cherry", "date", "elderberry"};
        String[] expected = {"banana", "cherry", "date"};
        String[] result = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals("Subset should contain the expected elements", expected, result);
        // Ensure a new array is created (different reference)
        assertNotSame("Returned array must be a new instance", source, result);
        // Original array must stay unchanged
        assertArrayEquals("Original array must remain unchanged",
                new String[]{"apple", "banana", "cherry", "date", "elderberry"}, source);

        // Edge case: full range (copy of whole array)
        String[] fullCopy = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals("Full copy should equal original", source, fullCopy);
        assertNotSame("Full copy must be a new instance", source, fullCopy);

        // Exception case: start < 0
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected IllegalArgumentException for negative start index");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Exception case: end > length
        try {
            ArrayUtilities.getArraySubset(source, 1, source.length + 1);
            fail("Expected IllegalArgumentException for end index beyond array length");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Exception case: start > end
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected IllegalArgumentException for start greater than end");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Exception case: null array
        try {
            ArrayUtilities.getArraySubset(null, 0, 1);
            fail("Expected NullPointerException for null source array");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
