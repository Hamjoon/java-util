package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_keySet_14_STest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg constructor, so we supply an underlying map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the live key set view
        Set<String> keys = map.keySet();

        // Verify the key set reflects the map's contents
        assertEquals(3, keys.size());
        assertTrue(keys.contains("one"));
        assertTrue(keys.contains("two"));
        assertTrue(keys.contains("three"));

        // Remove a key via the key set iterator and ensure the map updates
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("two".equals(k)) {
                it.remove(); // should remove the entry from the map as well
            }
        }
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());
        assertFalse(keys.contains("two"));
        assertEquals(2, keys.size());

        // Add a new entry to the map and verify the key set reflects the addition
        map.put("four", 4);
        assertTrue(keys.contains("four"));
        assertEquals(3, keys.size());

        // Clear the map via the key set and verify both are empty
        keys.clear();
        assertTrue(map.isEmpty());
        assertTrue(keys.isEmpty());
    }
}
