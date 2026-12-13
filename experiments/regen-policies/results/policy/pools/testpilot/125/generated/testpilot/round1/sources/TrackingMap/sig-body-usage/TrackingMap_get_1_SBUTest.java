package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_get_1_SBUTest {

    @Test
    public void testGet() {
        // Arrange: create a backing map with two entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("first", 10);
        backing.put("second", 20);

        // Wrap the backing map with TrackingMap
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act: retrieve the value for the key "first"
        Integer value = tracker.get("first");

        // Assert: the returned value is correct
        assertEquals(Integer.valueOf(10), value);

        // Act: expunge entries that were never accessed
        tracker.expungeUnused();

        // Assert: the accessed entry remains, the untouched entry is removed
        assertTrue("Accessed key should still be present", tracker.containsKey("first"));
        assertFalse("Unaccessed key should have been removed", tracker.containsKey("second"));

        // Additional check: getting a non‑existent key returns null and does not throw
        assertNull("Getting a missing key should return null", tracker.get("nonexistent"));
    }
}
