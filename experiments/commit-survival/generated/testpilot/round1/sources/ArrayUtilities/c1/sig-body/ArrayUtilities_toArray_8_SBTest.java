package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Test with a List<String>
        List<String> stringList = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = ArrayUtilities.toArray(String.class, stringList);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, stringArray);
        assertEquals(String[].class, stringArray.getClass());

        // Test with a List<Integer>
        List<Integer> intList = new ArrayList<>(Arrays.asList(10, 20, 30));
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, intList);
        assertArrayEquals(new Integer[]{10, 20, 30}, intArray);
        assertEquals(Integer[].class, intArray.getClass());

        // Test with an empty collection
        List<Double> emptyList = Collections.emptyList();
        Double[] emptyArray = ArrayUtilities.toArray(Double.class, emptyList);
        assertEquals(0, emptyArray.length);
        assertEquals(Double[].class, emptyArray.getClass());
    }
}
