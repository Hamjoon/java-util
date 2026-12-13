package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SBUTest {

    @Test
    public void testToArray() {
        // 1. Normal case – non‑empty collection
        List<String> source = Arrays.asList("x", "y", "z");
        String[] result = ArrayUtilities.toArray(String.class, source);
        assertNotNull("Resulting array should not be null", result);
        assertEquals("Array length should match collection size", 3, result.length);
        assertArrayEquals("Array contents should match the source collection", 
                          new String[]{"x", "y", "z"}, result);
        assertTrue("Array type should be String[]", result.getClass() == String[].class);

        // 2. Empty collection
        List<Integer> empty = Collections.emptyList();
        Integer[] emptyArray = ArrayUtilities.toArray(Integer.class, empty);
        assertNotNull("Empty array should not be null", emptyArray);
        assertEquals("Empty array length should be 0", 0, emptyArray.length);
        assertTrue("Empty array type should be Integer[]", emptyArray.getClass() == Integer[].class);

        // 3. Collection containing null elements
        List<String> withNull = new ArrayList<>(Arrays.asList("a", null, "c"));
        String[] withNullArray = ArrayUtilities.toArray(String.class, withNull);
        assertArrayEquals("Array should preserve null elements", 
                          new String[]{"a", null, "c"}, withNullArray);

        // 4. Verify the returned array is a copy, not a view of the original collection
        List<String> mutable = new ArrayList<>(Arrays.asList("p", "q"));
        String[] copy = ArrayUtilities.toArray(String.class, mutable);
        mutable.set(0, "changed");
        assertEquals("Array should retain original value after source modification", 
                     "p", copy[0]);
    }
}
