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
        String[] second = {"x", "y", null};
        String[] result1 = ArrayUtilities.addAll(null, second);
        assertNotNull("Result should not be null when second array is non‑null", result1);
        assertArrayEquals("Result should equal the second array's contents", second, result1);
        assertNotSame("Result should be a new array (not the same reference as second)", second, result1);

        // 3. second null, first non‑null -> clone of first
        String[] first = {"a", null, "c"};
        String[] result2 = ArrayUtilities.addAll(first, null);
        assertNotNull("Result should not be null when first array is non‑null", result2);
        assertArrayEquals("Result should equal the first array's contents", first, result2);
        assertNotSame("Result should be a new array (not the same reference as first)", first, result2);

        // 4. both empty arrays -> empty array (new instance)
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] result3 = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull("Result of two empty arrays should not be null", result3);
        assertEquals("Result length should be 0", 0, result3.length);
        assertNotSame("Result should be a new array instance", empty1, result3);
        assertNotSame("Result should be a new array instance", empty2, result3);

        // 5. arrays containing null elements
        String[] arr1 = {null};
        String[] arr2 = {null};
        String[] result4 = ArrayUtilities.addAll(arr1, arr2);
        assertArrayEquals("Both null elements should be preserved in order", new String[]{null, null}, result4);

        // 6. typical concatenation
        String[] a = {"a", "b", "c"};
        String[] b = {"1", "2", "3"};
        String[] expected = {"a", "b", "c", "1", "2", "3"};
        String[] result5 = ArrayUtilities.addAll(a, b);
        assertArrayEquals("Concatenated array should contain elements of a followed by b", expected, result5);
        // Ensure a new array is created
        assertNotSame("Result should not be the same reference as the first array", a, result5);
        assertNotSame("Result should not be the same reference as the second array", b, result5);
    }
}
