package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_STest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        map.put("ThReE", 3);

        // Act & Assert: remove using a different case and verify the returned value
        Integer removed = map.remove("keyone");
        assertEquals("remove should return the previous value associated with the key (case‑insensitive)",
                     Integer.valueOf(1), removed);

        // The key should no longer be present, regardless of case
        assertFalse("Map should not contain the removed key in any case",
                    map.containsKey("KEYONE"));
        assertFalse("Map should not contain the removed key in any case",
                    map.containsKey("keyone"));

        // Size should have decreased by one
        assertEquals("Map size should reflect the removal", 2, map.size());

        // Removing a key that does not exist should return null and leave the map unchanged
        Integer notFound = map.remove("doesNotExist");
        assertNull("Removing a non‑existent key should return null", notFound);
        assertEquals("Map size should remain unchanged after removing a non‑existent key", 2, map.size());

        // Additional case: remove another key with different case
        Integer removedTwo = map.remove("kEyTwO");
        assertEquals(Integer.valueOf(2), removedTwo);
        assertFalse(map.containsKey("KEYTWO"));
        assertEquals(1, map.size());

        // Finally, clear the map and ensure remove on an empty map returns null
        map.clear();
        assertTrue(map.isEmpty());
        assertNull(map.remove("anyKey"));
    }
}
