package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_STest {

    @Test
    public void testExpungeUnused() {
        // Create a TrackingMap and populate it with three entries
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("one",   1);
        map.put("two",   2);
        map.put("three", 3);

        // Reset the internal usage tracking – all entries are now considered "unused"
        map.resetTracking();

        // Access one entry; this should mark it as "used"
        assertEquals(Integer.valueOf(1), map.get("one"));

        // Expunge entries that were not used since the last reset
        map.expungeUnused();

        // Only the accessed entry should remain
        assertEquals(1, map.size());
        assertTrue(map.containsKey("one"));
        assertFalse(map.containsKey("two"));
        assertFalse(map.containsKey("three"));
    }
}
