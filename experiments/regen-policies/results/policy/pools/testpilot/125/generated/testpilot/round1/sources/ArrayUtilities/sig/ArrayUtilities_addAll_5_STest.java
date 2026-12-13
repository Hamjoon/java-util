package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_STest {

    @Test
    public void testAddAll() {
        // Normal concatenation
        Integer[] first = {1, 2, 3};
        Integer[] second = {4, 5};
        Integer[] combined = ArrayUtilities.addAll(first, second);
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, combined);
        // Ensure a new array is created (no reference sharing)
        assertNotSame(first, combined);
        assertNotSame(second, combined);

        // Concatenation with an empty array
        Integer[] empty = new Integer[0];
        Integer[] resultWithEmptyFirst = ArrayUtilities.addAll(empty, first);
        assertArrayEquals(first, resultWithEmptyFirst);
        assertNotSame(first, resultWithEmptyFirst);

        Integer[] resultWithEmptySecond = ArrayUtilities.addAll(first, empty);
        assertArrayEquals(first, resultWithEmptySecond);
        assertNotSame(first, resultWithEmptySecond);

        // Concatenation of two empty arrays should yield an empty array
        Integer[] bothEmpty = ArrayUtilities.addAll(empty, empty);
        assertArrayEquals(new Integer[0], bothEmpty);
        assertNotSame(empty, bothEmpty);
    }
}
