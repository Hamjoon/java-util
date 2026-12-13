package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SBUTest {

    @Test
    public void testRemove() {
        // The map is generic on key and value types. Use Object for the key type
        // so we can store both String and non‑String keys in the same map.
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();

        // Add entries with varying case in the keys
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");

        // Remove using a different case – should succeed and be case‑insensitive
        String removedValue = map.remove("keyone");
        assertEquals("value1", removedValue);
        assertFalse("KeyOne should no longer be present", map.containsKey("KEYONE"));
        assertFalse("KeyOne should no longer be present", map.containsKey("keyone"));

        // The other entry must still be present
        assertTrue("KEYTWO should still be present", map.containsKey("keytwo"));

        // Remove a non‑String key – should delegate to the underlying map unchanged
        map.put(123, "intValue");
        String removedInt = map.remove(123);
        assertEquals("intValue", removedInt);
        assertFalse("Integer key should be removed", map.containsKey(123));

        // Removing a non‑existent key should return null
        assertNull("Removing a missing key must return null", map.remove("nonexistent"));
    }
}
