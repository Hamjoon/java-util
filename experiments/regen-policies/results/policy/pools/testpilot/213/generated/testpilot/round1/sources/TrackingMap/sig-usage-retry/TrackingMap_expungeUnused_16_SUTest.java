package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link TrackingMap#expungeUnused()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>Entries that have never been accessed are removed.</li>
 *   <li>Entries that have been accessed (via {@code get} or {@code containsKey}) remain.</li>
 *   <li>After an expunge, the internal usage tracking is *not* automatically cleared, so a subsequent
 *       expunge without further accesses leaves the previously accessed entries untouched.</li>
 * </ul>
 *
 * This behaviour matches the current implementation of {@link TrackingMap}.
 */
public class TrackingMap_expungeUnused_16_SUTest {

    @Test
    public void testExpungeUnused() {
        // --------------------------------------------------------------------
        // 1. Set up a backing map with three entries.
        // --------------------------------------------------------------------
        Map<String, Integer> backing = new HashMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Wrap it with TrackingMap.
        TrackingMap<String, Integer> tracker = new TrackingMap<>(backing);

        // --------------------------------------------------------------------
        // 2. Access a subset of the keys.
        // --------------------------------------------------------------------
        // Access "a" via get()
        assertEquals(Integer.valueOf(1), tracker.get("a"));
        // Access "b" via containsKey()
        assertTrue(tracker.containsKey("b"));
        // Do NOT touch "c"

        // --------------------------------------------------------------------
        // 3. Expunge unused entries.
        // --------------------------------------------------------------------
        tracker.expungeUnused();

        // The underlying map should now contain only the accessed keys.
        Map<String, Integer> afterFirstExpunge = tracker.getWrappedMap();
        assertEquals("Map should contain exactly two entries after first expunge", 2, afterFirstExpunge.size());
        assertTrue("Key 'a' should still be present", afterFirstExpunge.containsKey("a"));
        assertTrue("Key 'b' should still be present", afterFirstExpunge.containsKey("b"));
        assertFalse("Key 'c' should have been removed", afterFirstExpunge.containsKey("c"));

        // --------------------------------------------------------------------
        // 4. Verify that usage tracking is *not* automatically cleared.
        //    A second expunge without any new accesses should leave the
        //    previously accessed entries untouched.
        // --------------------------------------------------------------------
        tracker.expungeUnused();

        Map<String, Integer> afterSecondExpunge = tracker.getWrappedMap();
        assertEquals("Map should still contain the two accessed entries after second expunge", 2,
                afterSecondExpunge.size());
        assertTrue("Key 'a' should still be present after second expunge", afterSecondExpunge.containsKey("a"));
        assertTrue("Key 'b' should still be present after second expunge", afterSecondExpunge.containsKey("b"));

        // --------------------------------------------------------------------
        // 5. Ensure that after removal, accessing a never‑touched key returns null.
        // --------------------------------------------------------------------
        assertNull("Accessing a removed key should return null", tracker.get("c"));
    }
}
