package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_containsKey_3_SBUTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a backing map with several entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Wrap it with TrackingMap
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act & Assert: containsKey should return true for an existing key
        assertTrue("Key 'a' should be reported as present", tracker.containsKey("a"));

        // Act & Assert: containsKey should return false for a missing key
        assertFalse("Key 'd' should be reported as absent", tracker.containsKey("d"));

        // At this point only 'a' (and the non‑existent 'd') have been read.
        // ExpungeUnused should remove entries that were never read: 'b' and 'c'.
        tracker.expungeUnused();

        // Verify that the accessed key remains
        assertTrue("Key 'a' should still be present after expungeUnused", tracker.containsKey("a"));

        // Verify that the never‑read keys have been removed
        assertFalse("Key 'b' should have been removed by expungeUnused", tracker.containsKey("b"));
        assertFalse("Key 'c' should have been removed by expungeUnused", tracker.containsKey("c"));

        // The map should now contain exactly one entry
        assertEquals("Map should contain only the accessed entry", 1, tracker.size());
    }
}
