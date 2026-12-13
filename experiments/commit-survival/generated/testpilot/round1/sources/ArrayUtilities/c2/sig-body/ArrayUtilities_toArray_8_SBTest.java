package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class ArrayUtilities_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // 1. Normal non‑empty collection of Integers
        List<Integer> ints = Arrays.asList(10, 20, 30);
        Integer[] intArray = ArrayUtilities.toArray(Integer.class, ints);
        assertNotNull(intArray);
        assertEquals(ints.size(), intArray.length);
        assertArrayEquals(ints.toArray(new Integer[0]), intArray);
        // component type must be exactly Integer.class
        assertThat(intArray.getClass().getComponentType(), Matchers.sameInstance(Integer.class));

        // 2. Empty collection of Strings
        List<String> empty = Collections.emptyList();
        String[] strArray = ArrayUtilities.toArray(String.class, empty);
        assertNotNull(strArray);
        assertEquals(0, strArray.length);
        assertThat(strArray.getClass().getComponentType(), Matchers.sameInstance(String.class));

        // 3. Collection containing nulls and heterogeneous objects
        List<Object> mixed = new ArrayList<>();
        mixed.add("hello");
        mixed.add(null);
        mixed.add(42);
        Object[] objArray = ArrayUtilities.toArray(Object.class, mixed);
        assertEquals(3, objArray.length);
        assertEquals("hello", objArray[0]);
        assertNull(objArray[1]);
        assertEquals(42, objArray[2]);
    }
}
