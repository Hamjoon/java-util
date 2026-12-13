package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TrackingMap_keySet_14_SDTest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not provide a no‑arg constructor, so we initialise it
        // with an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The key set should reflect the map's contents
        assertEquals("Key set size should match map size", 3, keySet.size());
        assertTrue("Key set should contain 'one'", keySet.contains("one"));
        assertTrue("Key set should contain 'two'", keySet.contains("two"));
        assertTrue("Key set should contain 'three'", keySet.contains("three"));
        assertTrue("Key set should contain all expected keys",
                keySet.containsAll(Arrays.asList("one", "two", "three")));

        // Iterating over the key set should yield exactly the map's keys
        Set<String> iteratedKeys = new HashSet<>();
        for (String k : keySet) {
            iteratedKeys.add(k);
        }
        assertEquals("Iterated keys should equal the original keys",
                new HashSet<>(Arrays.asList("one", "two", "three")), iteratedKeys);

        // Removing a key via the key set should remove the entry from the map
        assertTrue("Removing 'two' via keySet should succeed", keySet.remove("two"));
        assertFalse("Map should no longer contain key 'two'", map.containsKey("two"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertFalse("Key set should no longer contain 'two'", keySet.contains("two"));
        assertEquals("Key set size should reflect removal", 2, keySet.size());

        // Clearing the key set should clear the map
        keySet.clear();
        assertTrue("Map should be empty after clearing keySet", map.isEmpty());
        assertTrue("Key set should be empty after clear()", keySet.isEmpty());
    }
}
