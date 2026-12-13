package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_STest {

    @Test
    public void testToArray() {
        // Normal conversion of a List<Integer> to Integer[]
        List<Integer> intList = Arrays.asList(10, 20, 30);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, intList);
        assertEquals("Array length should match collection size", 3, intArray.length);
        assertArrayEquals("Array contents should match the list order", new Integer[]{10, 20, 30}, intArray);
        assertTrue("Returned array should be of type Integer[]", intArray.getClass() == Integer[].class);

        // Conversion of an empty collection should yield an empty array of the correct type
        List<String> emptyList = Collections.emptyList();
        String[] emptyArray = ArrayUtilities.toArray(String.class, emptyList);
        assertEquals("Empty collection should produce an empty array", 0, emptyArray.length);
        assertTrue("Returned array should be of type String[]", emptyArray.getClass() == String[].class);

        // Attempting to cast incompatible element types should throw ArrayStoreException
        List<Object> mixedList = Arrays.asList("string", 42);
        try {
            ArrayUtilities.toArray(String.class, mixedList);
            fail("Expected ArrayStoreException when casting incompatible element types");
        } catch (ArrayStoreException expected) {
            // Expected path – test passes
        }
    }
}
