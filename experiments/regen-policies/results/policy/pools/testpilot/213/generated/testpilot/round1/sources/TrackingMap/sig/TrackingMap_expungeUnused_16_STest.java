package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_STest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap and populate it with two entries
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("keep", 1);
        map.put("remove", 2);

        // Reset tracking so that all entries are initially marked as unused
        map.resetTracking();

        // Access only the entry that should be kept; this marks it as used
        Integer value = map.get("keep");
        assertEquals(Integer.valueOf(1), value);

        // Expunge entries that were not used during the tracking period
        map.expungeUnused();

        // Verify that only the accessed entry remains
        assertEquals(1, map.size());
        assertTrue(map.containsKey("keep"));
        assertFalse(map.containsKey("remove"));
        assertEquals(Integer.valueOf(1), map.get("keep"));
    }
}
