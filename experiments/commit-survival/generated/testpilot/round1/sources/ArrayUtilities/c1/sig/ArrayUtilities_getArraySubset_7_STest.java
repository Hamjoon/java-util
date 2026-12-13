package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_STest {

    @Test
    public void testGetArraySubset() {
        // Normal subset extraction (start inclusive, end exclusive)
        String[] source = {"a", "b", "c", "d"};
        String[] subset = ArrayUtilities.getArraySubset(source, 1, 3);
        assertArrayEquals(new String[]{"b", "c"}, subset);

        // Full range should return a copy equal to the original
        String[] full = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, full);
        assertNotSame("Returned array should be a new instance", source, full);

        // Empty subset (start == end) should yield an array of length 0
        String[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals(0, empty.length);

        // Invalid arguments – expect an exception (implementation throws IllegalArgumentException or IndexOutOfBoundsException)
        try {
            ArrayUtilities.getArraySubset(source, -1, 2);
            fail("Expected exception for negative start index");
        } catch (IllegalArgumentException | IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            ArrayUtilities.getArraySubset(source, 1, 5);
            fail("Expected exception for end index beyond array length");
        } catch (IllegalArgumentException | IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            ArrayUtilities.getArraySubset(source, 3, 2);
            fail("Expected exception for start index greater than end index");
        } catch (IllegalArgumentException | IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
