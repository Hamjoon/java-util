package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_SUTest {

    @Test
    public void testGet() {
        // Create an empty map and put entries with mixed‑case keys
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "ValueOne");
        map.put("KEYTWO", 123);

        // Retrieval should be case‑insensitive
        assertEquals("ValueOne", map.get("keyone"));
        assertEquals("ValueOne", map.get("KEYONE"));
        assertEquals(123, map.get("keytwo"));
        assertEquals(123, map.get("KeYtWo"));

        // Non‑existent key should return null
        assertNull(map.get("nonexistent"));

        // Null key should also return null (no NPE)
        assertNull(map.get(null));

        // Construct a CaseInsensitiveMap from an existing map and verify case‑insensitivity
        Map<String, Object> source = Map.of("Name", "John", "AGE", 30);
        CaseInsensitiveMap<String, Object> copy = new CaseInsensitiveMap<>(source);
        assertEquals("John", copy.get("name"));
        assertEquals(30, copy.get("age"));
    }
}
