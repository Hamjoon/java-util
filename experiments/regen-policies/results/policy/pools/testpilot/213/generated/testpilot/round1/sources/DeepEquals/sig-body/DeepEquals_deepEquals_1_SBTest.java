package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link DeepEquals#deepEquals(Object, Object)}.
 */
public class DeepEquals_deepEquals_1_SBTest {

    @Test
    public void testDeepEquals() {
        // null handling
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "non‑null"));

        // primitive wrappers / simple values
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));

        // primitive arrays
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // nested collections and maps
        List<Object> list1 = new ArrayList<>();
        list1.add("x");
        list1.add(Arrays.asList(1, 2));

        Map<String, Object> map1 = new HashMap<>();
        map1.put("list", list1);
        map1.put("num", 42);

        List<Object> list2 = new ArrayList<>();
        list2.add("x");
        list2.add(Arrays.asList(1, 2));

        Map<String, Object> map2 = new HashMap<>();
        map2.put("list", list2);
        map2.put("num", 42);

        assertTrue(DeepEquals.deepEquals(map1, map2));

        // change a value – should no longer be equal
        map2.put("num", 43);
        assertFalse(DeepEquals.deepEquals(map1, map2));

        // cyclic references – should be handled without StackOverflowError
        Map<String, Object> cyc1 = new HashMap<>();
        cyc1.put("self", cyc1);

        Map<String, Object> cyc2 = new HashMap<>();
        cyc2.put("self", cyc2);

        assertTrue(DeepEquals.deepEquals(cyc1, cyc2));
    }
}
