package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_addAll_5_SBDTest {

    @Test
    public void testAddAll() {
        // both null -> null
        assertNull(ArrayUtilities.addAll(null, null));

        // null first, non‑null second -> copy of second
        String[] second = {"x", "y"};
        String[] result1 = ArrayUtilities.addAll(null, second);
        assertArrayEquals(second, result1);
        assertNotSame(second, result1);
        assertEquals(String[].class, result1.getClass());

        // non‑null first, null second -> copy of first
        String[] first = {"a", "b"};
        String[] result2 = ArrayUtilities.addAll(first, null);
        assertArrayEquals(first, result2);
        assertNotSame(first, result2);
        assertEquals(String[].class, result2.getClass());

        // both empty arrays -> empty array (new instance)
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] result3 = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull(result3);
        assertEquals(0, result3.length);
        assertNotSame(empty1, result3);
        assertNotSame(empty2, result3);

        // arrays containing null elements
        String[] withNull1 = {null};
        String[] withNull2 = {null};
        String[] result4 = ArrayUtilities.addAll(withNull1, withNull2);
        assertEquals(2, result4.length);
        assertNull(result4[0]);
        assertNull(result4[1]);

        // typical concatenation
        String[] a = {"a", "b", "c"};
        String[] b = {"1", "2", "3"};
        String[] result5 = ArrayUtilities.addAll(a, b);
        assertArrayEquals(new String[]{"a", "b", "c", "1", "2", "3"}, result5);
        assertNotSame(a, result5);
        assertNotSame(b, result5);
        assertEquals(String[].class, result5.getClass());
    }
}
