package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_STest {

    @Test
    public void testReplace() {
        // Arrange: create a case‑insensitive map and populate it with two entries
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("Another", 2);

        // Act: replace the value for an existing key using a different case
        Integer previous = map.replace("keyone", 10);

        // Assert: the method returns the old value
        assertEquals(Integer.valueOf(1), previous);
        // The new value is stored and can be retrieved with any case variation
        assertEquals(Integer.valueOf(10), map.get("KeyOne"));
        assertEquals(Integer.valueOf(10), map.get("KEYONE"));
        assertEquals(Integer.valueOf(10), map.get("kEyOnE"));
        // Unrelated entries remain unchanged
        assertEquals(Integer.valueOf(2), map.get("another"));
        assertEquals(Integer.valueOf(2), map.get("ANOTHER"));

        // Act: attempt to replace a value for a key that is not present
        Integer missingPrev = map.replace("missing", 5);

        // Assert: replace returns null and the map is not modified for that key
        assertNull(missingPrev);
        assertNull(map.get("missing"));
        // Existing entries are still intact
        assertEquals(Integer.valueOf(10), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("another"));
    }
}
