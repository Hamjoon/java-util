package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_STest {

    @Test
    public void testDeepEquals() {
        // both null – should be equal
        assertTrue(DeepEquals.deepEquals(null, null));

        // one null, one non‑null – should not be equal
        assertFalse(DeepEquals.deepEquals(null, new Object()));

        // primitive wrappers – equal and not equal cases
        assertTrue(DeepEquals.deepEquals(5, 5));
        assertFalse(DeepEquals.deepEquals(5, 6));

        // primitive arrays
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // collections (List)
        List<String> list1 = Arrays.asList("a", "b", "c");
        List<String> list2 = new ArrayList<>(list1);
        List<String> list3 = Arrays.asList("a", "b", "d");
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertFalse(DeepEquals.deepEquals(list1, list3));

        // maps containing nested structures (arrays, collections, other maps)
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", a1);
        map1.put("list", list1);
        map1.put("inner", Collections.singletonMap("key", "value")); // immutable is fine for map1

        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", a2);
        map2.put("list", list2);
        // use a mutable map for the inner entry so we can modify it later
        map2.put("inner", new HashMap<>(Collections.singletonMap("key", "value")));

        // identical nested content – should be equal
        assertTrue(DeepEquals.deepEquals(map1, map2));

        // mutate a deep value – now they should differ
        @SuppressWarnings("unchecked")
        Map<String, String> innerMap = (Map<String, String>) map2.get("inner");
        innerMap.put("key", "other");
        assertFalse(DeepEquals.deepEquals(map1, map2));
    }
}
