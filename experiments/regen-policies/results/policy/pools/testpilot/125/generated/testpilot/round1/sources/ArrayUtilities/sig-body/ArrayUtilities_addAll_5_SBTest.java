package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ArrayUtilities_addAll_5_SBTest {

    @Test
    public void testAddAll() {
        // 1. Normal concatenation of two non‑null arrays
        Integer[] a1 = new Integer[]{1, 2, 3};
        Integer[] a2 = new Integer[]{4, 5};
        Integer[] result = ArrayUtilities.addAll(a1, a2);
        assertNotNull("Result should not be null", result);
        assertEquals("Result length should be sum of inputs", a1.length + a2.length, result.length);
        assertArrayEquals("Elements should be concatenated in order", new Integer[]{1, 2, 3, 4, 5}, result);

        // 2. First array is null – should return a shallow copy of the second array
        Integer[] copyFromSecond = ArrayUtilities.addAll(null, a2);
        assertNotNull("Result should not be null when first argument is null", copyFromSecond);
        assertArrayEquals("Result should equal the second array", a2, copyFromSecond);
        assertNotSame("Result should be a new array, not the same reference as the second array", a2, copyFromSecond);

        // 3. Second array is null – should return a shallow copy of the first array
        Integer[] copyFromFirst = ArrayUtilities.addAll(a1, null);
        assertNotNull("Result should not be null when second argument is null", copyFromFirst);
        assertArrayEquals("Result should equal the first array", a1, copyFromFirst);
        assertNotSame("Result should be a new array, not the same reference as the first array", a1, copyFromFirst);

        // 4. Both arrays are null – should return null (shallowCopy(null) returns null)
        Integer[] bothNull = ArrayUtilities.addAll(null, null);
        assertNull("Result should be null when both arguments are null", bothNull);
    }
}
