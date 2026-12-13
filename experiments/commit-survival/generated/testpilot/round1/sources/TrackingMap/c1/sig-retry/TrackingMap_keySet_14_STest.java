package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.Arrays;

public class TrackingMap_keySet_14_STest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the live key set view
        Set<String> keys = map.keySet();

        // ---- Initial state assertions ----
        assertEquals("Key set should contain three elements", 3, keys.size());
        assertTrue("Key set should contain 'one'", keys.contains("one"));
        assertTrue("Key set should contain all inserted keys",
                keys.containsAll(Arrays.asList("one", "two", "three")));

        // ---- Remove a key via the set and verify map updates ----
        assertTrue("Removing 'two' via key set should succeed", keys.remove("two"));
        assertFalse("Map should no longer contain key 'two'", map.containsKey("two"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertEquals("Key set size should reflect removal", 2, keys.size());
        assertFalse("Key set should no longer contain 'two'", keys.contains("two"));

        // ---- Add a new entry to the map and verify the key set reflects it ----
        map.put("four", 4);
        assertTrue("Key set should reflect newly added key 'four'", keys.contains("four"));
        assertEquals("Key set size should increase after map put", 3, keys.size());

        // ---- Remove a key via the iterator of the key set ----
        Iterator<String> iterator = keys.iterator();
        while (iterator.hasNext()) {
            String k = iterator.next();
            if ("one".equals(k)) {
                iterator.remove();
            }
        }
        assertFalse("Map should no longer contain key 'one' after iterator removal", map.containsKey("one"));
        assertFalse("Key set should no longer contain 'one' after iterator removal", keys.contains("one"));
        assertEquals("Map size should reflect iterator removal", 2, map.size());
        assertEquals("Key set size should reflect iterator removal", 2, keys.size());

        // ---- Clear the map and ensure the key set becomes empty ----
        map.clear();
        assertTrue("Key set should be empty after map.clear()", keys.isEmpty());
        assertEquals("Map should be empty after clear", 0, map.size());
    }
}
