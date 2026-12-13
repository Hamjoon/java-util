package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_SBDUTest {

    @Test
    public void testContainsKey() {
        // Create a raw CaseInsensitiveMap so we can store both String and non‑String keys
        CaseInsensitiveMap map = new CaseInsensitiveMap();

        // Populate the map with a mix of keys
        map.put("HelloWorld", "value1");   // String key
        map.put("AnotherKey", "value2");   // String key
        map.put(42, "answer");             // Non‑String key (Integer)

        // --- String keys should be case‑insensitive ---
        assertTrue("containsKey should find key regardless of case (lower)", map.containsKey("helloworld"));
        assertTrue("containsKey should find key regardless of case (upper)", map.containsKey("HELLOWORLD"));
        assertTrue("containsKey should find key regardless of mixed case", map.containsKey("HeLlOwOrLd"));
        assertFalse("containsKey should return false for a non‑existent string key", map.containsKey("missing"));

        // --- Non‑String keys should be handled normally ---
        assertTrue("containsKey should find an existing non‑String key", map.containsKey(42));
        assertFalse("containsKey should return false for a non‑existent non‑String key", map.containsKey(99));

        // --- Null handling (the implementation returns false for null) ---
        assertFalse("containsKey should return false for null key", map.containsKey(null));
    }
}
