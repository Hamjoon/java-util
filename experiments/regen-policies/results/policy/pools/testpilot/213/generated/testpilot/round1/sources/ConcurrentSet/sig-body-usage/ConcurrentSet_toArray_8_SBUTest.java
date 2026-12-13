package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Arrays;

public class ConcurrentSet_toArray_8_SBUTest {

    @Test
    public void testToArray() {
        // Create a ConcurrentSet and add a regular element and a null element.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);

        // Convert the set to an Object[].
        Object[] array = set.toArray();

        // The array must contain exactly two elements.
        assertEquals("Array length should match number of distinct elements added", 2, array.length);

        // Verify that the array contains both the non‑null element and the null element,
        // regardless of order (ConcurrentSet does not guarantee ordering).
        List<Object> asList = Arrays.asList(array);
        assertTrue("Array should contain the string element", asList.contains("alpha"));
        assertTrue("Array should contain the null element", asList.contains(null));

        // Ensure that the internal NullSentinel placeholder is not exposed.
        for (Object o : array) {
            assertNotEquals("Internal NullSentinel must be replaced with null",
                    "com.cedarsoftware.util.NullSentinel$NULL_ITEM", // a safe string comparison if class is not visible
                    o);
        }

        // Verify that each call returns a fresh array (no shared mutable state).
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray should return a new array instance", array, secondArray);
        // The contents must still be correct.
        List<Object> secondAsList = Arrays.asList(secondArray);
        assertTrue(secondAsList.contains("alpha"));
        assertTrue(secondAsList.contains(null));
    }
}
