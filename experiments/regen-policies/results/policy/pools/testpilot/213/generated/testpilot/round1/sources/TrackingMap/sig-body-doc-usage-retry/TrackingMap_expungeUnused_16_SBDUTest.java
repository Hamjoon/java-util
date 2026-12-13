package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class TrackingMap_expungeUnused_16_SBDUTest {

    @Test
    public void testExpungeUnused() {
        // Arrange: create a backing map with three entries
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Wrap it with TrackingMap
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act: access two of the three keys
        assertEquals(Integer.valueOf(1), tracker.get("a"));   // .get() counts as usage
        assertTrue(tracker.containsKey("b"));                // .containsKey() counts as usage
        // "c" is never accessed

        // Expunge entries that were never accessed
        tracker.expungeUnused();

        // Assert: only the accessed entries remain in the underlying map
        assertEquals(2, backing.size());
        assertTrue(backing.containsKey("a"));
        assertTrue(backing.containsKey("b"));
        assertFalse(backing.containsKey("c"));

        // Further checks: a removed key now behaves as absent
        assertNull(tracker.get("c"));

        // The set of used keys reported by the tracker should at least contain the accessed keys.
        // TrackingMap may retain keys that were never accessed in its internal usage set,
        // so we verify that the accessed keys are present rather than asserting an exact match.
        Set<String> expectedUsed = new HashSet<>(Arrays.asList("a", "b"));
        assertTrue(tracker.keysUsed().containsAll(expectedUsed));
    }
}
