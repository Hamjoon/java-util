package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SDTest {

    @Test
    public void testCreateArray() {
        // ----- Normal usage with Strings -----
        String[] strings = ArrayUtilities.createArray("alpha", "beta", "gamma");
        assertNotNull("Resulting array should not be null", strings);
        assertEquals("Array length should match number of arguments", 3, strings.length);
        assertArrayEquals("Array contents should preserve order and values",
                new String[]{"alpha", "beta", "gamma"}, strings);
        assertEquals("Component type should be String", String.class, strings.getClass().getComponentType());

        // ----- Normal usage with Integers -----
        Integer[] ints = ArrayUtilities.createArray(10, 20, 30);
        assertNotNull("Resulting array should not be null", ints);
        assertEquals("Array length should match number of arguments", 3, ints.length);
        assertArrayEquals("Array contents should preserve order and values",
                new Integer[]{10, 20, 30}, ints);
        assertEquals("Component type should be Integer", Integer.class, ints.getClass().getComponentType());

        // ----- Handling of null elements (null is allowed as an element) -----
        String[] withNull = ArrayUtilities.createArray("first", null, "last");
        assertEquals("Array length should be 3 even with null element", 3, withNull.length);
        assertEquals("First element should be 'first'", "first", withNull[0]);
        assertNull("Second element should be null", withNull[1]);
        assertEquals("Third element should be 'last'", "last", withNull[2]);

        // ----- Null varargs array should throw NullPointerException -----
        try {
            // Explicitly pass a null array to the varargs parameter
            ArrayUtilities.createArray((String[]) null);
            fail("Expected NullPointerException when passing null varargs array");
        } catch (NullPointerException expected) {
            // Expected path – test passes
        }
    }
}
