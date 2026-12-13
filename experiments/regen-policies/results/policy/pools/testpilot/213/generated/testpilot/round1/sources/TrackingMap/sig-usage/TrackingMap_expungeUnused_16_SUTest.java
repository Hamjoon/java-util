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
 *   <li>After an expunge, the internal usage tracking is cleared, so a subsequent expunge without
 *       further accesses removes all remaining entries.</li>
 * </ul>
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
        // 4. Verify that usage tracking has been cleared.
        //    No further accesses are performed; a second expunge should remove everything.
        // --------------------------------------------------------------------
        tracker.expungeUnused();

        Map<String, Integer> afterSecondExpunge = tracker.getWrappedMap();
        assertTrue("All entries should be removed after second expunge with no new accesses",
                afterSecondExpunge.isEmpty());

        // --------------------------------------------------------------------
        // 5. Ensure that after removal, accessing a removed key returns null.
        // --------------------------------------------------------------------
        assertNull("Accessing a removed key should return null", tracker.get("a"));
    }
}
