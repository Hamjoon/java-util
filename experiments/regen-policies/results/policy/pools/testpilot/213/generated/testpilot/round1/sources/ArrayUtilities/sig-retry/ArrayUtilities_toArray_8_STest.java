package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_STest {

    @Test
    public void testToArray() {
        // 1. Normal conversion of a List<Integer> to Integer[]
        List<Integer> intList = Arrays.asList(1, 2, 3);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, intList);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArray);

        // 2. Conversion of an empty collection should yield an empty array
        List<String> emptyList = Collections.emptyList();
        String[] emptyArray = ArrayUtilities.toArray(String.class, emptyList);
        assertNotNull(emptyArray);
        assertEquals(0, emptyArray.length);

        // 3. Passing a null collection should throw NullPointerException (as per current implementation)
        try {
            ArrayUtilities.toArray(Object.class, null);
            fail("Expected NullPointerException when passing a null collection");
        } catch (NullPointerException expected) {
            // Expected path – test passes
        }

        // 4. Incompatible element types should result in a ClassCastException
        List<Object> mixed = Arrays.asList("string", 42);
        try {
            Integer[] result = ArrayUtilities.toArray(Integer.class, mixed);
            fail("Expected ClassCastException when casting incompatible element types");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
