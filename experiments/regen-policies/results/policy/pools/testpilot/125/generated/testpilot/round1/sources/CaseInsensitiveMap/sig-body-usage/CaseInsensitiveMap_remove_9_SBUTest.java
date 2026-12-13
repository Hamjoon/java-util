package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SBUTest {

    @Test
    public void testRemove() {
        // Create a map and add entries with varying case in the keys
        CaseInsensitiveMap<String> map = new CaseInsensitiveMap<>();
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
        Object removedInt = map.remove(123);
        assertEquals("intValue", removedInt);
        assertFalse("Integer key should be removed", map.containsKey(123));

        // Removing a non‑existent key should return null
        assertNull("Removing a missing key must return null", map.remove("nonexistent"));
    }
}
