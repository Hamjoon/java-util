package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.Iterator;
import java.util.Arrays;

/**
 * Tests the {@code keySet()} view of {@link TrackingMap}.
 */
public class TrackingMap_keySet_14_SDTest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it with three entries
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the key set view
        Set<String> keys = map.keySet();

        // The key set must reflect the map's contents
        assertEquals("Key set size should match map size", 3, keys.size());
        assertTrue("Key set should contain all inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // Remove a key via the iterator of the key set
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("b".equals(k)) {
                it.remove(); // should also remove the entry from the map
            }
        }

        // Verify that the removal is reflected in both the map and the key set
        assertFalse("Map should no longer contain key 'b' after iterator removal", map.containsKey("b"));
        assertFalse("Key set should no longer contain 'b' after iterator removal", keys.contains("b"));
        assertEquals("Map size should be reduced after removal", 2, map.size());

        // Add a new entry directly to the map and ensure the key set sees it
        map.put("d", 4);
        assertTrue("Key set should reflect newly added key 'd'", keys.contains("d"));
        assertEquals("Key set size should increase after map put", 3, keys.size());

        // Remove a key via the Set's remove method
        boolean removed = keys.remove("a");
        assertTrue("Removing 'a' via keySet.remove should succeed", removed);
        assertFalse("Map should no longer contain key 'a' after keySet.remove", map.containsKey("a"));
        assertEquals("Map size should reflect removal via keySet", 2, map.size());

        // Clear the key set and verify that the map is also cleared
        keys.clear();
        assertTrue("Map should be empty after keySet.clear()", map.isEmpty());
        assertTrue("Key set should be empty after clear", keys.isEmpty());
    }
}
