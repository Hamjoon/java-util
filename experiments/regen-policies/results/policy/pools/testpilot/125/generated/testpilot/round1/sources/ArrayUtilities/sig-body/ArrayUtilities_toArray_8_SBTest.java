package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ArrayUtilities_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Test with a non‑empty Integer collection
        List<Integer> intList = Arrays.asList(1, 2, 3);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, intList);
        assertNotNull(intArray);
        assertEquals(3, intArray.length);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArray);
        assertEquals(Integer.class, intArray.getClass().getComponentType());

        // Test with a non‑empty String collection
        List<String> strList = new ArrayList<>();
        strList.add("alpha");
        strList.add("beta");
        String[] strArray = ArrayUtilities.toArray(String.class, strList);
        assertNotNull(strArray);
        assertEquals(2, strArray.length);
        assertArrayEquals(new String[]{"alpha", "beta"}, strArray);
        assertEquals(String.class, strArray.getClass().getComponentType());

        // Test with an empty collection
        List<Double> emptyList = Collections.emptyList();
        Double[] emptyArray = ArrayUtilities.toArray(Double.class, emptyList);
        assertNotNull(emptyArray);
        assertEquals(0, emptyArray.length);
        assertEquals(Double.class, emptyArray.getClass().getComponentType());
    }
}
