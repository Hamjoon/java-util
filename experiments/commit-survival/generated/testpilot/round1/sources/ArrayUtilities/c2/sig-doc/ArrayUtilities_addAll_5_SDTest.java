package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_addAll_5_SDTest {

    @Test
    public void testAddAll() {
        // 1. both null -> null
        assertNull("Both null should return null", ArrayUtilities.addAll(null, null));

        // 2. first array non‑null, second null -> clone of first
        String[] first = {"a", "b", "c"};
        String[] result1 = ArrayUtilities.addAll(first, null);
        assertNotNull("Result should not be null when first array is non‑null", result1);
        assertArrayEquals("Result should equal the first array when second is null", first, result1);
        assertNotSame("Result should be a new array, not the same reference", first, result1);
        assertTrue("Result type should be String[]", result1 instanceof String[]);

        // 3. first null, second non‑null -> clone of second
        Integer[] second = {1, 2, 3};
        Integer[] result2 = ArrayUtilities.addAll(null, second);
        assertNotNull("Result should not be null when second array is non‑null", result2);
        assertArrayEquals("Result should equal the second array when first is null", second, result2);
        assertNotSame("Result should be a new array, not the same reference", second, result2);
        assertTrue("Result type should be Integer[]", result2 instanceof Integer[]);

        // 4. both empty arrays -> empty array (same type as first)
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] result3 = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull("Result of two empty arrays should not be null", result3);
        assertEquals("Result length should be 0", 0, result3.length);
        assertTrue("Result type should be String[]", result3 instanceof String[]);

        // 5. arrays containing null elements
        String[] withNulls1 = {null};
        String[] withNulls2 = {null};
        String[] result4 = ArrayUtilities.addAll(withNulls1, withNulls2);
        assertArrayEquals("Result should contain both null elements", new String[]{null, null}, result4);
        assertTrue("Result type should be String[]", result4 instanceof String[]);

        // 6. typical concatenation
        String[] a = {"a", "b", "c"};
        String[] b = {"1", "2", "3"};
        String[] expected = {"a", "b", "c", "1", "2", "3"};
        String[] result5 = ArrayUtilities.addAll(a, b);
        assertArrayEquals("Result should be concatenation of both arrays", expected, result5);
        assertTrue("Result type should be String[]", result5 instanceof String[]);
    }
}
