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

        // Verify length and order
        assertEquals("Combined array should have length 5", 5, combined.length);
        assertArrayEquals("Elements should be concatenated in order",
                new Integer[]{1, 2, 3, 4, 5}, combined);

        // Verify that the result is a new array (shallow copy)
        combined[0] = 99;
        assertEquals("Original first array must remain unchanged", Integer.valueOf(1), first[0]);
        assertEquals("Original second array must remain unchanged", Integer.valueOf(4), second[0]);

        // ----- Edge case: first array is null -----
        Integer[] onlySecond = {7, 8, 9};
        Integer[] resultWhenFirstNull = ArrayUtilities.addAll(null, onlySecond);

        assertArrayEquals("When first array is null, result should equal a shallow copy of second",
                new Integer[]{7, 8, 9}, resultWhenFirstNull);
        assertNotSame("Result must be a new array, not the original second array",
                onlySecond, resultWhenFirstNull);

        // ----- Edge case: second array is null -----
        Integer[] onlyFirst = {10, 11};
        Integer[] resultWhenSecondNull = ArrayUtilities.addAll(onlyFirst, null);

        assertArrayEquals("When second array is null, result should equal a shallow copy of first",
                new Integer[]{10, 11}, resultWhenSecondNull);
        assertNotSame("Result must be a new array, not the original first array",
                onlyFirst, resultWhenSecondNull);

        // ----- Edge case: both arrays null -----
        Integer[] resultBothNull = ArrayUtilities.addAll(null, null);
        assertNull("When both arrays are null, result should be null", resultBothNull);
    }
}
