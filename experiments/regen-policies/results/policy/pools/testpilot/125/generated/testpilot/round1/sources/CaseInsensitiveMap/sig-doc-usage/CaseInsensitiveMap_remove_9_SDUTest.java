package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SDUTest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        map.put("keyThree", "value3");

        // Act & Assert: remove using a different case than the original key
        String removed = map.remove("kEyOnE");
        assertEquals("value1", removed);
        assertFalse("Map should no longer contain the removed key (any case)",
                map.containsKey("keyone"));
        assertEquals(2, map.size());

        // Act & Assert: remove another key with a case variation
        removed = map.remove("keytwo");
        assertEquals("value2", removed);
        assertFalse(map.containsKey("KEYTWO"));
        assertEquals(1, map.size());

        // Act & Assert: attempt to remove a key that does not exist
        removed = map.remove("nonexistent");
        assertNull("Removing a non‑existent key should return null", removed);
        assertEquals(1, map.size());

        // Act & Assert: remove the last remaining entry using exact case
        removed = map.remove("keyThree");
        assertEquals("value3", removed);
        assertTrue("Map should be empty after removing the last entry", map.isEmpty());
    }
}
