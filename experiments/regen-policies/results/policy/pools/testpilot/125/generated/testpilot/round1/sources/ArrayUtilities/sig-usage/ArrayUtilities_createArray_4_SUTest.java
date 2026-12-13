package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SUTest {

    @Test
    public void testCreateArray() {
        // ----- test with multiple String elements -----
        String[] strings = ArrayUtilities.createArray("alpha", "beta", "gamma");
        assertNotNull("Resulting array should not be null", strings);
        assertEquals("Array length should match number of arguments", 3, strings.length);
        assertArrayEquals("Array contents should match the supplied elements",
                new String[]{"alpha", "beta", "gamma"}, strings);
        assertEquals("Component type should be String", String.class,
                strings.getClass().getComponentType());

        // ----- test with a single Integer element -----
        Integer[] single = ArrayUtilities.createArray(Integer.valueOf(42));
        assertNotNull("Resulting array should not be null", single);
        assertEquals("Array length should be 1 for a single argument", 1, single.length);
        assertArrayEquals("Array should contain the single supplied Integer",
                new Integer[]{42}, single);
        assertEquals("Component type should be Integer", Integer.class,
                single.getClass().getComponentType());

        // ----- test with no arguments (empty array) -----
        Object[] empty = ArrayUtilities.createArray();
        assertNotNull("Empty array should not be null", empty);
        assertEquals("Empty array should have length 0", 0, empty.length);
        // The implementation may return a shared constant; verify reference equality if that constant exists.
        if (ArrayUtilities.EMPTY_OBJECT_ARRAY != null) {
            assertSame("Empty array should be the shared constant when available",
                    ArrayUtilities.EMPTY_OBJECT_ARRAY, empty);
        }
    }
}
