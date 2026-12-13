package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_addAll_5_SDUTest {

    @Test
    public void testAddAll() {
        // 1. both null -> null
        assertNull("Both null should return null", ArrayUtilities.addAll(null, null));

        // 2. first null, second non‑null -> clone of second
        String[] second = new String[]{"x", "y", null};
        String[] resultFromSecond = ArrayUtilities.addAll(null, second);
        assertNotNull("Result should not be null when only second array is provided", resultFromSecond);
        assertArrayEquals("Result should equal the second array contents", second, resultFromSecond);
        assertNotSame("Result should be a new array, not the original second array", second, resultFromSecond);
        assertSame("Result type should be the same as second array type", second.getClass(), resultFromSecond.getClass());

        // 3. second null, first non‑null -> clone of first
        Integer[] first = new Integer[]{1, 2, null};
        Integer[] resultFromFirst = ArrayUtilities.addAll(first, null);
        assertNotNull("Result should not be null when only first array is provided", resultFromFirst);
        assertArrayEquals("Result should equal the first array contents", first, resultFromFirst);
        assertNotSame("Result should be a new array, not the original first array", first, resultFromFirst);
        assertSame("Result type should be the same as first array type", first.getClass(), resultFromFirst.getClass());

        // 4. both empty arrays -> empty array (new instance)
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] emptyResult = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull("Result of two empty arrays should not be null", emptyResult);
        assertEquals("Result length should be 0", 0, emptyResult.length);
        assertNotSame("Result should be a new array instance", empty1, emptyResult);
        assertNotSame("Result should be a new array instance", empty2, emptyResult);
        assertSame("Result type should be the same as first array type", empty1.getClass(), emptyResult.getClass());

        // 5. arrays containing null elements
        String[] a1 = new String[]{null};
        String[] a2 = new String[]{null};
        String[] nullsResult = ArrayUtilities.addAll(a1, a2);
        assertArrayEquals("Both null elements should be preserved", new String[]{null, null}, nullsResult);
        assertNotSame("Result should be a new array", a1, nullsResult);
        assertNotSame("Result should be a new array", a2, nullsResult);
        assertSame("Result type should be the same as first array type", a1.getClass(), nullsResult.getClass());

        // 6. typical concatenation
        String[] letters = new String[]{"a", "b", "c"};
        String[] numbers = new String[]{"1", "2", "3"};
        String[] concatResult = ArrayUtilities.addAll(letters, numbers);
        assertArrayEquals("Concatenated array should contain all elements in order",
                new String[]{"a", "b", "c", "1", "2", "3"}, concatResult);
        assertNotSame("Result should be a new array", letters, concatResult);
        assertNotSame("Result should be a new array", numbers, concatResult);
        assertSame("Result type should be the same as first array type", letters.getClass(), concatResult.getClass());

        // 7. verify that modifications to original arrays do not affect the result
        letters[0] = "z";
        numbers[2] = "9";
        assertEquals("Result should remain unchanged after original arrays are mutated",
                "a", concatResult[0]);
        assertEquals("Result should remain unchanged after original arrays are mutated",
                "3", concatResult[5]);
    }
}
