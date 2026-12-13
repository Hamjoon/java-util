package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_addAll_5_STest {

    @Test
    public void testAddAll() {
        // Test concatenation of two non‑empty Integer arrays
        Integer[] first = new Integer[]{1, 2, 3};
        Integer[] second = new Integer[]{4, 5};
        Integer[] combined = ArrayUtilities.addAll(first, second);
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, combined);
        // Ensure a new array instance is returned
        assertNotSame(first, combined);
        assertNotSame(second, combined);

        // Modifying the result must not affect the original arrays
        combined[0] = 99;
        assertEquals(Integer.valueOf(1), first[0]);
        assertEquals(Integer.valueOf(4), second[0]);

        // Test concatenation when the second array is empty
        String[] strings1 = new String[]{"a", "b"};
        String[] strings2 = new String[0];
        String[] result1 = ArrayUtilities.addAll(strings1, strings2);
        assertArrayEquals(new String[]{"a", "b"}, result1);
        assertNotSame(strings1, result1);

        // Test concatenation when the first array is empty
        String[] result2 = ArrayUtilities.addAll(strings2, strings1);
        assertArrayEquals(new String[]{"a", "b"}, result2);
        assertNotSame(strings1, result2);

        // Test concatenation of two empty arrays (should return an empty array of the same component type)
        String[] emptyResult = ArrayUtilities.addAll(strings2, strings2);
        assertEquals(0, emptyResult.length);
        assertEquals(String.class, emptyResult.getClass().getComponentType());
    }
}
