package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArrayUtilities_addAll_5_SDTest {

    @Test
    public void testAddAll() {
        // 1. both null -> null
        assertNull("Both null should return null", ArrayUtilities.addAll(null, null));

        // 2. first null, second non‑null -> clone of second
        String[] second = {"x", "y"};
        String[] result = ArrayUtilities.addAll(null, second);
        assertNotNull("Result should not be null when second array is non‑null", result);
        assertArrayEquals("Result should be a clone of the second array", second, result);
        assertNotSame("Result should be a new array, not the same reference as second", second, result);
        assertEquals("Result type should match the second array's type", second.getClass(), result.getClass());

        // 3. first non‑null, second null -> clone of first
        String[] first = {"a", "b", "c"};
        result = ArrayUtilities.addAll(first, null);
        assertNotNull("Result should not be null when first array is non‑null", result);
        assertArrayEquals("Result should be a clone of the first array", first, result);
        assertNotSame("Result should be a new array, not the same reference as first", first, result);
        assertEquals("Result type should match the first array's type", first.getClass(), result.getClass());

        // 4. both empty arrays -> empty array (new instance)
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        result = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull("Result should not be null for empty inputs", result);
        assertEquals("Result length should be 0", 0, result.length);
        assertNotSame("Result should be a new array instance", empty1, result);
        assertEquals("Result type should match the first array's type", empty1.getClass(), result.getClass());

        // 5. arrays containing null elements
        String[] arr1 = {null};
        String[] arr2 = {null};
        result = ArrayUtilities.addAll(arr1, arr2);
        assertArrayEquals("Result should contain two nulls", new String[]{null, null}, result);
        assertEquals("Result type should match the first array's type", arr1.getClass(), result.getClass());

        // 6. typical concatenation
        String[] a = {"a", "b", "c"};
        String[] b = {"1", "2", "3"};
        result = ArrayUtilities.addAll(a, b);
        assertArrayEquals("Result should concatenate both arrays", new String[]{"a", "b", "c", "1", "2", "3"}, result);
        assertEquals("Result type should match the first array's type", a.getClass(), result.getClass());

        // 7. verify that modifying the original arrays does not affect the result (defensive copy)
        a[0] = "changed";
        assertEquals("Result should remain unchanged after original array mutation", "a", result[0]);
    }
}
