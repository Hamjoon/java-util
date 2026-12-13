package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SBUTest {

    @Test
    public void testToArray() {
        // 1. Normal list with a null element
        List<String> list = Arrays.asList("alpha", "beta", null, "gamma");
        String[] result = ArrayUtilities.toArray(String.class, list);
        assertNotNull("Resulting array should not be null", result);
        assertEquals("Array length should match collection size", 4, result.length);
        assertArrayEquals("Array contents should preserve order and nulls",
                new String[]{"alpha", "beta", null, "gamma"}, result);
        assertTrue("Array type must be String[]", result.getClass() == String[].class);

        // 2. Empty collection
        List<Integer> empty = Collections.emptyList();
        Integer[] emptyResult = ArrayUtilities.toArray(Integer.class, empty);
        assertNotNull("Empty result array should not be null", emptyResult);
        assertEquals("Empty array length should be 0", 0, emptyResult.length);
        assertTrue("Empty array type must be Integer[]", emptyResult.getClass() == Integer[].class);

        // 3. Verify that the returned array is a shallow copy (modifications to the source after conversion do not affect the array)
        List<String> mutable = new ArrayList<>(Arrays.asList("x", "y"));
        String[] beforeChange = ArrayUtilities.toArray(String.class, mutable);
        mutable.add("z"); // modify source collection
        assertEquals("Array length should remain unchanged after source modification", 2, beforeChange.length);
        assertArrayEquals("Array contents should remain as they were at conversion time",
                new String[]{"x", "y"}, beforeChange);
    }
}
