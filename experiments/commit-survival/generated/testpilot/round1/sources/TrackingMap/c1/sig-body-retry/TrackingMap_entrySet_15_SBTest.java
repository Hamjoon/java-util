package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_entrySet_15_SBTest {

    @Test
    public void testEntrySet() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic non‑null and size checks
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet size should match map size", 2, entrySet.size());

        // Verify that the set contains the expected entries
        boolean foundAlpha = false;
        boolean foundBeta = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                foundAlpha = true;
                assertEquals("Value for 'alpha' should be 1", Integer.valueOf(1), e.getValue());
            } else if ("beta".equals(e.getKey())) {
                foundBeta = true;
                assertEquals("Value for 'beta' should be 2", Integer.valueOf(2), e.getValue());
            }
        }
        assertTrue("Entry for key 'alpha' must be present", foundAlpha);
        assertTrue("Entry for key 'beta' must be present", foundBeta);

        // Remove an entry via the entry set and verify map reflects the change
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        Map.Entry<String, Integer> first = it.next();
        it.remove(); // removes the first entry from the backing map
        assertEquals("Map size should decrease after removal via entrySet", 1, map.size());
        assertEquals("Entry set size should match map size after removal", 1, entrySet.size());

        // Add a new entry directly to the map and verify the entry set updates
        map.put("gamma", 3);
        assertEquals("Map size should be 2 after adding a new entry", 2, map.size());
        assertEquals("Entry set size should reflect new entry", 2, entrySet.size());

        // Ensure the new entry appears in the entry set
        boolean foundGamma = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("gamma".equals(e.getKey())) {
                foundGamma = true;
                assertEquals("Value for 'gamma' should be 3", Integer.valueOf(3), e.getValue());
            }
        }
        assertTrue("Entry for key 'gamma' must be present after insertion", foundGamma);
    }
}
