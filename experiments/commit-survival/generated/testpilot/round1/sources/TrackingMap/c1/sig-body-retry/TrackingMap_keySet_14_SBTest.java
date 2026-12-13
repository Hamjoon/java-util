package com.cedarsoftware.util;

import org.junit.Test;

import java.util.HashMap;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link TrackingMap#keySet()}.
 */
public class TrackingMap_keySet_14_SBTest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it with some entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the key set view.
        Set<String> keySet = map.keySet();

        // Verify that the key set reflects the current map contents.
        assertEquals("Key set size should match map size", 3, keySet.size());
        assertTrue("Key set should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySet.contains("beta"));
        assertTrue("Key set should contain 'gamma'", keySet.contains("gamma"));

        // Removing an entry from the map should be reflected in the key set.
        map.remove("beta");
        assertEquals("Key set size should decrease after map removal", 2, keySet.size());
        assertFalse("Key set should no longer contain 'beta'", keySet.contains("beta"));
        assertTrue("Key set should still contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should still contain 'gamma'", keySet.contains("gamma"));

        // Removing a key via the key set should remove the entry from the map.
        boolean removed = keySet.remove("gamma");
        assertTrue("Removing 'gamma' via key set should succeed", removed);
        assertFalse("Map should no longer contain 'gamma' after key set removal", map.containsKey("gamma"));
        assertEquals("Key set size should now be 1", 1, keySet.size());

        // The key set view should be live – clearing it clears the map.
        keySet.clear();
        assertTrue("Map should be empty after clearing key set", map.isEmpty());
        assertTrue("Key set should be empty after clear()", keySet.isEmpty());

        // Verify that repeated calls return the same view instance (as per Map contract).
        Set<String> secondKeySet = map.keySet();
        assertSame("Subsequent calls to keySet() should return the same Set instance", keySet, secondKeySet);
    }
}
