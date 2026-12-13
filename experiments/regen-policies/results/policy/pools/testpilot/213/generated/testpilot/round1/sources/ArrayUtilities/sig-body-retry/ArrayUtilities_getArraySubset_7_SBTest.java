package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBTest {

    @Test
    public void testGetArraySubset() {
        // Normal subset extraction
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] expected = {2, 3, 4};
        Integer[] result = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals("Subset from index 1 to 4 should match expected", expected, result);

        // Empty subset (start == end)
        Integer[] emptyResult = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals("Empty subset should have length 0", 0, emptyResult.length);

        // Full array subset (start == 0, end == length)
        Integer[] fullResult = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals("Full subset should be identical to source", source, fullResult);

        // Illegal arguments: start > end should throw IllegalArgumentException
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        // Out of bounds: start < 0 should throw IllegalArgumentException
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected IllegalArgumentException```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_SBTest {

    @Test
    public void testGetArraySubset() {
        // Normal subset extraction
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] expected = {2, 3, 4};
        Integer[] result = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals("Subset from index 1 to 4 should match expected", expected, result);

        // Empty subset (start == end)
        Integer[] emptyResult = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals("Empty subset should have length 0", 0, emptyResult.length);

        // Full array subset (start == 0, end == length)
        Integer[] fullResult = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals("Full subset should be identical to source", source, fullResult);

        // Illegal arguments: start > end should throw IllegalArgumentException
        try {
            ArrayUtilities.getArraySubset(source, 4, 2);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        // Out of bounds: start < 0 should throw IllegalArgumentException
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected IllegalArgumentException when start < 0");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }

        // Out of bounds: end > length should throw IllegalArgumentException
        try {
            ArrayUtilities.getArraySubset(source, 1, source.length + 1);
            fail("Expected IllegalArgumentException when end > length");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }
}
