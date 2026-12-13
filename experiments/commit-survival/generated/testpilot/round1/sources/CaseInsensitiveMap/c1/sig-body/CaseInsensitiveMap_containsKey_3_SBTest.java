package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap and populate it with a String key and a non‑String key
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put("TeStKey", "value1");
        map.put(42, "value2");

        // ---- String key handling (case‑insensitive) ----
        // Exact case
        assertTrue("Map should contain the exact key", map.containsKey("TeStKey"));
        // Different case variations
        assertTrue("Map should be case‑insensitive (lowercase)", map.containsKey("testkey"));
        assertTrue("Map should be case‑insensitive (uppercase)", map.containsKey("TESTKEY"));
        assertTrue("Map should be case‑insensitive (mixed case)", map.containsKey("tEsTkEy"));
        // A different string that is not equal (ignoring case) must not be found
        assertFalse("Different string should not be found", map.containsKey("testkeyx"));

        // ---- Non‑String key handling (delegated to underlying map) ----
        // Exact integer key
        assertTrue("Map should contain the integer key 42", map.containsKey(42));
        // Different integer key
        assertFalse("Map should not contain the integer key 43", map.containsKey(43));
        // Same numeric value but different type (e.g., Long) should not match
        assertFalse("Map should not match different key type", map.containsKey(42L));

        // ---- Null key handling ----
        // By default the map does not contain a null key
        assertFalse("Map should not contain null key when none was added", map.containsKey(null));
        // Add a null key and verify detection
        map.put(null, "nullValue");
        assertTrue("Map should contain null key after insertion", map.containsKey(null));
    }
}
