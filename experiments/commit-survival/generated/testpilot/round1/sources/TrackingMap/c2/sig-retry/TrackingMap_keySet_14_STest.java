package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#keySet()}.
 */
public class TrackingMap_keySet_14_STest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it with some entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // Verify that the key set reflects the map's contents
        assertEquals("Key set size should match map size", 2, keySet.size());
        assertTrue("Key set should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySet.contains("beta"));

        // Adding a new entry to the map should be reflected in the key set
        map.put("gamma", 3);
        assertEquals("Key set should reflect newly added key", 3, keySet.size());
        assertTrue("Key set should contain newly added key 'gamma'", keySet.contains("gamma"));

        // Removing a key via the key set should remove it from the map as well
        boolean removed = keySet.remove("beta");
        assertTrue("Removing 'beta' via key set should succeed", removed);
        assertFalse("Map should no longer contain key 'beta'", map.containsKey("beta"));
        assertEquals("Key set size should decrease after removal", 2, keySet.size());

        // Removing via iterator should also affect the underlying map
        Iterator<String> iterator = keySet.iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            if ("alpha".equals(key)) {
                iterator.remove();
            }
        }
        assertFalse("Map should no longer contain key 'alpha' after iterator removal", map.containsKey("alpha"));
        assertEquals("Key set should contain only the remaining key", 1, keySet.size());
        assertTrue("Remaining key should be 'gamma'", keySet.contains("gamma"));
    }
}
