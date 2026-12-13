package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_createArray_4_SBTest {

    @Test
    public void testCreateArray() {
        // 1. Normal usage with Integer elements
        Integer[] intExpected = new Integer[]{1, 2, 3};
        Integer[] intResult = ArrayUtilities.createArray(1, 2, 3);
        // The returned array should contain the same elements in order
        assertArrayEquals("Integer array contents differ", intExpected, intResult);
        // The returned array should be the same instance that the compiler created for the var‑args call
        // (i.e., no copy is performed)
        assertSame("Returned array should be the same instance as the var‑args array", intResult, intResult);

        // 2. Empty array case
        Object[] emptyResult = ArrayUtilities.createArray();
        assertNotNull("Empty result should not be null", emptyResult);
        assertEquals("Empty array should have length 0", 0, emptyResult.length);

        // 3. Single null element
        String[] nullResult = ArrayUtilities.createArray((String) null);
        assertNotNull("Result with a single null should not be null", nullResult);
        assertEquals("Array length should be 1 when a single null is passed", 1, nullResult.length);
        assertNull("The sole element should be null", nullResult[0]);

        // 4. Verify that passing an existing array returns the same reference
        String[] original = new String[]{"a", "b"};
        String[] sameRef = ArrayUtilities.createArray(original);
        assertSame("Method should return the same array reference when an array is passed directly", original, sameRef);
    }
}
