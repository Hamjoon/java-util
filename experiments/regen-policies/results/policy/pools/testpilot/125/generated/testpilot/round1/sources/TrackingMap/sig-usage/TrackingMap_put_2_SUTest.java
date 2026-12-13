package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;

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
        assertTrue("New key must appear in the added map", map.getAdded().containsKey("c"));
        assertEquals("3", map.getAdded().get("c"));

        // 2) Put an existing key with a different value – should be recorded as an update
        previous = map.put("a", "10");
        assertEquals("Previous value for key 'a' should be returned", "1", previous);
        assertEquals("10", map.get("a"));
        assertTrue("Changed key must appear in the updated map", map.getUpdated().containsKey("a"));
        assertEquals("10", map.getUpdated().get("a"));

        // 3) Put an existing key with the same value – must NOT be recorded as an update
        previous = map.put("b", "2");
        assertEquals("Previous value for key 'b' should be returned", "2", previous);
        assertEquals("2", map.get("b"));
        assertFalse("Unchanged key must NOT appear in the updated map", map.getUpdated().containsKey("b"));
        assertFalse("Unchanged key must NOT appear in the added map", map.getAdded().containsKey("b"));
    }
}
