package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_isEmpty_9_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveMap
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // The map should be empty initially
        assertTrue("Newly created map must be empty", map.isEmpty());

        // Add an entry (key case does not matter for isEmpty)
        map.put("KeyOne", 1);
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Remove the entry
        map.remove("keyone"); // different case to verify case‑insensitivity of removal
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // Add multiple entries and clear the map
        map.put("First", 10);
        map.put("Second", 20);
        assertFalse("Map should not be empty after adding multiple entries", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}
