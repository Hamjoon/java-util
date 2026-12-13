package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_SBUTest {

    @Test
    public void testAddAll() {
        // ----- Normal case: both arrays non‑null -----
        Integer[] first = {1, 2, 3};
        Integer[] second = {4, 5};
        Integer[] combined = ArrayUtilities.addAll(first, second);

        // Verify content
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, combined);
        // Verify a new array is created (not the same reference as either input)
        assertNotSame(first, combined);
        assertNotSame(second, combined);

        // ----- Edge case: first array is null -----
        Integer[] onlySecond = ArrayUtilities.addAll(null, second);
        // Should be a shallow copy of the second array
        assertArrayEquals(second, onlySecond);
        assertNotSame(second, onlySecond);

        // ----- Edge case: second array is null -----
        Integer[] onlyFirst = ArrayUtilities.addAll(first, null);
        // Should be a shallow copy of the first array
        assertArrayEquals(first, onlyFirst);
        assertNotSame(first, onlyFirst);

        // ----- Edge case: both arrays are null -----
        // According to the implementation, shallowCopy(null) returns null.
        Integer[] bothNull = ArrayUtilities.addAll(null, null);
        assertNull(bothNull);
    }
}
