package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code containsKey(Object)} method of {@link TrackingMap}.
 * The test verifies:
 * <ul>
 *   <li>Correct boolean result for present and absent keys.</li>
 *   <li>That a key queried via {@code containsKey} is marked as accessed,
 *       which is observable through the {@code expungeUnused()} behaviour.</li>
 * </ul>
 */
public class TrackingMap_containsKey_3_SBDUTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a backing map with two entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);

        // Wrap it with TrackingMap.
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act & Assert: containsKey should return true for an existing key.
        assertTrue("containsKey should return true for key 'alpha'", tracker.containsKey("alpha"));

        // Act & Assert: containsKey should return false for a missing key.
        assertFalse("containsKey should return false for non‑existent key 'gamma'", tracker.containsKey("gamma"));

        // At this point only 'alpha' has been accessed. 'beta' is still considered unused.
        // Expunge unused entries.
        tracker.expungeUnused();

        // Verify that only the accessed entry remains.
        assertEquals("After expungeUnused, only one entry should remain", 1, tracker.size());
        assertTrue("Tracker should still contain the accessed key 'alpha'", tracker.containsKey("alpha"));
        assertFalse("Tracker should no longer contain the unused key 'beta'", tracker.containsKey("beta"));
    }
}
