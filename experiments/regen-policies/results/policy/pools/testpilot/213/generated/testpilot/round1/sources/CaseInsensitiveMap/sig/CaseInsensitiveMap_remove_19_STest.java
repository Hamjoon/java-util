package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_STest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);

        // Act & Assert: remove using a different case for the key – should succeed
        boolean removed = map.remove("keyone", 1);
        assertTrue("Entry with key 'KeyOne' and value 1 should be removed", removed);
        assertFalse("Map should no longer contain the key 'KeyOne'", map.containsKey("KeyOne"));
        assertNull("Value for removed key should be null", map.get("keyone"));

        // Act & Assert: attempt to remove with correct key but wrong value – should fail
        boolean notRemoved = map.remove("KEYTWO", 3);
        assertFalse("Removal should fail when the supplied value does not match", notRemoved);
        assertTrue("Map should still contain the key 'KEYTWO'", map.containsKey("KEYTWO"));
        assertEquals("Existing value must remain unchanged", Integer.valueOf(2), map.get("keytwo"));

        // Act & Assert: attempt to remove a non‑existent key – should fail
        boolean nonExisting = map.remove("nonexistent", 0);
        assertFalse("Removal should fail for a key that is not present", nonExisting);
        assertEquals("Map size should remain unchanged", 1, map.size());
    }
}
