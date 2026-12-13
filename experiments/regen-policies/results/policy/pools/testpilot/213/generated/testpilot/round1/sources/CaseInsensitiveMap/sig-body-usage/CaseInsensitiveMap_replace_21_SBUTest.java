package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SBUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a known entry.
        Map<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 10);
        map.put("AnotherKey", 20);

        // 1. Replace using a key that differs only in case.
        //    The method should replace the existing value and return the old value.
        Integer old = map.replace("keyone", 100);
        assertEquals("replace should return the previous value", Integer.valueOf(10), old);
        assertEquals("value should be updated for case‑insensitive key", Integer.valueOf(100), map.get("KEYONE"));
        assertEquals("size must stay unchanged after replace", 2, map.size());

        // 2. Replace with a null value – allowed by the underlying map.
        old = map.replace("anotherkey", null);
        assertEquals("replace should return the previous non‑null value", Integer.valueOf(20), old);
        assertTrue("map should contain the key after replacing with null", map.containsKey("AnotherKey"));
        assertNull("value should now be null", map.get("anotherkey"));

        // 3. Attempt to replace a key that is not present.
        //    The method must return null and must not add a new entry.
        old = map.replace("missingKey", 999);
        assertNull("replace on absent key should return null", old);
        assertFalse("map must not contain the missing key after replace", map.containsKey("missingKey"));
        assertEquals("size must remain unchanged after failed replace", 2, map.size());

        // 4. Verify that the map remains case‑insensitive for subsequent operations.
        map.put("MiXeD", 42);
        assertEquals(Integer.valueOf(42), map.get("mixed"));
        old = map.replace("MIXED", 84);
        assertEquals(Integer.valueOf(42), old);
        assertEquals(Integer.valueOf(84), map.get("mixed"));
    }
}
