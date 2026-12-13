package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_size_8_STest {

    @Test
    public void testSize() {
        // Create an empty map and verify initial size
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a key and verify size increments
        map.put("Apple", "red");
        assertEquals("Size should be 1 after adding first entry", 1, map.size());

        // Add the same key with different case – size must stay the same
        map.put("apple", "green");
        assertEquals("Size should remain 1 when adding duplicate key with different case", 1, map.size());

        // Add a distinct key and verify size increments again
        map.put("Banana", "yellow");
        assertEquals("Size should be 2 after adding a second distinct key", 2, map.size());

        // Remove a key using a different case – size should decrement
        map.remove("APPLE");
        assertEquals("Size should be 1 after removing the key (case‑insensitive)", 1, map.size());

        // Clear the map – size should return to 0
        map.clear();
        assertEquals("Size should be 0 after clear()", 0, map.size());
    }
}
