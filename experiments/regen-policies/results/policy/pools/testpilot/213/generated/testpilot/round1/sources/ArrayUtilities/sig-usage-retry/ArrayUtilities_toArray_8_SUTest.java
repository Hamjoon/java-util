package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ArrayUtilities#toArray(Class, java.util.Collection)}.
 */
public class ArrayUtilities_toArray_8_SUTest {

    @Test
    public void testToArray() {
        // ----- Normal conversion -----
        List<String> strings = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, strings);

        // Verify size and content
        assertEquals("Array length should match collection size", strings.size(), stringArray.length);
        assertArrayEquals("Array contents should match the original collection", strings.toArray(new String[0]), stringArray);

        // Verify the runtime component type of the returned array
        assertEquals("Component type must be String", String.class, stringArray.getClass().getComponentType());

        // ----- Empty collection -----
        List<Integer> emptyList = Collections.emptyList();
        Integer[] emptyArray = ArrayUtilities.toArray(Integer.class, emptyList);

        assertEquals("Empty collection should produce empty array", 0, emptyArray.length);
        assertEquals("Component type must be Integer", Integer.class, emptyArray.getClass().getComponentType());

        // ----- Incompatible element types -----
        List<Object> mixed = Arrays.asList("text", 42);
        try {
            // This should fail because an Integer cannot be stored in a String[].
            ArrayUtilities.toArray(String.class, mixed);
            fail("Expected ArrayStoreException when collection contains incompatible element types");
        } catch (ArrayStoreException expected) {
            // Expected path – test passes
        }
    }
}
