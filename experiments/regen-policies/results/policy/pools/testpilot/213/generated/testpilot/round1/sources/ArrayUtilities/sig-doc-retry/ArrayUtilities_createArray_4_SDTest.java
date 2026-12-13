package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SDTest {

    @Test
    public void testCreateArray() {
        // ----- Normal usage with Strings -----
        String[] strings = ArrayUtilities.createArray("apple", "banana", "cherry");
        assertNotNull("Resulting array should not be null", strings);
        assertEquals("Array length should match number of arguments", 3, strings.length);
        assertArrayEquals("Array contents should match the supplied elements",
                new String[]{"apple", "banana", "cherry"}, strings);

        // ----- Normal usage with Integers (generic type inference) -----
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3, 4);
        assertArrayEquals("Integer array should contain the supplied values",
                new Integer[]{1, 2, 3, 4}, ints);

        // ----- Handling of null elements (null should be preserved) -----
        String[] withNull = ArrayUtilities.createArray("first", null, "last");
        assertEquals("Array length should include null element", 3, withNull.length);
        assertEquals("First element should be 'first'", "first", withNull[0]);
        assertNull("Second element should be null", withNull[1]);
        assertEquals("Third element should be 'last'", "last", withNull[2]);

        // ----- Null varargs array should result in a null array (no exception) -----
        String[] nullResult = ArrayUtilities.<String>createArray((String[]) null);
        assertNull("Result should be null when passing a null varargs array", nullResult);
    }
}
