package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_isEmpty_9_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveMap
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // The map should report being empty initially
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // Add an entry (key case does not matter for the map itself)
        map.put("Key", "value");

        // After adding an entry the map must no longer be empty
        assertFalse("Map should not be empty after a put operation", map.isEmpty());

        // Remove the entry using a different case for the key to verify case‑insensitivity
        map.remove("kEy");

        // The map should be empty again after removal
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());
    }
}
