package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class TrackingMap_containsKey_3_SBUTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a backing map with two entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);

        // Wrap it with TrackingMap
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act & Assert: containsKey should return true for an existing key
        assertTrue("Key 'a' should be reported as present", tracker.containsKey("a"));

        // Act & Assert: containsKey should return false for a missing key
        assertFalse("Key 'c' should be reported as absent", tracker.containsKey("c"));

        // At this point, 'a' and 'c' have been recorded as read keys.
        // 'b' has never been accessed, so expungeUnused should remove it.

        // Act: expunge unused entries
        tracker.expungeUnused();

        // Assert: only the accessed key 'a' remains
        assertEquals("Only one entry should remain after expungeUnused", 1, tracker.size());
        assertTrue("Remaining entry should be key 'a'", tracker.containsKey("a"));
        assertFalse("Key 'b' should have been removed", tracker.containsKey("b"));
    }
}
