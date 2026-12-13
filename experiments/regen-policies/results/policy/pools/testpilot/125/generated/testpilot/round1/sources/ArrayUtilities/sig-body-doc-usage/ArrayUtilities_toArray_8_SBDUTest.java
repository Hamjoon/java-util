package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SBDUTest {

    @Test
    public void testToArray() {
        // 1. Normal conversion with non‑empty collection
        List<String> strings = Arrays.asList("x", "y", "z");
        String[] stringArray = ArrayUtilities.toArray(String.class, strings);
        assertNotNull("Resulting array should not be null", stringArray);
        assertEquals("Array length should match collection size", strings.size(), stringArray.length);
        assertArrayEquals("Array contents should match the original collection", strings.toArray(new String[0]), stringArray);
        assertTrue("Array should be of type String[]", stringArray instanceof String[]);

        // 2. Empty collection conversion
        List<Integer> emptyList = Collections.emptyList();
        Integer[] emptyArray = ArrayUtilities.toArray(Integer.class, emptyList);
        assertNotNull("Empty array should not be null", emptyArray);
        assertEquals("Empty array length should be 0", 0, emptyArray.length);
        assertTrue("Empty array should be of type Integer[]", emptyArray instanceof Integer[]);

        // 3. Collection containing null elements
        List<String> withNull = Arrays.asList("a", null, "c");
        String[] nullArray = ArrayUtilities.toArray(String.class, withNull);
        assertNotNull("Array with nulls should not be null", nullArray);
        assertEquals("Array length should match collection size with nulls", withNull.size(), nullArray.length);
        assertEquals("First element should be 'a'", "a", nullArray[0]);
        assertNull("Second element should be null", nullArray[1]);
        assertEquals("Third element should be 'c'", "c", nullArray[2]);
    }
}
