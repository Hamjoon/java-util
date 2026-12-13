package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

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

        // Act: access two of the three entries
        assertEquals(Integer.valueOf(1), tracker.get("a"));   // read key "a"
        assertTrue(tracker.containsKey("b"));                // read key "b"
        // Do NOT access key "c"

        // Expunge entries that were never accessed
        tracker.expungeUnused();

        // Assert: only the accessed keys remain in the underlying map
        Map<String, Integer> wrapped = tracker.getWrappedMap();
        assertEquals("Only two entries should remain after expunge", 2, wrapped.size());
        assertTrue("Key 'a' should be retained", wrapped.containsKey("a"));
        assertTrue("Key 'b' should be retained", wrapped.containsKey("b"));
        assertFalse("Key 'c' should have been removed", wrapped.containsKey("c"));

        // Further access to the removed key should yield null
        assertNull("Removed key should return null on get()", tracker.get("c"));
    }
}
