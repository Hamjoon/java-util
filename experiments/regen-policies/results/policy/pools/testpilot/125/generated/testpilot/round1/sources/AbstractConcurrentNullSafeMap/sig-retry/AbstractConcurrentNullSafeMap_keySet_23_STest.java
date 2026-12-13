package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_keySet_23_STest {

    @Test
    public void testKeySet() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Populate the map
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // Basic assertions about the key set
        assertNotNull("keySet should not be null", keySet);
        assertEquals("keySet size should match map size", map.size(), keySet.size());
        assertTrue("keySet should contain 'one'", keySet.contains("one"));
        assertTrue("keySet should contain 'two'", keySet.contains("two"));
        assertTrue("keySet should contain 'three'", keySet.contains("three"));

        // Verify that the key set is a live view: adding a new entry updates the set
        map.put("four", 4);
        assertTrue("keySet should reflect newly added key 'four'", keySet.contains("four"));
        assertEquals("keySet size should have increased", 4, keySet.size());

        // Verify that removing a key via the key set removes it from the map
        boolean removed = keySet.remove("two");
        assertTrue("Removing 'two' via keySet should succeed", removed);
        assertFalse("Map should no longer contain key 'two'", map.containsKey("two"));
        assertEquals("Map size should decrease after removal via keySet", 3, map.size());
        assertFalse("keySet should no longer contain 'two'", keySet.contains("two"));

        // Verify that clearing the key set clears the map
        keySet.clear();
        assertTrue("Map should be empty after clearing keySet", map.isEmpty());
        assertTrue("keySet should be empty after clear()", keySet.isEmpty());
    }
}
