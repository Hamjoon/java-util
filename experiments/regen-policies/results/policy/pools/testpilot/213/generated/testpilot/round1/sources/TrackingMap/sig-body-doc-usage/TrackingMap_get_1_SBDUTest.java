package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class TrackingMap_get_1_SBDUTest {

    @Test
    public void testGet() {
        // Arrange: create a backing map with several entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Wrap the backing map with a TrackingMap
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act: retrieve a value that exists
        Integer valueA = tracker.get("a");
        assertEquals(Integer.valueOf(1), valueA);

        // Act: retrieve a value that does NOT exist (should return null)
        assertNull(tracker.get("z"));

        // Act: expunge entries that were never accessed via get()
        tracker.expungeUnused();

        // Assert: only the accessed entry ("a") should remain
        assertEquals(1, tracker.size());
        assertTrue(tracker.containsKey("a"));
        assertFalse(tracker.containsKey("b"));
        assertFalse(tracker.containsKey("c"));

        // Assert: the remaining entry still returns the correct value
        assertEquals(Integer.valueOf(1), tracker.get("a"));
    }
}
