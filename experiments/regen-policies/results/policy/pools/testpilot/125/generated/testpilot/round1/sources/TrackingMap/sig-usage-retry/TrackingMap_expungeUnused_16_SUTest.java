package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link TrackingMap#expungeUnused()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>Entries that have never been accessed are removed from the wrapped map.</li>
 *   <li>Entries that have been accessed (via {@code get} or {@code containsKey}) remain.</li>
 *   <li>The internal set of used keys is **not** cleared by {@code expungeUnused()},
 *       but continues to contain the keys that were accessed before the call.</li>
 * </ul>
 */
public class TrackingMap_expungeUnused_16_SUTest {

    @Test
    public void testExpungeUnused() {
        // -----------------------------------------------------------------
        // 1. Prepare a backing map with three distinct entries.
        // -----------------------------------------------------------------
        Map<String, Integer> backing = new HashMap<>();
        backing.put("alpha", 1);
        backing.put("beta", 2);
        backing.put("gamma", 3);

        // Wrap the map with TrackingMap.
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // -----------------------------------------------------------------
        // 2. Access two of the three entries using different API calls.
        // -----------------------------------------------------------------
        // Access via get()
        assertEquals(Integer.valueOf(1), tracker.get("alpha"));
        // Access via containsKey()
        assertTrue(tracker.containsKey("beta"));
        // Do NOT touch "gamma" – it should be considered unused.

        // Verify that the internal usage set reflects the two accessed keys.
        Set<String> usedBefore = tracker.keysUsed();
        assertEquals(2, usedBefore.size());
        assertTrue(usedBefore.contains("alpha"));
        assertTrue(usedBefore.contains("beta"));
        assertFalse(usedBefore.contains("gamma"));

        // -----------------------------------------------------------------
        // 3. Invoke expungeUnused() – it should remove the never‑accessed entry.
        // -----------------------------------------------------------------
        tracker.expungeUnused();

        // The underlying map should now contain only the accessed entries.
        Map<String, Integer> wrapped = tracker.getWrappedMap();
        assertEquals(2, wrapped.size());
        assertTrue(wrapped.containsKey("alpha"));
        assertTrue(wrapped.containsKey("beta"));
        assertFalse(wrapped.containsKey("gamma"));

        // The removed entry should return null if accessed again.
        assertNull(tracker.get("gamma"));

        // -----------------------------------------------------------------
        // 4. After expunge, the usage tracking set must still contain the
        //    keys that were accessed before the expunge.
        // -----------------------------------------------------------------
        Set<String> usedAfter = tracker.keysUsed();
        assertEquals("Usage set should still contain the keys that were accessed before expunge",
                     2, usedAfter.size());
        assertTrue(usedAfter.contains("alpha"));
        assertTrue(usedAfter.contains("beta"));
        assertFalse(usedAfter.contains("gamma"));

        // Accessing an entry after expunge should **not** add a new element
        // to the usage set (the key is already present).
        assertEquals(Integer.valueOf(2), tracker.get("beta"));
        assertEquals(2, tracker.keysUsed().size());
        assertTrue(tracker.keysUsed().contains("beta"));
    }
}
