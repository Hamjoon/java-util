package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SUTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with case‑insensitive keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("ThReE", 3);

        // Act & Assert: remove with a key that differs only in case and a matching value
        assertTrue("remove should succeed when key (case‑insensitive) and value match",
                map.remove("keyone", 1));
        assertFalse("KeyOne should no longer be present after successful removal",
                map.containsKey("KeyOne"));
        assertEquals("Map size should be reduced after removal", 2, map.size());

        // Act & Assert: attempt to remove with correct key (different case) but wrong value
        assertFalse("remove should fail when the supplied value does not match",
                map.remove("KeYtWo", 99));
        assertTrue("Key should still be present after failed removal", map.containsKey("KEYTWO"));
        assertEquals("Value associated with KEYTWO must remain unchanged",
                Integer.valueOf(2), map.get("keytwo"));

        // Act & Assert: now remove the remaining entry with the correct value
        assertTrue("remove should succeed when key (case‑insensitive) and value match",
                map.remove("KeYtWo", 2));
        assertFalse("KEYTWO should no longer be present after successful removal",
                map.containsKey("KEYTWO"));
        assertEquals("Map size should be 1 after removing KEYTWO", 1, map.size());

        // Act & Assert: remove the last entry using exact case and correct value
        assertTrue("remove should succeed with exact case and matching value",
                map.remove("ThReE", 3));
        assertTrue("Map should be empty after all removals", map.isEmpty());
    }
}
