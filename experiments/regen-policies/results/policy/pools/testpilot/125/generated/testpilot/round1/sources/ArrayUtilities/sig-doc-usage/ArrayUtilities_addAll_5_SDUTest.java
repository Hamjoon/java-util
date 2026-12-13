package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_SDUTest {

    @Test
    public void testAddAll() {
        // both null -> null
        assertNull(ArrayUtilities.addAll(null, null));

        // first null, second non‑null -> cloned copy of second
        String[] second = {"x", "y"};
        String[] result1 = ArrayUtilities.addAll(null, second);
        assertNotNull(result1);
        assertArrayEquals(second, result1);
        assertNotSame("Result should be a new array, not the original second array", second, result1);

        // first non‑null, second null -> cloned copy of first
        Integer[] first = {1, 2, 3};
        Integer[] result2 = ArrayUtilities.addAll(first, null);
        assertNotNull(result2);
        assertArrayEquals(first, result2);
        assertNotSame("Result should be a new array, not the original first array", first, result2);

        // both empty arrays -> empty new array
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] result3 = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull(result3);
        assertEquals(0, result3.length);
        assertNotSame(empty1, result3);
        assertNotSame(empty2, result3);

        // arrays containing null elements
        String[] a = {null};
        String[] b = {null};
        String[] result4 = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{null, null}, result4);
        assertNotSame(a, result4);
        assertNotSame(b, result4);

        // typical non‑null elements
        String[] s1 = {"a", "b", "c"};
        String[] s2 = {"1", "2", "3"};
        String[] result5 = ArrayUtilities.addAll(s1, s2);
        assertArrayEquals(new String[]{"a", "b", "c", "1", "2", "3"}, result5);
        assertNotSame("Result should be a new array, not the original first array", s1, result5);
        // the returned array type must be the same as the first array's type
        assertEquals("Returned array type should match first array type", s1.getClass(), result5.getClass());
    }
}
