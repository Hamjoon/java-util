package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the {@code keySet()} method of {@link SealableMap}.
 * The test verifies that the returned set is backed by the map,
 * i.e., changes to the set are reflected in the map and vice‑versa.
 */
public class SealableMap_keySet_9_SBTest {

    @Test
    public void testKeySet() {
        // Create a SealableMap and populate it with a few entries.
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the key set.
        Set<String> keySet = map.keySet();

        // The set should contain exactly the keys we added.
        assertEquals("Key set size should match map size", 3, keySet.size());
        assertTrue("Key set should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySet.contains("beta"));
        assertTrue("Key set should contain 'gamma'", keySet.contains("gamma"));

        // Remove a key via the set and verify the map reflects the change.
        boolean removed = keySet.remove("beta");
        assertTrue("Removing an existing key should return true", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("beta"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertFalse("Key set should no longer contain the removed key", keySet.contains("beta"));
        assertEquals("Key set size should match updated map size", 2, keySet.size());

        // Add a new entry directly to the map and verify the set sees it.
        map.put("delta", 4);
        assertTrue("Key set should reflect newly added key", keySet.contains("delta"));
        assertEquals("Key set size should reflect newly added entry", 3, keySet.size());

        // Clear the set and ensure the map becomes empty.
        keySet.clear();
        assertTrue("Map should be empty after clearing the key set", map.isEmpty());
        assertTrue("Key set should be empty after clear()", keySet.isEmpty());
    }
}
