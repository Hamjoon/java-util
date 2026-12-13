package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SDTest {

    @Test
    public void testCreateArray() {
        // Simple case: verify that the returned array contains the supplied elements in order
        String[] strings = ArrayUtilities.createArray("apple", "banana", "cherry");
        assertArrayEquals(new String[]{"apple", "banana", "cherry"}, strings);

        // Include a null element and verify that it is preserved in the resulting array
        Integer[] integers = ArrayUtilities.createArray(1, null, 3);
        assertEquals(3, integers.length);
        assertEquals(Integer.valueOf(1), integers[0]);
        assertNull(integers[1]);
        assertEquals(Integer.valueOf(3), integers[2]);

        // Verify that passing a null var‑args array returns null (the current contract of ArrayUtilities.createArray)
        String[] nullResult = ArrayUtilities.createArray((String[]) null);
        assertNull("When a null var‑args array is supplied, createArray should return null", nullResult);
    }
}
