package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SBDUTest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);

        // Act & Assert: remove with a different case but matching value
        boolean removed = map.remove("keyone", 1);
        assertTrue("remove should succeed for case‑insensitive key with matching value", removed);
        assertFalse("map should no longer contain the removed key (any case)", map.containsKey("KeyOne"));
        assertEquals("map size should be 1 after successful removal", 1, map.size());

        // Act & Assert: attempt to remove with correct key (different case) but wrong value
        boolean notRemoved = map.remove("KEYTWO", 99);
        assertFalse("remove should fail when the supplied value does not match", notRemoved);
        assertTrue("original entry must still be present", map.containsKey("keyTwo"));
        assertEquals("map size should remain unchanged after failed removal", 1, map.size());

        // Act & Assert: attempt to remove a non‑existent key
        boolean nonExistent = map.remove("nonexistent", 0);
        assertFalse("remove should return false for a key that is not present", nonExistent);
        assertEquals("map size should stay the same after trying to remove a missing key", 1, map.size());
    }
}
