package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class TrackingMap_put_2_SUTest {

    @Test
    public void testPut() {
        // Initialise a TrackingMap with two entries
        Map<String, String> initial = new HashMap<>();
        initial.put("a", "1");
        initial.put("b", "2");
        TrackingMap<String, String> map = new TrackingMap<>(initial);

        // 1) Put a brand‑new key – should be recorded as an addition
        String previous = map.put("c", "3");
        assertNull("Putting a new key should return null", previous);
        assertEquals("3", map.get("c"));

        // The TrackingMap API in this version exposes the added entries via getAddedEntries()
        Map<String, String> added = map.getAddedEntries();
        assertTrue("New key must appear in the added map", added.containsKey("c"));
        assertEquals("3", added.get("c"));

        // 2) Put an existing key with a different value – should be recorded as an update
        previous = map.put("a", "10");
        assertEquals("Previous value for key 'a' should be returned", "1", previous);
        assertEquals("10", map.get("a"));

        // Updated entries are exposed via getUpdatedEntries()
        Map<String, String> updated = map.getUpdatedEntries();
        assertTrue("Changed key must appear in the updated map", updated.containsKey("a"));
        assertEquals("10", updated.get("a"));

        // 3) Put an existing key with the same value – must NOT be recorded as an update
        previous = map.put("b", "2");
        assertEquals("Previous value for key 'b' should be returned", "2", previous);
        assertEquals("2", map.get("b"));

        // The unchanged key must not be present in either the added or updated maps
        assertFalse("Unchanged key must NOT appear in the updated map", updated.containsKey("b"));
        assertFalse("Unchanged key must NOT appear in the added map", added.containsKey("b"));
    }
}
