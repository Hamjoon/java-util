package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_createArray_4_SBDTest {

    @Test
    public void testCreateArray() {
        // 1. Passing an existing array should return the same instance (no copy is made)
        Integer[] source = new Integer[]{1, 2, 3};
        Integer[] returnedFromExisting = ArrayUtilities.createArray(source);
        assertSame("When an existing array is supplied, the method must return the same reference",
                source, returnedFromExisting);
        assertArrayEquals("The contents must be identical", source, returnedFromExisting);

        // 2. Creating an array from var‑args literals
        String[] literals = ArrayUtilities.createArray("apple", "banana", "cherry");
        assertNotNull("Resulting array must not be null", literals);
        assertEquals("Array length must match number of arguments", 3, literals.length);
        assertThat("Array contents must be in the supplied order",
                literals, Matchers.arrayContaining("apple", "banana", "cherry"));

        // 3. Null elements are allowed and preserved
        String[] withNull = ArrayUtilities.createArray((String) null, "foo");
        assertEquals("Array length with a null element", 2, withNull.length);
        assertNull("First element should be null", withNull[0]);
        assertEquals("Second element should be 'foo'", "foo", withNull[1]);

        // 4. Empty var‑args produce an empty array (not null)
        Object[] empty = ArrayUtilities.createArray();
        assertNotNull("Empty call must return a non‑null array", empty);
        assertEquals("Empty array must have length 0", 0, empty.length);
    }
}
