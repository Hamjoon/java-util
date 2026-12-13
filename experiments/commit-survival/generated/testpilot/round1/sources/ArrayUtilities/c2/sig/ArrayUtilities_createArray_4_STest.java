package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_createArray_4_STest {

    @Test
    public void testCreateArray() {
        // Non‑empty array of Integers
        Integer[] intResult = ArrayUtilities.createArray(1, 2, 3);
        assertNotNull("Resulting array should not be null", intResult);
        assertEquals("Array length should match number of arguments", 3, intResult.length);
        assertArrayEquals("Array contents should match the supplied elements", new Integer[]{1, 2, 3}, intResult);

        // Array containing a null element
        String[] strResult = ArrayUtilities.createArray("a", null, "c");
        assertNotNull("Resulting array should not be null", strResult);
        assertEquals("Array length should match number of arguments", 3, strResult.length);
        assertEquals("First element should be 'a'", "a", strResult[0]);
        assertNull("Second element should be null", strResult[1]);
        assertEquals("Third element should be 'c'", "c", strResult[2]);

        // Empty array (no arguments)
        Object[] emptyResult = ArrayUtilities.createArray();
        assertNotNull("Resulting array should not be null", emptyResult);
        assertEquals("Array length should be zero when no arguments are supplied", 0, emptyResult.length);
    }
}
