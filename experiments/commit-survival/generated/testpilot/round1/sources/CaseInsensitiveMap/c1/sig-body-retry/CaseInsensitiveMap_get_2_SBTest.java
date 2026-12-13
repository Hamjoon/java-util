package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_2_SBTest {

    @Test
    public void testGet() {
        // CaseInsensitiveMap expects two type parameters: key type and value type.
        // Use Object for the key type so we can store both String and non‑String keys.
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();

        // Populate with String keys
        map.put("KeyOne", "value1");
        map.put("AnotherKey", "value2");

        // Verify that look‑ups are case‑insensitive
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
        assertEquals("value2", map.get("anotherkey"));
        assertEquals("value2", map.get("ANOTHERKEY"));

        // Original case should still work
        assertEquals("value1", map.get("KeyOne"));
        assertEquals("value2", map.get("AnotherKey"));

        // Add a non‑String key and verify that it is handled by the underlying map unchanged
        map.put(123, "numeric");
        assertEquals("numeric", map.get(123));

        // A different non‑String key that was not added should return null
        assertNull(map.get(123L));
    }
}
