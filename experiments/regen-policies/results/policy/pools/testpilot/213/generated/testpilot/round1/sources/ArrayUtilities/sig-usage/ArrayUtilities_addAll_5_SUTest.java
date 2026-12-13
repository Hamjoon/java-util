package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for {@link ArrayUtilities#addAll(Object[], Object[])}.
 */
public class ArrayUtilities_addAll_5_SUTest {

    @Test
    public void testAddAll() {
        // ----- Normal concatenation (both non‑null) -----
        Integer[] firstInts = new Integer[]{1, 2, 3};
        Integer[] secondInts = new Integer[]{4, 5};
        Integer[] combinedInts = ArrayUtilities.addAll(firstInts, secondInts);
        assertNotNull("Result should not be null when both inputs are non‑null", combinedInts);
        assertArrayEquals("Combined array should contain all elements in order",
                new Integer[]{1, 2, 3, 4, 5}, combinedInts);
        // ensure a new array is created (not the same reference as either input)
        assertNotSame(firstInts, combinedInts);
        assertNotSame(secondInts, combinedInts);

        // ----- First array null, second non‑null -----
        String[] nullFirst = null;
        String[] secondStr = new String[]{"a", "b", "c"};
        String[] resultFromNullFirst = ArrayUtilities.addAll(nullFirst, secondStr);
        assertNotNull("Result should be a copy of the second array when first is null", resultFromNullFirst);
        assertArrayEquals("Result should equal the second array when first is null",
                secondStr, resultFromNullFirst);
        // must be a different instance (defensive copy)
        assertNotSame(secondStr, resultFromNullFirst);

        // ----- Second array null, first non‑null -----
        String[] firstStr = new String[]{"x", "y"};
        String[] nullSecond = null;
        String[] resultFromNullSecond = ArrayUtilities.addAll(firstStr, nullSecond);
        assertNotNull("Result should be a copy of the first array when second is null", resultFromNullSecond);
        assertArrayEquals("Result should equal the first array when second is null",
                firstStr, resultFromNullSecond);
        assertNotSame(firstStr, resultFromNullSecond);

        // ----- Both arrays null -----
        String[] bothNull = ArrayUtilities.addAll(null, null);
        assertNull("Result should be null when both inputs are null", bothNull);

        // ----- Mixed types (Object[]) -----
        Object[] obj1 = new Object[]{Boolean.TRUE, null};
        Object[] obj2 = new Object[]{'c', 42L};
        Object[] combinedObj = ArrayUtilities.addAll(obj1, obj2);
        assertArrayEquals("Combined Object array should preserve order and nulls",
                new Object[]{Boolean.TRUE, null, 'c', 42L}, combinedObj);
    }
}
