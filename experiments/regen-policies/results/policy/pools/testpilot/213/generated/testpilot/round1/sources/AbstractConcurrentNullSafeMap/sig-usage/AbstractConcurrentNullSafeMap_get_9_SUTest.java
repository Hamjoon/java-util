package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_get_9_SUTest {

    @Test
    public void testGet() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap.
        // CaseInsensitiveMap is a simple, well‑known subclass.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // 1. Normal put / get
        map.put("Key", "Value");
        assertEquals("Value", map.get("Key"));   // exact case
        assertEquals("Value", map.get("key"));   // lower case
        assertEquals("Value", map.get("KEY"));   // upper case

        // 2. Missing key returns null
        assertNull("Missing key should return null", map.get("missing"));

        // 3. Null key handling – AbstractConcurrentNullSafeMap is null‑safe,
        //    so a null key must not throw NPE and should simply return null.
        assertNull("Null key should return null", map.get(null));

        // 4. Verify that the map still contains the original entry after the above calls
        assertTrue("Map should still contain the original key", map.containsKey("Key"));
        assertEquals("Value should still be associated with the original key", "Value", map.get("Key"));
    }
}
