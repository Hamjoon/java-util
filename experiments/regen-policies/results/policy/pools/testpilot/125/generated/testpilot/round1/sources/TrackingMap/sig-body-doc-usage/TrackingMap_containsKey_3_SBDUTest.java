package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code containsKey(Object)} method of {@link TrackingMap}.
 * The test verifies both the boolean result and the side‑effect of marking the
 * key as accessed (so that {@code expungeUnused()} does not remove it).
 */
public class TrackingMap_containsKey_3_SBDUTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a backing map with two distinct entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("first", 1);
        backing.put("second", 2);

        // Wrap the backing map with a TrackingMap.
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act & Assert: key that exists should return true.
        assertTrue("containsKey should return true for an existing key", tracker.containsKey("first"));

        // Act & Assert: key that does not exist should return false.
        assertFalse("containsKey should return false for a missing key", tracker.containsKey("missing"));

        // At this point only "first" has been marked as read.
        // Expunge unused entries – "second" should be removed, "first" should stay.
        tracker.expungeUnused();

        // Verify that the accessed key is still present.
        assertTrue("After expungeUnused, the accessed key must remain", tracker.containsKey("first"));

        // Verify that the never‑accessed key has been removed.
        assertFalse("After expungeUnused, the never‑accessed key must be gone", tracker.containsKey("second"));

        // Additionally, ensure the internal size reflects the removal.
        assertEquals("Only one entry should remain after expungeUnused", 1, tracker.size());
    }
}
