package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_SBUTest {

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
        assertEquals(Integer.valueOf(1), tracker.get("a"));   // read via get()
        assertTrue(tracker.containsKey("b"));                // read via containsKey()
        // Note: key "c" is never accessed

        // Expunge entries that were never accessed
        tracker.expungeUnused();

        // Assert: only the accessed keys remain in the underlying map
        Map<String, Integer> wrapped = tracker.getWrappedMap();
        assertEquals("Only two entries should remain after expunge", 2, wrapped.size());
        assertTrue("Key 'a' should be retained", wrapped.containsKey("a"));
        assertTrue("Key 'b' should be retained", wrapped.containsKey("b"));
        assertFalse("Key 'c' should have been removed", wrapped.containsKey("c"));

        // A second call to expungeUnused should be a no‑op (still two entries)
        tracker.expungeUnused();
        assertEquals("Second expunge should not change size", 2, wrapped.size());
    }
}
