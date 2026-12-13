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
        assertTrue("Map should be empty when created", map.isEmpty());

        // Add an entry using a mixed‑case key
        map.put("TeStKey", "value1");

        // The map should no longer be empty
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // Retrieve the value using a different case to confirm case‑insensitivity
        assertEquals("value1", map.get("testkey"));

        // Remove the entry using a different case
        map.remove("TESTKEY");

        // After removal the map should be empty again
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());
    }
}
