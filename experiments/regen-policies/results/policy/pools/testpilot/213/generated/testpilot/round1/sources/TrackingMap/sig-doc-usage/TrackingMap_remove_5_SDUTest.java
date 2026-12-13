package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the {@code remove(Object)} method of {@link TrackingMap}.
 */
public class TrackingMap_remove_5_SDUTest {

    @Test
    public void testRemove() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Access a key so that it is recorded in the accessed‑keys set
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        Set<String> accessedBefore = map.getAccessedKeys();
        assertTrue("Key 'alpha' should be recorded as accessed", accessedBefore.contains("alpha"));
        assertFalse("Key 'beta' should not be recorded as accessed yet", accessedBefore.contains("beta"));

        // Remove an existing key
        Integer removedValue = map.remove("alpha");
        assertEquals("remove should return the previous value", Integer.valueOf(10), removedValue);
        assertFalse("Map should no longer contain the removed key", map.containsKey("alpha"));
        assertNull("get on a removed key should return null", map.get("alpha"));

        // The accessed‑keys set must also have the key removed
        Set<String> accessedAfter = map.getAccessedKeys();
        assertFalse("Removed key must be removed from accessed‑keys set", accessedAfter.contains("alpha"));

        // Remove a key that was never accessed
        Integer removedBeta = map.remove("beta");
        assertEquals("remove should return the previous value for 'beta'", Integer.valueOf(20), removedBeta);
        assertFalse("Map should no longer contain 'beta'", map.containsKey("beta"));
        assertFalse("Accessed‑keys set should not contain 'beta' (it was never accessed)", map.getAccessedKeys().contains("beta"));

        // Attempt to remove a non‑existent key
        assertNull("Removing a non‑existent key should return null", map.remove("delta"));
    }
}
