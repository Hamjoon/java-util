package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_SBDUTest {

    @Test
    public void testAddAll() {
        // 1. both null -> null
        assertNull("Both null should return null", ArrayUtilities.addAll(null, null));

        // 2. first null, second non‑null -> shallow copy of second
        String[] second = {"x", "y"};
        String[] resultFromFirstNull = ArrayUtilities.addAll(null, second);
        assertNotNull("Result should not be null when second array is non‑null", resultFromFirstNull);
        assertArrayEquals("Result should equal the second array", second, resultFromFirstNull);
        assertNotSame("Result should be a new array (shallow copy)", second, resultFromFirstNull);

        // 3. second null, first non‑null -> shallow copy of first
        String[] first = {"a", "b"};
        String[] resultFromSecondNull = ArrayUtilities.addAll(first, null);
        assertNotNull("Result should not be null when first array is non‑null", resultFromSecondNull);
        assertArrayEquals("Result should equal the first array", first, resultFromSecondNull);
        assertNotSame("Result should be a new array (shallow copy)", first, resultFromSecondNull);

        // 4. both empty arrays -> empty array (new instance)
        Integer[] empty1 = new Integer[0];
        Integer[] empty2 = new Integer[0];
        Integer[] resultEmpty = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull("Result of two empty arrays should not be null", resultEmpty);
        assertEquals("Result length should be 0", 0, resultEmpty.length);
        assertNotSame("Result should be a new array", empty1, resultEmpty);
        assertNotSame("Result should be a new array", empty2, resultEmpty);

        // 5. arrays containing null elements
        String[] arr1WithNull = {null, "first"};
        String[] arr2WithNull = {"second", null};
        String[] resultWithNulls = ArrayUtilities.addAll(arr1WithNull, arr2WithNull);
        String[] expectedWithNulls = {null, "first", "second", null};
        assertArrayEquals("Result should preserve null elements and order", expectedWithNulls, resultWithNulls);
        assertNotSame("Result should be a new array", arr1WithNull, resultWithNulls);
        assertNotSame("Result should be a new array", arr2WithNull, resultWithNulls);

        // 6. typical concatenation
        String[] a = {"a", "b", "c"};
        String[] b = {"1", "2", "3"};
        String[] concatenated = ArrayUtilities.addAll(a, b);
        String[] expected = {"a", "b", "c", "1", "2", "3"};
        assertArrayEquals("Should concatenate two non‑null arrays", expected, concatenated);
        assertNotSame("Result should be a new array", a, concatenated);
        assertNotSame("Result should be a new array", b, concatenated);
    }
}
