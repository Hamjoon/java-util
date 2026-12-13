package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBTest {

    @Test
    public void testGetArraySubset() {
        // Normal subset
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] expected = {2, 3, 4};
        Integer[] result = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals("Subset from index 1 to 4 should match expected", expected, result);

        // Empty subset (start == end)
        Integer[] emptyResult = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals("Empty subset should have length 0", 0, emptyResult.length);

        // Full copy (start 0, end length)
        Integer[] fullCopy = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals("Full copy should be equal to original array", source, fullCopy);
        assertNotSame("Full copy should be a new array instance", source, fullCopy);

        // Invalid range: start > end should throw IllegalArgumentException (or ArrayIndexOutOfBoundsException on older JDKs)
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            // Expected exception
        }

        // Invalid range: start < 0 should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException when start is negative");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected
        }

        // Invalid range: end > length should throw IllegalArgumentException (Arrays.copyOfRange behavior)
        try {
            ArrayUtilities.getArraySubset(source, 1, source.length + 1);
            fail("Expected IllegalArgumentException when end exceeds array length");
        } catch (IllegalArgumentException e) {
            // Expected exception – JDK 8+ throws IllegalArgumentException
        } catch (ArrayIndexOutOfBoundsException e) {
            // Accept older JDK behavior as well
        }
    }
}
