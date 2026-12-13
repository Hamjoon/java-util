package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#entrySet()}.
 */
public class TrackingMap_entrySet_15_STest {

    @Test
    public void testEntrySet() {
        // Create a TrackingMap and populate it with two entries.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>(new HashMap<String, Integer>());
        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the entry set view.
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set must reflect the current size of the map.
        assertEquals("Entry set size should match map size", 2, entrySet.size());

        // Verify that the entry set contains the expected keys and values.
        boolean foundAlpha = false;
        boolean foundBeta = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                foundAlpha = true;
                assertEquals("Value for key 'alpha' should be 1", Integer.valueOf(1), e.getValue());
            } else if ("beta".equals(e.getKey())) {
                foundBeta = true;
                assertEquals("Value for key 'beta' should be 2", Integer.valueOf(2), e.getValue());
            }
        }
        assertTrue("Entry set should contain entry for 'alpha'", foundAlpha);
        assertTrue("Entry set should contain entry for 'beta'", foundBeta);

        // Remove an entry via the iterator of the entry set.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("alpha".equals(e.getKey())) {
                it.remove(); // should remove the mapping from the underlying map as well
                break;
            }
        }

        // After removal, the map and the entry set must be consistent.
        assertFalse("Map should no longer contain key 'alpha' after removal via entrySet iterator",
                map.containsKey("alpha"));
        assertEquals("Entry set size should be decremented after removal", 1, entrySet.size());

        // Adding a new entry to the map must be reflected in the entry set.
        map.put("gamma", 3);
        assertEquals("Entry set size should reflect new entry added to map", 2, entrySet.size());

        boolean foundGamma = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("gamma".equals(e.getKey())) {
                foundGamma = true;
                assertEquals("Value for key 'gamma' should be 3", Integer.valueOf(3), e.getValue());
            }
        }
        assertTrue("Entry set should contain newly added entry for 'gamma'", foundGamma);
    }
}
