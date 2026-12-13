package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_size_8_SBTest {

    @Test
    public void testSize() {
        // Create an empty map and verify its size is zero
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertEquals(0, map.size());

        // Add a first entry and verify size increments
        map.put("KeyOne", 1);
        assertEquals(1, map.size());

        // Adding the same logical key with different case should NOT increase size
        map.put("keyone", 2);
        assertEquals(1, map.size());
        // The value should be replaced
        assertEquals(Integer.valueOf(2), map.get("KEYONE"));

        // Add a second distinct key
        map.put("KeyTwo", 3);
        assertEquals(2, map.size());

        // Remove a key (case‑insensitive) and verify size decrements
        map.remove("KEYONE");
        assertEquals(1, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals(0, map.size());
    }
}
