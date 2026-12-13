package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_createArray_4_SBUTest {

    @Test
    public void testCreateArray() {
        // 1. Typical usage with Strings
        String[] strings = ArrayUtilities.createArray("a", "b", "c");
        assertEquals("String array length", 3, strings.length);
        assertArrayEquals("String contents", new String[]{"a", "b", "c"}, strings);
        assertTrue("Array is a String[]", strings instanceof String[]);

        // 2. Typical usage with Integers
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertEquals("Integer array length", 3, ints.length);
        assertArrayEquals("Integer contents", new Integer[]{1, 2, 3}, ints);
        assertTrue("Array is an Integer[]", ints instanceof Integer[]);

        // 3. Empty var‑args – should return a zero‑length Object[] (generic inference)
        Object[] empty = ArrayUtilities.createArray();
        assertEquals("Empty array length", 0, empty.length);
        assertEquals("Empty array type", Object[].class, empty.getClass());

        // 4. Single null element – array should contain exactly one null entry
        String[] singleNull = ArrayUtilities.createArray((String) null);
        assertEquals("Single‑null array length", 1, singleNull.length);
        assertNull("Single‑null array element", singleNull[0]);

        // 5. Verify that the method is @SafeVarargs by ensuring no unchecked warnings at runtime
        // (the test simply compiles; runtime behavior is the same as a normal var‑args call)
        @SuppressWarnings("unchecked")
        Comparable<String>[] comparableArray = ArrayUtilities.createArray((Comparable<String>) "x", (Comparable<String>) "y");
        assertThat(comparableArray, Matchers.arrayContaining("x", "y"));
    }
}
