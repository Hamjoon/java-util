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

        // Invalid range: start > end should throw IllegalArgumentException (Arrays.copyOfRange throws IllegalArgumentException)
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            // Expected exception – JDK 8+ throws IllegalArgumentException, older may throw ArrayIndexOutOfBoundsException
        }

        // Invalid range: start < 0 should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException when start is negative");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected
        }

        // Invalid range: end > length should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.getArraySubset(source, 1, source.length + 1);
            fail("Expected ArrayIndexOutOfBoundsException when end exceeds array length");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected
        }
    }
}
