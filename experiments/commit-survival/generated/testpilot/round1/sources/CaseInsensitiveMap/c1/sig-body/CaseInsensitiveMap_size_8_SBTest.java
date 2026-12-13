package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_size_8_SBTest {

    @Test
    public void testSize() {
        // Create an empty map and verify its size is 0
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a first entry and verify size increments
        map.put("Key", 1);
        assertEquals("Size should be 1 after adding one entry", 1, map.size());

        // Adding the same logical key with different case must NOT increase size
        map.put("key", 2);
        assertEquals("Size should remain 1 when adding a duplicate key with different case", 1, map.size());
        assertEquals("Value should be replaced by the latest put", Integer.valueOf(2), map.get("KEY"));

        // Add a distinct key and verify size increments again
        map.put("Another", 3);
        assertEquals("Size should be 2 after adding a second distinct key", 2, map.size());

        // Remove a key (case‑insensitive) and verify size decrements
        map.remove("KEY");
        assertEquals("Size should be 1 after removing one key", 1, map.size());

        // Clear the map and verify size returns to 0
        map.clear();
        assertEquals("Size should be 0 after clear()", 0, map.size());
    }
}
