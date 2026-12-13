package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#expungeUnused()} method.
 */
public class TrackingMap_expungeUnused_16_SDUTest {

    @Test
    public void testExpungeUnused() {
        // Arrange: create a backing map with three entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Wrap it with a TrackingMap.
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act: access two of the three entries.
        assertEquals(Integer.valueOf(1), tracker.get("a"));          // accessed via get()
        assertTrue(tracker.containsKey("b"));                       // accessed via containsKey()
        // "c" is never accessed.

        // Verify the tracking state before expunge (optional sanity check).
        assertTrue(tracker.keysUsed().contains("a"));
        assertTrue(tracker.keysUsed().contains("b"));
        assertFalse(tracker.keysUsed().contains("c"));

        // Expunge entries that were never accessed.
        tracker.expungeUnused();

        // Assert: only the accessed entries remain in the underlying map.
        Map<String, Integer> result = tracker.getWrappedMap();
        assertEquals("Only two entries should remain after expunge", 2, result.size());
        assertTrue("Entry 'a' should still be present", result.containsKey("a"));
        assertTrue("Entry 'b' should still be present", result.containsKey("b"));
        assertFalse("Entry 'c' should have been removed", result.containsKey("c"));
        assertEquals(Integer.valueOf(1), result.get("a"));
        assertEquals(Integer.valueOf(2), result.get("b"));
    }
}
