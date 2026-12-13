package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_SUTest {

    @Test
    public void testAddAll() {
        // Normal concatenation
        Integer[] first = {1, 2, 3};
        Integer[] second = {4, 5};
        Integer[] combined = ArrayUtilities.addAll(first, second);
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, combined);
        // Ensure a new array is created (not the same reference as either input)
        assertNotSame(first, combined);
        assertNotSame(second, combined);

        // First array empty – result should be a copy of the second array
        Integer[] empty = new Integer[0];
        Integer[] fromEmpty = ArrayUtilities.addAll(empty, second);
        assertArrayEquals(second, fromEmpty);
        assertNotSame(second, fromEmpty); // should be a new array

        // Arrays containing null elements
        String[] s1 = {"A", null, "C"};
        String[] s2 = {null, "D"};
        String[] sCombined = ArrayUtilities.addAll(s1, s2);
        assertArrayEquals(new String[]{"A", null, "C", null, "D"}, sCombined);
        // Verify original arrays are unchanged
        assertArrayEquals(new String[]{"A", null, "C"}, s1);
        assertArrayEquals(new String[]{null, "D"}, s2);
    }
}
