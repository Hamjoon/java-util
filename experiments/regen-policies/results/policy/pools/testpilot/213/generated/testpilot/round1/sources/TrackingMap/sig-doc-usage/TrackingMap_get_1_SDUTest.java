package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#get(Object)}.
 */
public class TrackingMap_get_1_SDUTest {

    @Test
    public void testGet() {
        // Arrange: create a backing map with two entries
        Map<String, String> backing = new HashMap<>();
        backing.put("a", "alpha");
        backing.put("b", "beta");

        // Wrap it with TrackingMap
        TrackingMap<String, String> tracker = new TrackingMap<>(backing);

        // Act & Assert: get an existing key
        String valueA = tracker.get("a");
        assertEquals("alpha", valueA);

        // Act & Assert: get a non‑existent key returns null
        assertNull(tracker.get("c"));

        // At this point only key "a" has been accessed.
        // Expunge unused entries – key "b" should be removed, "a" should stay.
        tracker.expungeUnused();

        // Verify that the accessed key remains
        assertTrue(tracker.containsKey("a"));
        assertEquals("alpha", tracker.get("a")); // still retrievable

        // Verify that the never‑accessed key has been removed
        assertFalse(tracker.containsKey("b"));
        assertNull(tracker.get("b"));
    }
}
