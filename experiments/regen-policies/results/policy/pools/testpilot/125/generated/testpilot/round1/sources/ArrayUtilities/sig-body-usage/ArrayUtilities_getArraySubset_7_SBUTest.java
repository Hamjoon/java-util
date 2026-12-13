package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_getArraySubset_7_SBUTest {

    @Test
    public void testGetArraySubset() {
        // Normal case: extract a middle slice
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertArrayEquals(new String[]{"b", "c", "d"}, sub);
        // Ensure a new array instance is returned (not the original)
        assertNotSame(full, sub);
        // Edge case: empty subset when start == end
        String[] empty = ArrayUtilities.getArraySubset(full, 2, 2);
        assertEquals(0, empty.length);
        // Edge case: full copy when start == 0 and end == length
        String[] copy = ArrayUtilities.getArraySubset(full, 0, full.length);
        assertArrayEquals(full, copy);
        assertNotSame(full, copy);
        // Invalid arguments should throw the same exceptions as Arrays.copyOfRange
        try {
            ArrayUtilities.getArraySubset(full, -1, 3);
            fail("Expected ArrayIndexOutOfBoundsException for negative start index");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
        try {
            ArrayUtilities.getArraySubset(full, 2, 6);
            fail("Expected ArrayIndexOutOfBoundsException for end index beyond array length");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
        try {
            ArrayUtilities.getArraySubset(full, 4, 2);
            fail("Expected IllegalArgumentException for start > end");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
