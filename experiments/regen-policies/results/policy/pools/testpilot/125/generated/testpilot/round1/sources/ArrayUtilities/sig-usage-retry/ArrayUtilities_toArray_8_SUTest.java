package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SUTest {

    @Test
    public void testToArray() {
        // 1. Normal collection conversion
        List<String> list = Arrays.asList("x", "y", "z");
        String[] arr = ArrayUtilities.toArray(String.class, list);
        assertEquals("Array length should match collection size", 3, arr.length);
        assertArrayEquals("Array contents should match the list", new String[]{"x", "y", "z"}, arr);
        assertEquals("Component type must be String", String.class, arr.getClass().getComponentType());

        // 2. Empty collection conversion
        List<Integer> empty = Collections.emptyList();
        Integer[] emptyArr = ArrayUtilities.toArray(Integer.class, empty);
        assertEquals("Empty collection should produce empty array", 0, emptyArr.length);
        assertEquals("Component type must be Integer", Integer.class, emptyArr.getClass().getComponentType());

        // 3. Collection containing null elements
        List<String> withNulls = Arrays.asList("a", null, "c");
        String[] nullArr = ArrayUtilities.toArray(String.class, withNulls);
        assertEquals("Array length should match collection size with nulls", 3, nullArr.length);
        assertEquals("First element should be 'a'", "a", nullArr[0]);
        assertNull("Second element should be null", nullArr[1]);
        assertEquals("Third element should be 'c'", "c", nullArr[2]);

        // 4. Mismatched element type should result in a runtime exception (ClassCastException or ArrayStoreException)
        List<Object> mixed = Arrays.asList("s", 1);
        try {
            ArrayUtilities.toArray(String.class, mixed);
            fail("Expected a runtime exception when collection contains incompatible element types");
        } catch (Exception expected) {
            // The implementation may throw either ClassCastException or ArrayStoreException.
            assertTrue("Expected ClassCastException or ArrayStoreException",
                    expected instanceof ClassCastException || expected instanceof ArrayStoreException);
        }
    }
}
