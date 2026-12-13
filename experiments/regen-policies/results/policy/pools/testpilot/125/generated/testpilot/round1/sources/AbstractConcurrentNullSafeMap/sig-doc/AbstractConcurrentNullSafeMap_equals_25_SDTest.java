package com.cedarsoftware.util;

import com.cedarsoftware.util.NullSafeConcurrentHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_SDTest {

    @Test
    public void testEquals() {
        // two maps with identical contents (including a null value)
        NullSafeConcurrentHashMap<String, String> map1 = new NullSafeConcurrentHashMap<>();
        map1.put("key1", "value1");
        map1.put("key2", null);

        NullSafeConcurrentHashMap<String, String> map2 = new NullSafeConcurrentHashMap<>();
        map2.put("key1", "value1");
        map2.put("key2", null);

        // reflexive
        assertTrue(map1.equals(map1));

        // symmetric and content‑based equality
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));

        // maps with different contents are not equal
        NullSafeConcurrentHashMap<String, String> map3 = new NullSafeConcurrentHashMap<>();
        map3.put("key1", "value1");
        map3.put("key2", "different");
        assertFalse(map1.equals(map3));

        // equality with a standard java.util.Map having the same entries
        java.util.HashMap<String, String> javaMap = new java.util.HashMap<>();
        javaMap.put("key1", "value1");
        javaMap.put("key2", null);
        assertTrue(map1.equals(javaMap));
        assertTrue(javaMap.equals(map1)); // HashMap's equals also works the other way

        // null comparison must be false
        assertFalse(map1.equals(null));

        // comparison with an unrelated type must be false
        assertFalse(map1.equals("some string"));
    }
}
