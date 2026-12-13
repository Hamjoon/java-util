package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_addAll_5_SDTest {

    @Test
    public void testAddAll() {
        // 1. both null -> null
        assertNull("Both null should return null", ArrayUtilities.addAll(null, null));

        // 2. first null, second non‑null -> clone of second
        String[] second = new String[] {"x", "y"};
        String[] resultFromNullFirst = ArrayUtilities.addAll(null, second);
        assertNotNull("Result should not be null when second array is non‑null", resultFromNullFirst);
        assertArrayEquals("Result should be a clone of the second array", second, resultFromNullFirst);
        assertNotSame("Result should be a new array, not the same instance as second", second, resultFromNullFirst);
        assertEquals("Result type should match the second array's type when first is null",
                second.getClass(), resultFromNullFirst.getClass());

        // 3. second null, first non‑null -> clone of first
        Integer[] first = new Integer[] {1, 2, 3};
        Integer[] resultFromNullSecond = ArrayUtilities.addAll(first, null);
        assertNotNull("Result should not be null when first array is non‑null", resultFromNullSecond);
        assertArrayEquals("Result should be a clone of the first array", first, resultFromNullSecond);
        assertNotSame("Result should be a new array, not the same instance as first", first, resultFromNullSecond);
        assertEquals("Result type should match the first array's type", first.getClass(), resultFromNullSecond.getClass());

        // 4. both empty -> empty new array
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] emptyResult = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull("Result of concatenating two empty arrays should not be null", emptyResult);
        assertEquals("Result length should be 0", 0, emptyResult.length);
        assertNotSame("Result should be a new array instance", empty1, emptyResult);
        assertNotSame("Result should be a new array instance", empty2, emptyResult);

        // 5. arrays containing null elements
        String[] aWithNull = new String[] {null};
        String[] bWithNull = new String[] {null};
        String[] nullsResult = ArrayUtilities.addAll(aWithNull, bWithNull);
        assertArrayEquals("Both null elements should be preserved in order",
                new String[] {null, null}, nullsResult);
        assertEquals("Result type should be the same as the first array's type",
                aWithNull.getClass(), nullsResult.getClass());

        // 6. typical concatenation
        String[] left = new String[] {"a", "b", "c"};
        String[] right = new String[] {"1", "2", "3"};
        String[] concatResult = ArrayUtilities.addAll(left, right);
        assertArrayEquals("Concatenated array should contain all elements in order",
                new String[] {"a", "b", "c", "1", "2", "3"}, concatResult);
        assertEquals("Result type should match the first array's type", left.getClass(), concatResult.getClass());
        assertNotSame("Result should be a new array, not the same instance as left", left, concatResult);
        assertNotSame("Result should be a new array, not the same instance as right", right, concatResult);
    }
}
