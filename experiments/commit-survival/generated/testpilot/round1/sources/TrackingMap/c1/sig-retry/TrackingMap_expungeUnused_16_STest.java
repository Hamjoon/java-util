package com.cedarsoftware.util;

import org.junit.Test;
import java.util.HashMap;
import static org.junit.Assert.*;

public class TrackingMap_expungeUnused_16_STest {

    @Test
    public void testExpungeUnused() {
        // TrackingMap does not provide a no‑arg constructor; it expects a backing map.
        // Pass an empty HashMap as the underlying storage.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        // Populate the map with two entries.
        map.put("first", 1);
        map.put("second", 2);

        // Access only the first entry – this should mark it as "used".
        assertEquals(Integer.valueOf(1), map.get("first"));

        // Verify that both entries are present before expunging.
        assertEquals(2, map.size());
        assertTrue(map.containsKey("first"));
        assertTrue(map.containsKey("second"));

        // Invoke the method under test.
        map.expungeUnused();

        // After expunging, only the accessed ("used") entry should remain.
        assertEquals(1, map.size());
        assertTrue(map.containsKey("first"));
        assertFalse(map.containsKey("second"));

        // The remaining entry should still hold its original value.
        assertEquals(Integer.valueOf(1), map.get("first"));
    }
}
