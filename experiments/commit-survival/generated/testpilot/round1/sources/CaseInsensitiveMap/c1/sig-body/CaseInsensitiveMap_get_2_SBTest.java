package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_2_SBTest {

    @Test
    public void testGet() {
        // Create a CaseInsensitiveMap and populate it with String keys
        CaseInsensitiveMap<String> map = new CaseInsensitiveMap<>();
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
