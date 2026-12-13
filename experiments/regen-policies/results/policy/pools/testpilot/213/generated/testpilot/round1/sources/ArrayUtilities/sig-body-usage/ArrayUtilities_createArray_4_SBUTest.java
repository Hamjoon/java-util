package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SBUTest {

    @Test
    public void testCreateArray() {
        // ----- non‑empty varargs -----
        String a = "a";
        String b = "b";
        String[] result = ArrayUtilities.createArray(a, b);
        assertNotNull("Resulting array should not be null", result);
        assertEquals("Array length should match number of arguments", 2, result.length);
        assertSame("First element should be the same instance as the argument", a, result[0]);
        assertSame("Second element should be the same instance as the argument", b, result[1]);

        // ----- passing an existing array as the varargs argument -----
        String[] source = new String[] { "x", "y" };
        String[] returned = ArrayUtilities.createArray(source);
        // The method returns the exact array passed in when an array is supplied.
        assertSame("When an array is supplied, the same reference should be returned", source, returned);

        // ----- empty varargs -----
        Object[] empty = ArrayUtilities.createArray();
        assertNotNull("Empty array should not be null", empty);
        assertEquals("Empty array should have length 0", 0, empty.length);

        // ----- varargs containing a single null element -----
        Integer[] withNull = ArrayUtilities.createArray((Integer) null);
        assertNotNull("Array containing null should not be null", withNull);
        assertEquals("Array length should be 1 when a single null is passed", 1, withNull.length);
        assertNull("The sole element should be null", withNull[0]);
    }
}
