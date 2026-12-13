package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_keySet_14_SBTest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the key set
        Set<String> keySet = map.keySet();

        // Verify the key set reflects the map's contents
        assertEquals("Key set size should match map size", 3, keySet.size());
        assertTrue("Key set should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySet.contains("beta"));
        assertTrue("Key set should contain 'gamma'", keySet.contains("gamma"));
        assertThat(keySet, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Remove a key via the key set and verify the map updates
        boolean removed = keySet.remove("beta");
        assertTrue("Removing 'beta' via keySet should succeed", removed);
        assertFalse("Map should no longer contain key 'beta'", map.containsKey("beta"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertFalse("Key set should no longer contain 'beta'", keySet.contains("beta"));

        // Add a new entry to the map and verify the key set reflects it
        map.put("delta", 4);
        assertTrue("Key set should now contain newly added key 'delta'", keySet.contains("delta"));
        assertEquals("Key set size should reflect new entry", 3, keySet.size());

        // Verify that the key set is backed by the map by clearing via iterator
        Iterator<String> it = keySet.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("alpha".equals(k)) {
                it.remove(); // remove via iterator
            }
        }
        assertFalse("Map should no longer contain 'alpha' after iterator removal", map.containsKey("alpha"));
        assertFalse("Key set should no longer contain 'alpha'", keySet.contains("alpha"));
        assertEquals("Final key set size should be 2", 2, keySet.size());
    }
}
