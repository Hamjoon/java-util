package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_getArraySubset_7_SUTest {

    @Test
    public void testGetArraySubset() {
        // Normal subset: indices 1 (inclusive) to 4 (exclusive) -> ["b","c","d"]
        String[] full = {"a", "b", "c", "d", "e"};
        String[] sub = ArrayUtilities.getArraySubset(full, 1, 4);
        assertNotNull("Resulting subset should not be null", sub);
        assertEquals("Subset length should be 3", 3, sub.length);
        assertArrayEquals("Subset contents are incorrect", new String[]{"b", "c", "d"}, sub);

        // Full copy: start 0, end full.length -> should return a new array equal to the original
        String[] copy = ArrayUtilities.getArraySubset(full, 0, full.length);
        assertNotNull("Copy should not be null", copy);
        assertEquals("Copy length should match original", full.length, copy.length);
        assertArrayEquals("Copy contents should match original", full, copy);
        assertNotSame("Copy should be a different instance from the original", full, copy);

        // Empty subset: start == end -> should return an empty array (not null)
        String[] empty = ArrayUtilities.getArraySubset(full, 2, 2);
        assertNotNull("Empty subset should not be null", empty);
        assertEquals("Empty subset length should be 0", 0, empty.length);
    }
}
