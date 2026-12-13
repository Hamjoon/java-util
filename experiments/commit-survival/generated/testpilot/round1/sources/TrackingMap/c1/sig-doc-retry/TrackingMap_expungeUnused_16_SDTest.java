package com.cedarsoftware.util;

import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_SDTest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap and populate it with three entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Access two of the entries using the tracking methods.
        // .get() marks the entry as used.
        assertEquals(Integer.valueOf(1), map.get("a"));
        // .containsKey() also marks the entry as used.
        assertTrue(map.containsKey("b"));

        // Do NOT access the entry with key "c".

        // Verify the map currently contains all three entries.
        assertEquals(3, map.size());
        assertTrue(map.containsKey("c"));

        // Expunge the unused entries.
        map.expungeUnused();

        // After expunge, only the accessed entries should remain.
        assertEquals(2, map.size());
        assertTrue("Entry 'a' should remain after expunge", map.containsKey("a"));
        assertTrue("Entry 'b' should remain after expunge", map.containsKey("b"));
        assertFalse("Entry 'c' should have been removed by expunge", map.containsKey("c"));
        assertNull("Getting removed key should return null", map.get("c"));
    }
}
