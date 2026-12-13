package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link TrackingMap#containsKey(Object)}.
 * Verifies both the return value and the side‑effect of marking the key as “used”
 * so that {@link TrackingMap#expungeUnused()} does not remove it.
 */
public class TrackingMap_containsKey_3_SUTest {

    @Test
    public void testContainsKey() {
        // -----------------------------------------------------------------
        // 1. Basic return‑value contract
        // -----------------------------------------------------------------
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // both keys are present
        assertTrue("containsKey should return true for existing key 'alpha'", tracker.containsKey("alpha"));
        assertTrue("containsKey should return true for existing key 'beta'",  tracker.containsKey("beta"));
        // a missing key returns false
        assertFalse("containsKey should return false for non‑existent key 'gamma'", tracker.containsKey("gamma"));

        // -----------------------------------------------------------------
        // 2. Interaction with expungeUnused()
        // -----------------------------------------------------------------
        // Re‑create the map so we can control which keys are accessed.
        backing.clear();
        backing.put("one", 10);
        backing.put("two", 20);
        tracker = new TrackingMap<>(backing);

        // Access only the key "one" via containsKey.
        assertTrue(tracker.containsKey("one"));
        // Do NOT access "two".

        // Expunge entries that were never accessed.
        tracker.expungeUnused();

        // After expunge, "one" must still be present, "two" must have been removed.
        assertTrue("Key 'one' should remain after expunge because it was accessed", tracker.containsKey("one"));
        assertFalse("Key 'two' should be removed after expunge because it was never accessed", tracker.containsKey("two"));
    }
}
