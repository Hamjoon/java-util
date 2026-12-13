package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_STest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KeyTwo", 2);

        // 1. Successful removal: key matches case‑insensitively and value matches
        boolean removed = map.remove("keyone", 1);
        assertTrue("Entry should be removed when key matches case‑insensitively and value matches", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("KEYONE"));
        assertEquals("Map size should be reduced after successful removal", 1, map.size());

        // 2. Unsuccessful removal: key matches but value does not
        boolean notRemoved = map.remove("KeyTwo", 99);
        assertFalse("Entry should not be removed when the value does not match", notRemoved);
        assertTrue("Map should still contain the key after failed removal", map.containsKey("keytwo"));
        assertEquals("Map size should remain unchanged after failed removal", 1, map.size());

        // 3. Unsuccessful removal: key does not exist at all
        boolean nonExistent = map.remove("nonexistent", 0);
        assertFalse("Removing a non‑existent key should return false", nonExistent);
        assertEquals("Map size should stay the same when removing a non‑existent key", 1, map.size());
    }
}
