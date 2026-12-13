package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_9_STest {

    @Test
    public void testRemove() {
        // Arrange: create a map with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        map.put("keyThree", "value3");

        // Pre‑condition checks
        assertEquals(3, map.size());
        assertTrue(map.containsKey("keyone"));
        assertTrue(map.containsKey("keytwo"));
        assertTrue(map.containsKey("KEYTHREE"));

        // Act: remove using a different case
        String removed = map.remove("kEyOnE");

        // Assert: correct value is returned and key is gone (case‑insensitively)
        assertEquals("value1", removed);
        assertFalse(map.containsKey("keyone"));
        assertFalse(map.containsKey("KEYONE"));
        assertEquals(2, map.size());

        // Act: remove a key that does not exist
        String notPresent = map.remove("nonexistent");

        // Assert: removal of absent key returns null and map unchanged
        assertNull(notPresent);
        assertEquals(2, map.size());

        // Act: remove another key using a different case
        String removedTwo = map.remove("keYtWo");

        // Assert: correct value and map size update
        assertEquals("value2", removedTwo);
        assertFalse(map.containsKey("keytwo"));
        assertEquals(1, map.size());

        // Act & Assert: removing null should behave like a normal map (return null, no change)
        String nullRemoved = map.remove(null);
        assertNull(nullRemoved);
        assertEquals(1, map.size());
    }
}
