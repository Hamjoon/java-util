package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_entrySet_15_SDTest {

    @Test
    public void testEntrySet() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 10);
        map.put("beta", 20);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic sanity checks
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet size should match map size", 2, entrySet.size());

        // Verify that the expected entries are present
        boolean hasAlpha = false;
        boolean hasBeta = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                hasAlpha = true;
                assertEquals(Integer.valueOf(10), e.getValue());
            } else if ("beta".equals(e.getKey())) {
                hasBeta = true;
                assertEquals(Integer.valueOf(20), e.getValue());
            }
        }
        assertTrue("entrySet should contain entry for key 'alpha'", hasAlpha);
        assertTrue("entrySet should contain entry for key 'beta'", hasBeta);

        // Remove an entry via the iterator of the entry set
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("alpha".equals(e.getKey())) {
                it.remove(); // should remove the mapping from the map as well
            }
        }

        // Verify removal is reflected in both map and entry set
        assertFalse("Map should no longer contain key 'alpha'", map.containsKey("alpha"));
        assertEquals("Map size should be 1 after removal", 1, map.size());
        assertEquals("Entry set size should be 1 after removal", 1, entrySet.size());

        // Add a new entry to the map and ensure the entry set view updates automatically
        map.put("gamma", 30);
        assertEquals("Map size should be 2 after adding new entry", 2, map.size());
        assertEquals("Entry set size should reflect new entry", 2, entrySet.size());

        // Confirm the newly added entry appears in the entry set
        boolean hasGamma = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("gamma".equals(e.getKey())) {
                hasGamma = true;
                assertEquals(Integer.valueOf(30), e.getValue());
            }
        }
        assertTrue("entrySet should contain entry for key 'gamma'", hasGamma);
    }
}
