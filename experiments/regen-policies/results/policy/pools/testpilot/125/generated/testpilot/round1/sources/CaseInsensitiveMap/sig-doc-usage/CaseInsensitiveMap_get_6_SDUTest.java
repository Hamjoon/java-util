package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class CaseInsensitiveMap_get_6_SDUTest {

    @Test
    public void testGet() {
        // Basic put / get with case‑insensitivity
        CaseInsensitiveMap<String, Object> map = new CaseInsensitiveMap<>();
        map.put("Key", "Value");
        map.put("Another", 123);
        map.put("Number", 42);

        // Retrieval with different capitalisations
        assertEquals("Value", map.get("key"));
        assertEquals("Value", map.get("KEY"));
        assertEquals(123, map.get("another"));
        assertEquals(123, map.get("AnOtHeR"));
        assertEquals(42, map.get("NUMBER"));
        assertEquals(42, map.get("number"));

        // Missing key returns null
        assertNull(map.get("missing"));

        // Null key returns null (no NPE)
        assertNull(map.get(null));

        // Non‑String key is treated normally (not found)
        assertNull(map.get(5));

        // Construction from an existing map preserves case‑insensitivity
        Map<String, Object> source = new HashMap<>();
        source.put("Name", "John");
        source.put("AGE", 30);
        CaseInsensitiveMap<String, Object> copy = new CaseInsensitiveMap<>(source);

        assertEquals("John", copy.get("name"));
        assertEquals("John", copy.get("NAME"));
        assertEquals(30, copy.get("age"));
        assertEquals(30, copy.get("Age"));
        // Original case still works
        assertEquals("John", copy.get("Name"));
        assertEquals(30, copy.get("AGE"));
    }
}
