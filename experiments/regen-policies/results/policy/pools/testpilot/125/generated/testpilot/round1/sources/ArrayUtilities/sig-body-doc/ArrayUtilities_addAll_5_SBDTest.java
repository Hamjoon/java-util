package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_SBDTest {

    @Test
    public void testAddAll() {
        // 1. both null -> null
        assertNull("Both null should return null", ArrayUtilities.addAll(null, null));

        // 2. first null, second non‑null -> shallow copy of second
        String[] second = {"x", "y"};
        String[] result1 = ArrayUtilities.addAll(null, second);
        assertNotNull("Result should not be null when second array is non‑null", result1);
        assertArrayEquals("Result should equal the second array", second, result1);
        assertNotSame("Result should be a new array, not the same instance as second", second, result1);

        // 3. second null, first non‑null -> shallow copy of first
        String[] first = {"a", "b"};
        String[] result2 = ArrayUtilities.addAll(first, null);
        assertNotNull("Result should not be null when first array is non‑null", result2);
        assertArrayEquals("Result should equal the first array", first, result2);
        assertNotSame("Result should be a new array, not the same instance as first", first, result2);

        // 4. both empty -> empty new array
        Integer[] empty1 = new Integer[0];
        Integer[] empty2 = new Integer[0];
        Integer[] result3 = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull("Result of two empty arrays should not be null", result3);
        assertEquals("Result length should be 0", 0, result3.length);
        assertNotSame("Result should be a new array instance", empty1, result3);
        assertNotSame("Result should be a new array instance", empty2, result3);

        // 5. arrays containing null elements
        String[] withNull1 = new String[]{null};
        String[] withNull2 = new String[]{null};
        String[] result4 = ArrayUtilities.addAll(withNull1, withNull2);
        assertEquals("Result length should be 2 when both arrays contain one null", 2, result4.length);
        assertNull("First element should be null", result4[0]);
        assertNull("Second element should be null", result4[1]);

        // 6. normal concatenation
        String[] a = {"a", "b", "c"};
        String[] b = {"1", "2", "3"};
        String[] expected = {"a", "b", "c", "1", "2", "3"};
        String[] result5 = ArrayUtilities.addAll(a, b);
        assertArrayEquals("Concatenated array should match expected order", expected, result5);
        assertNotSame("Result should be a new array, not the same as first", a, result5);
        assertNotSame("Result should be a new array, not the same as second", b, result5);
    }
}
