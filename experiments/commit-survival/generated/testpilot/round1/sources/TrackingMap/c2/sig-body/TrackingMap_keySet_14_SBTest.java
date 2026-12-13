package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

public class TrackingMap_keySet_14_SBTest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The key set should contain exactly the keys we added
        assertEquals("Key set size should be 2", 2, keySet.size());
        assertTrue("Key set should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySet.contains("beta"));
        assertTrue("Key set should contain all expected keys",
                keySet.containsAll(Arrays.asList("alpha", "beta")));

        // Removing a key via the key set must remove the entry from the map
        boolean removed = keySet.remove("alpha");
        assertTrue("Removing 'alpha' via keySet should succeed", removed);
        assertFalse("Map should no longer contain key 'alpha'", map.containsKey("alpha"));
        assertEquals("Map size should be reduced to 1", 1, map.size());

        // Adding a new entry to the map must be reflected in the key set
        map.put("gamma", 3);
        assertTrue("Key set should reflect newly added key 'gamma'", keySet.contains("gamma"));
        assertEquals("Key set size should now be 2", 2, keySet.size());

        // The key set view should be live: clearing it clears the map
        keySet.clear();
        assertTrue("Map should be empty after clearing keySet", map.isEmpty());
        assertTrue("Key set should be empty after clear", keySet.isEmpty());
    }
}
