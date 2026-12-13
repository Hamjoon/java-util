package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);
        assertEquals(2, map.size());

        // Act: remove using a different case
        Integer removed = map.remove("keyone");

        // Assert: correct value returned and key is no longer present (case‑insensitive)
        assertEquals(Integer.valueOf(1), removed);
        assertFalse(map.containsKey("KEYONE"));
        assertEquals(1, map.size());

        // Act: attempt to remove a key that does not exist
        Integer missing = map.remove("nonexistent");

        // Assert: null is returned and map size is unchanged
        assertNull(missing);
        assertEquals(1, map.size());

        // Act: remove the remaining entry with a different case
        Integer removedSecond = map.remove("keytwo");

        // Assert: correct value returned and map is now empty
        assertEquals(Integer.valueOf(2), removedSecond);
        assertTrue(map.isEmpty());
    }
}
