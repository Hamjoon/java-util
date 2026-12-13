package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SDTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with two entries using different capitalisations
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);

        // Act & Assert: remove using a different case for the key and the correct value
        boolean removed = map.remove("keyone", 1);
        assertTrue("Removal should succeed when key matches case‑insensitively and value matches", removed);
        assertFalse("Map should no longer contain the removed key (original case)", map.containsKey("KeyOne"));
        assertEquals("Map size should be reduced to 1 after successful removal", 1, map.size());

        // Act & Assert: attempt to remove with correct key (case‑insensitive) but wrong value
        boolean notRemoved = map.remove("keytwo", 99);
        assertFalse("Removal should fail when the supplied value does not match the stored value", notRemoved);
        assertTrue("Map should still contain the entry whose value was not removed", map.containsKey("KEYTWO"));
        assertEquals("Map size should remain unchanged after failed removal", 1, map.size());

        // Act & Assert: attempt to remove a non‑existent key
        boolean nonExistent = map.remove("nonexistent", 0);
        assertFalse("Removal should return false when the key does not exist", nonExistent);
        assertEquals("Map size should stay the same after trying to remove a non‑existent key", 1, map.size());
    }
}
