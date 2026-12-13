package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_createArray_4_SBTest {

    @Test
    public void testCreateArray() {
        // 1. Verify that the returned array contains the supplied elements in order.
        Integer[] intArray = ArrayUtilities.createArray(1, 2, 3);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArray);

        // 2. When an existing array is passed as the sole var‑args argument,
        //    the method should return the same array instance (no copy is made).
        String[] original = new String[]{"alpha", "beta"};
        String[] returned = ArrayUtilities.createArray(original);
        assertSame("The returned array should be the same instance as the supplied array", original, returned);

        // 3. Passing a null array reference should result in a null return value.
        String[] nullResult = ArrayUtilities.createArray((String[]) null);
        assertNull("Passing a null var‑args array should return null", nullResult);
    }
}
