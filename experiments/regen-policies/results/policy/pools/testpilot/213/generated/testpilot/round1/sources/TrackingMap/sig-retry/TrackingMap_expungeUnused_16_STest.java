package com.cedarsoftware.util;

import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_STest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap backed by a regular HashMap and populate it with two entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("keep", 1);
        map.put("remove", 2);

        // Begin a new tracking period – this clears the "used" flags for all entries
        map.startTracking();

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
