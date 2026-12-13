package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SDUTest {

    @Test
    public void testCreateArray() {
        // ----- normal usage with reference types -----
        String[] strings = ArrayUtilities.createArray("a", "b", "c");
        assertArrayEquals(new String[]{"a", "b", "c"}, strings);
        // verify the runtime component type is correct
        assertEquals(String.class, strings.getClass().getComponentType());

        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);
        assertEquals(Integer.class, ints.getClass().getComponentType());

        // ----- handling of null elements (allowed) -----
        Object[] withNull = ArrayUtilities.createArray((Object) null, "x");
        assertEquals(2, withNull.length);
        assertNull(withNull[0]);
        assertEquals("x", withNull[1]);

        // ----- null varargs array must return null (as per current implementation) -----
        String[] nullArray = ArrayUtilities.createArray((String[]) null);
        assertNull("When a null varargs array is supplied, createArray should return null", nullArray);
    }
}
