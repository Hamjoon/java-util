package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SDTest {

    @Test
    public void testReplace() {
        // Arrange: create a case‑insensitive map with two entries
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("KEYTWO", 2);

        // Act: replace the value for an existing key using a different case
        Integer previous = map.replace("keyone", 10);

        // Assert: the method returns the old value and the map now holds the new value
        assertEquals(Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(10), map.get("KeyOne"));
        assertEquals(Integer.valueOf(10), map.get("KEYONE"));
        assertEquals(Integer.valueOf(10), map.get("keyone"));

        // Act: attempt to replace a value for a key that is not present
        Integer missing = map.replace("nonexistent", 5);

        // Assert: replace returns null and the map is unchanged
        assertNull(missing);
        assertFalse(map.containsKey("nonexistent"));
        assertEquals(2, map.size());
        // Existing entries remain untouched
        assertEquals(Integer.valueOf(10), map.get("KeyOne"));
        assertEquals(Integer.valueOf(2), map.get("keytwo"));
    }
}
