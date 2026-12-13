package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_4_STest {

    @Test
    public void testPut() {
        // Create a new case‑insensitive map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // First insertion with mixed case key
        Integer previous = map.put("Key", 1);
        // No previous value should be returned
        assertNull("First put should return null", previous);
        // The value must be retrievable with any case variation
        assertEquals(Integer.valueOf(1), map.get("key"));
        assertEquals(Integer.valueOf(1), map.get("KEY"));
        assertEquals(Integer.valueOf(1), map.get("KeY"));

        // Second insertion with a different case but same logical key
        previous = map.put("kEy", 2);
        // The previous value (1) should be returned
        assertEquals(Integer.valueOf(1), previous);
        // The map should now contain the new value for the same logical key
        assertEquals(Integer.valueOf(2), map.get("key"));
        assertEquals(Integer.valueOf(2), map.get("KEY"));
        // Size must remain 1 because the logical key was replaced, not added
        assertEquals(1, map.size());

        // Insert a completely different key to ensure normal behavior
        previous = map.put("Another", 3);
        assertNull("Putting a new distinct key should return null", previous);
        assertEquals(Integer.valueOf(3), map.get("another"));
        // Now the map should contain two logical keys
        assertEquals(2, map.size());
    }
}
