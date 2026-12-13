package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_put_8_SBDTest {

    @Test
    public void testPut() {
        // Create a fresh map
        Map<Object, Object> map = new CaseInsensitiveMap<>();

        // 1. Put a String key – should be stored case‑insensitively
        Object previous = map.put("Key", "value1");
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain one entry", 1, map.size());
        assertEquals("Retrieval should be case‑insensitive (lower)", "value1", map.get("key"));
        assertEquals("Retrieval should be case‑insensitive (upper)", "value1", map.get("KEY"));
        assertTrue("containsKey should be case‑insensitive", map.containsKey("KeY"));

        // 2. Put the same logical key with a different case – should replace the old value
        previous = map.put("kEy", "value2");
        assertEquals("Previous value should be returned on replacement", "value1", previous);
        assertEquals("Map size must stay at one after replacement", 1, map.size());
        assertEquals("New value should be visible with any case", "value2", map.get("KEY"));
        assertTrue("containsKey must still be true for any case", map.containsKey("key"));

        // 3. Non‑String key should behave like a normal map
        previous = map.put(42, "intValue");
        assertNull("First insertion of non‑String key should return null", previous);
        assertEquals("Map should now contain two entries", 2, map.size());
        assertEquals("Integer key retrieval must work", "intValue", map.get(42));
        assertTrue("containsKey must work for non‑String keys", map.containsKey(42));

        // 4. Ensure String case‑insensitivity does not affect non‑String keys
        assertNull("String version of integer key must not be found", map.get("42"));
        assertFalse("containsKey should be false for unrelated String key", map.containsKey("42"));
    }
}
