package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SDTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with mixed‑case String keys and a non‑String key
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put(3, 3); // non‑String key

        // Act & Assert: removal succeeds when key matches case‑insensitively and value matches
        boolean removed = map.remove("keyone", 1);
        assertTrue("Removal should succeed for case‑insensitive key with matching value", removed);
        assertFalse("Map should no longer contain the key after removal (original case)", map.containsKey("KeyOne"));
        assertFalse("Map should no longer contain the key after removal (different case)", map.containsKey("keyone"));

        // Act & Assert: removal fails when the value does not match, even if the key matches case‑insensitively
        boolean notRemoved = map.remove("keytwo", 99);
        assertFalse("Removal should fail when the supplied value does not match the stored value", notRemoved);
        assertTrue("Map should still contain the key after a failed removal", map.containsKey("KEYTWO"));

        // Act & Assert: non‑String keys are handled case‑sensitively (exact match required)
        boolean intRemoved = map.remove(3, 3);
        assertTrue("Removal should succeed for a non‑String key with matching value", intRemoved);
        assertFalse("Map should no longer contain the integer key after removal", map.containsKey(3));
    }
}
