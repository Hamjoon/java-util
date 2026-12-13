package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SDTest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        map.put("keyThree", "value3");

        // Remove using a different case – should succeed and return the previous value
        String removed = map.remove("kEyOnE");
        assertEquals("value1", removed);
        // The key should no longer be present, regardless of case
        assertFalse(map.containsKey("KEYONE"));
        assertFalse(map.containsKey("keyone"));
        // Size must have decreased by one
        assertEquals(2, map.size());

        // Attempt to remove a key that does not exist – should return null and leave size unchanged
        String notRemoved = map.remove("nonexistent");
        assertNull(notRemoved);
        assertEquals(2, map.size());

        // Verify that null keys are handled like a normal map
        map.put(null, "nullValue");
        assertEquals(3, map.size());
        String nullRemoved = map.remove(null);
        assertEquals("nullValue", nullRemoved);
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
    }
}
