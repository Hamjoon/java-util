package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#containsKey(Object)} method.
 *
 * The test verifies:
 * <ul>
 *   <li>Correct boolean result for present and absent keys.</li>
 *   <li>That a key queried via {@code containsKey} is marked as accessed.</li>
 *   <li>That {@code expungeUnused()} removes only those entries that were never accessed.</li>
 * </ul>
 */
public class TrackingMap_containsKey_3_SDUTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a backing map with two entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act & Assert: containsKey should return true for an existing key.
        assertTrue("Key 'a' should be reported as present", tracker.containsKey("a"));

        // Act & Assert: containsKey should return false for a missing key.
        assertFalse("Key 'c' should be reported as absent", tracker.containsKey("c"));

        // At this point only 'a' has been accessed. 'b' is still unused.
        // Expunge unused entries.
        tracker.expungeUnused();

        // Verify that the accessed key 'a' is still present.
        assertTrue("Key 'a' should remain after expungeUnused because it was accessed", tracker.containsKey("a"));
        // Verify that the never‑accessed key 'b' has been removed.
        assertFalse("Key 'b' should have been removed by expungeUnused", tracker.containsKey("b"));

        // The backing map should now contain exactly one entry.
        assertEquals("Backing map should contain only one entry after expunge", 1, backing.size());
        assertTrue("Backing map should still contain key 'a'", backing.containsKey("a"));
        assertFalse("Backing map should no longer contain key 'b'", backing.containsKey("b"));
    }
}
