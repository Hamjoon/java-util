package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#containsKey(Object)}.
 * The test verifies:
 * <ul>
 *   <li>Correct boolean result for present and absent keys.</li>
 *   <li>The key is marked as accessed, so it survives {@code expungeUnused()}.</li>
 *   <li>Entries never accessed are removed by {@code expungeUnused()}.</li>
 * </ul>
 */
public class TrackingMap_containsKey_3_SDUTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a backing map with three entries.
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);
        backing.put("gamma", 3);

        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // Act & Assert: containsKey should return true for an existing key.
        assertTrue("Key 'alpha' should be reported as present", tracker.containsKey("alpha"));

        // Act & Assert: containsKey should return false for a missing key.
        assertFalse("Key 'delta' should be reported as absent", tracker.containsKey("delta"));

        // At this point only "alpha" has been accessed.
        // Calling expungeUnused should remove "beta" and "gamma".
        tracker.expungeUnused();

        // Verify that only the accessed entry remains.
        assertEquals("Only one entry should remain after expungeUnused", 1, tracker.size());
        assertTrue("Accessed key 'alpha' must still be present", tracker.containsKey("alpha"));
        assertFalse("Unaccessed key 'beta' must have been removed", tracker.containsKey("beta"));
        assertFalse("Unaccessed key 'gamma' must have been removed", tracker.containsKey("gamma"));
    }
}
