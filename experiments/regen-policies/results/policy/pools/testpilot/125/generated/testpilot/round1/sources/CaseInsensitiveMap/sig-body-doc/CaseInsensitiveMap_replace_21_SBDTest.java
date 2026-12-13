package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SBDTest {

    @Test
    public void testReplace() {
        // Arrange: create a case‑insensitive map and put an entry with mixed case key
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Act: replace the value using a different case for the key
        Integer previous = map.replace("kEy", 2);

        // Assert: replace should return the old value
        assertEquals(Integer.valueOf(1), previous);
        // The new value must be stored and retrievable with any case variation
        assertEquals(Integer.valueOf(2), map.get("KEY"));
        assertEquals(Integer.valueOf(2), map.get("key"));
        assertEquals(Integer.valueOf(2), map.get("KeY"));

        // Act: attempt to replace a non‑existent key
        Integer missingPrev = map.replace("Absent", 99);

        // Assert: replace should return null and must not add the key to the map
        assertNull(missingPrev);
        assertFalse(map.containsKey("Absent"));
        assertNull(map.get("absent"));
    }
}
