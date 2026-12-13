package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_get_6_SDTest {

    @Test
    public void testGet() {
        // Create a raw map so we can insert both String and non‑String keys.
        CaseInsensitiveMap map = new CaseInsensitiveMap();

        // Populate with a mixed set of keys.
        map.put("Hello", "world");
        map.put("TeSt", "case");
        map.put(42, "answer");
        map.put("MiXeD", "value");

        // Verify case‑insensitive look‑ups for String keys.
        assertEquals("world", map.get("hello"));
        assertEquals("world", map.get("HELLO"));
        assertEquals("case", map.get("test"));
        assertEquals("case", map.get("TEST"));
        assertEquals("value", map.get("mixed"));
        assertEquals("value", map.get("MIXED"));

        // Verify that non‑String keys are handled normally (no case conversion).
        assertEquals("answer", map.get(42));
        assertNull(map.get(43)); // absent numeric key

        // Verify that a missing key returns null.
        assertNull(map.get("nonexistent"));
    }
}
