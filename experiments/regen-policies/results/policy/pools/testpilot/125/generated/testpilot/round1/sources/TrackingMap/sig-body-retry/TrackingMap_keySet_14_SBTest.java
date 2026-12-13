package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_keySet_14_SBTest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it
        // TrackingMap does not have a no‑arg constructor; wrap an empty HashMap instead
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);

        // Retrieve the key set
        Set<String> keySet = map.keySet();

        // Basic assertions about the key set contents
        assertNotNull("keySet should not be null", keySet);
        assertEquals("keySet size should match map size", 2, keySet.size());
        assertTrue("keySet should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("keySet should contain 'beta'", keySet.contains("beta"));

        // Adding a new entry to the map should be reflected in the key set
        map.put("gamma", 3);
        assertTrue("keySet should reflect newly added key 'gamma'", keySet.contains("gamma"));
        assertEquals("keySet size should update after adding a new entry", 3, keySet.size());

        // Removing a key via the iterator of the key set should remove it from the map as well
        Iterator<String> iterator = keySet.iterator();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        String removedKey = iterator.next();
        iterator.remove();

        assertFalse("Map should no longer contain the removed key", map.containsKey(removedKey));
        assertFalse("Key set should no longer contain the removed key", keySet.contains(removedKey));
        assertEquals("Map size should decrement after removal via keySet iterator", 2, map.size());
        assertEquals("Key set size should match map size after removal", 2, keySet.size());
    }
}
