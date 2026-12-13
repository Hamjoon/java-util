package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SUTest {

    @Test
    public void testCreateArray() {
        // ----- Normal usage with a concrete type (String) -----
        String[] strings = ArrayUtilities.createArray("a", "b", "c");
        assertNotNull("Resulting array should not be null", strings);
        assertEquals("Array length should match number of arguments", 3, strings.length);
        assertArrayEquals("Array contents should be the supplied elements",
                new String[]{"a", "b", "c"}, strings);
        assertEquals("Component type should be String",
                String.class, strings.getClass().getComponentType());

        // ----- Include null values and a different type (Integer) -----
        Integer[] ints = ArrayUtilities.createArray(1, null, 3);
        assertNotNull("Resulting array should not be null", ints);
        assertEquals("Array length should match number of arguments", 3, ints.length);
        assertEquals(Integer.valueOf(1), ints[0]);
        assertNull("Second element should be null", ints[1]);
        assertEquals(Integer.valueOf(3), ints[2]);
        assertEquals("Component type should be Integer",
                Integer.class, ints.getClass().getComponentType());

        // ----- Empty var‑args call -----
        Object[] empty = ArrayUtilities.createArray();
        assertNotNull("Empty call should return a non‑null array", empty);
        assertEquals("Empty array should have length 0", 0, empty.length);
        assertEquals("Component type of empty array should be Object",
                Object.class, empty.getClass().getComponentType());

        // ----- Ensure each call returns a fresh array instance -----
        Object[] empty2 = ArrayUtilities.createArray();
        assertNotSame("Two empty calls should produce distinct array instances", empty, empty2);
    }
}
