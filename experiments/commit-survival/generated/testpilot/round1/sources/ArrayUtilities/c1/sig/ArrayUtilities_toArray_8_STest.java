package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_STest {

    @Test
    public void testToArray() {
        // Normal conversion to a matching array type
        List<String> strings = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, strings);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, stringArray);

        // Empty collection should yield an empty array of the requested component type
        List<Integer> emptyList = Collections.emptyList();
        Integer[] emptyArray = ArrayUtilities.toArray(Integer.class, emptyList);
        assertNotNull(emptyArray);
        assertEquals(0, emptyArray.length);

        // Conversion to a super‑type array (Integer → Number)
        List<Integer> ints = Arrays.asList(1, 2, 3);
        Number[] numberArray = ArrayUtilities.toArray(Number.class, ints);
        assertArrayEquals(new Number[]{1, 2, 3}, numberArray);

        // Verify that the returned array is a copy – changes to the source collection do not affect it
        ints.set(0, 99);
        assertEquals(Integer.valueOf(1), numberArray[0]);
    }
}
