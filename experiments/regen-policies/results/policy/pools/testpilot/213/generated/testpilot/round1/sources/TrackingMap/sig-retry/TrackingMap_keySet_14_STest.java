package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

/**
 * Tests the {@code keySet()} method of {@link TrackingMap}.
 */
public class TrackingMap_keySet_14_STest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it with some entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the key set view
        Set<String> keys = map.keySet();

        // Basic sanity checks
        assertNotNull("keySet() should never return null", keys);
        assertEquals("keySet size should match number of entries", 2, keys.size());
        assertTrue("keySet should contain 'alpha'", keys.contains("alpha"));
        assertTrue("keySet should contain 'beta'", keys.contains("beta"));

        // Removing a key via the keySet should remove the entry from the map
        boolean removed = keys.remove("alpha");
        assertTrue("Removing an existing key via keySet should return true", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("alpha"));
        assertEquals("Map size should decrease after removal via keySet", 1, map.size());
        assertFalse("keySet should no longer contain the removed key", keys.contains("alpha"));

        // Adding a new entry directly to the map should be reflected in the keySet
        map.put("gamma", 3);
        assertEquals("keySet size should reflect new entry added to map", 2, keys.size());
        assertTrue("keySet should contain newly added key", keys.contains("gamma"));

        // Removing a key via the iterator of the keySet should also affect the map
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("beta".equals(k)) {
                it.remove();
                break;
            }
        }
        assertFalse("Map should no longer contain 'beta' after iterator removal", map.containsKey("beta"));
        assertEquals("Map size should be 1 after iterator removal", 1, map.size());
        assertFalse("keySet should no longer contain 'beta'", keys.contains("beta"));
        assertTrue("keySet should still contain 'gamma'", keys.contains("gamma"));
    }
}
