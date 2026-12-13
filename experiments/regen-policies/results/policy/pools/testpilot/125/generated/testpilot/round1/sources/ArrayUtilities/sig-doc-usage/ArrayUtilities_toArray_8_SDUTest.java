package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SDUTest {

    @Test
    public void testToArray() {
        // 1. Normal conversion – String list to String[]
        List<String> strings = Arrays.asList("a", "b", "c");
        String[] stringArray = ArrayUtilities.toArray(String.class, strings);
        assertNotNull("Resulting array should not be null", stringArray);
        assertEquals("Array length should match collection size", 3, stringArray.length);
        assertArrayEquals("Array contents should preserve order", new String[]{"a", "b", "c"}, stringArray);
        assertTrue("Array type must be String[]", stringArray.getClass() == String[].class);

        // 2. Up‑casting – Integer list to Number[]
        List<Integer> ints = Arrays.asList(1, 2, 3);
        Number[] numberArray = ArrayUtilities.toArray(Number.class, ints);
        assertNotNull(numberArray);
        assertEquals(3, numberArray.length);
        assertArrayEquals(new Number[]{1, 2, 3}, numberArray);
        assertTrue(numberArray.getClass() == Number[].class);

        // 3. Empty collection – should return an empty array of the requested type
        List<Object> empty = Collections.emptyList();
        Object[] emptyArray = ArrayUtilities.toArray(Object.class, empty);
        assertNotNull(emptyArray);
        assertEquals(0, emptyArray.length);
        assertTrue(emptyArray.getClass() == Object[].class);

        // 4. Collection containing null elements – nulls must be preserved
        List<String> withNull = Arrays.asList("x", null, "y");
        String[] nullArray = ArrayUtilities.toArray(String.class, withNull);
        assertNotNull(nullArray);
        assertEquals(3, nullArray.length);
        assertEquals("x", nullArray[0]);
        assertNull(nullArray[1]);
        assertEquals("y", nullArray[2]);
    }
}
