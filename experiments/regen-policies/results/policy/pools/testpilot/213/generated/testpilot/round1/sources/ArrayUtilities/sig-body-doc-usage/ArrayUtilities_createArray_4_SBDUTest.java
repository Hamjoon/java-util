package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SBDUTest {

    @Test
    public void testCreateArray() {
        // ----- normal usage with Strings -----
        String[] strings = ArrayUtilities.createArray("a", "b", "c");
        assertArrayEquals(new String[]{"a", "b", "c"}, strings);
        assertEquals(3, strings.length);
        assertEquals("a", strings[0]);
        assertEquals("c", strings[2]);

        // ----- normal usage with Integers -----
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);
        assertEquals(Integer.valueOf(2), ints[1]);

        // ----- handling of null elements (they should be preserved) -----
        String[] withNull = ArrayUtilities.createArray("x", null, "y");
        assertEquals(3, withNull.length);
        assertEquals("x", withNull[0]);
        assertNull(withNull[1]);
        assertEquals("y", withNull[2]);

        // ----- passing a null var‑args array must throw NullPointerException -----
        try {
            // Explicit generic invocation to force a null var‑args array
            ArrayUtilities.<String>createArray((String[]) null);
            fail("Expected NullPointerException when passing a null var‑args array");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
