package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrackingMap_remove_5_SDTest {

    @Test
    public void testRemove() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Access two keys so they are recorded in the accessed‑keys set
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(20), map.get("beta"));

        // Verify that the accessed‑keys set contains the accessed keys
        assertTrue(map.getAccessedKeys().contains("alpha"));
        assertTrue(map.getAccessedKeys().contains("beta"));
        assertFalse(map.getAccessedKeys().contains("gamma"));

        // Remove an accessed key and verify the contract
        Integer removedAlpha = map.remove("alpha");
        assertEquals(Integer.valueOf(10), removedAlpha);          // correct previous value
        assertFalse(map.containsKey("alpha"));                    // key no longer in the map
        assertFalse(map.getAccessedKeys().contains("alpha"));    // key removed from accessed set
        // The other accessed key must still be present
        assertTrue(map.getAccessedKeys().contains("beta"));

        // Remove a non‑existent key and verify that null is returned and
        // the accessed‑keys set is unchanged
        Integer removedNonExistent = map.remove("delta");
        assertNull(removedNonExistent);
        assertFalse(map.getAccessedKeys().contains("delta"));
        // Existing accessed key remains untouched
        assertTrue(map.getAccessedKeys().contains("beta"));
    }
}
