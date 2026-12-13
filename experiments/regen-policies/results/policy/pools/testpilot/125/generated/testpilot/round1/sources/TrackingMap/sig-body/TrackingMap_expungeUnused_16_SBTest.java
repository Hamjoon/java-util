package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_SBTest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap and populate it with three entries
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Access two of the keys – this should record them in the internal read‑keys set
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(3), map.get("c"));

        // Verify the map still contains all three entries before expunging
        assertEquals(3, map.size());
        assertTrue(map.containsKey("b"));

        // Invoke the method under test
        map.expungeUnused();

        // After expungeUnused, only the keys that were read should remain
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("c"));
        assertFalse(map.containsKey("b"));

        // Verify the remaining values are unchanged
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(3), map.get("c"));
    }
}
