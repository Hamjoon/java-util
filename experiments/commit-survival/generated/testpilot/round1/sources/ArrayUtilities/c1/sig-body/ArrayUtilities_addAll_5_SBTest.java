package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_SBTest {

    @Test
    public void testAddAll() {
        // 1. Both arrays non‑null, same component type
        Integer[] a1 = {1, 2, 3};
        Integer[] a2 = {4, 5};
        Integer[] result = ArrayUtilities.addAll(a1, a2);
        // result must be a new array, not the same reference as either input
        assertNotSame("Result should be a new array", a1, result);
        assertNotSame("Result should be a new array", a2, result);
        // length and order must be correct
        assertEquals("Result length mismatch", 5, result.length);
        assertArrayEquals("Result content mismatch", new Integer[]{1, 2, 3, 4, 5}, result);

        // 2. First array is null – should return a shallow copy of the second
        String[] b1 = null;
        String[] b2 = {"alpha", "beta"};
        String[] result2 = ArrayUtilities.addAll(b1, b2);
        assertNotSame("Result should be a new array when first argument is null", b2, result2);
        assertArrayEquals("Shallow copy of second array failed", b2, result2);

        // 3. Second array is null – should return a shallow copy of the first
        Double[] c1 = {1.1, 2.2};
        Double[] c2 = null;
        Double[] result3 = ArrayUtilities.addAll(c1, c2);
        assertNotSame("Result should be a new array when second argument is null", c1, result3);
        assertArrayEquals("Shallow copy of first array failed", c1, result3);

        // 4. Both arrays are null – method should return null
        Object[] result4 = ArrayUtilities.addAll(null, null);
        assertNull("Result should be null when both arguments are null", result4);
    }
}
