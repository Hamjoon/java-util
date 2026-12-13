package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

/**
 * Tests for {@link TrackingMap#entrySet()}.
 */
public class TrackingMap_entrySet_15_STest {

    @Test
    public void testEntrySet() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not have a no‑arg constructor, so we wrap a regular HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<String, Integer>());
        map.put("alpha", 10);
        map.put("beta", 20);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set must reflect the current contents of the map
        assertEquals("Entry set size should match map size", 2, entrySet.size());

        // Verify that both expected entries are present
        boolean foundAlpha = false;
        boolean foundBeta = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                foundAlpha = true;
                assertEquals("Value for 'alpha' should be 10", Integer.valueOf(10), e.getValue());
            } else if ("beta".equals(e.getKey())) {
                foundBeta = true;
                assertEquals("Value for 'beta' should be 20", Integer.valueOf(20), e.getValue());
            }
        }
        assertTrue("Entry set should contain key 'alpha'", foundAlpha);
        assertTrue("Entry set should contain key 'beta'", foundBeta);

        // Remove an entry via the entry set iterator and verify the map updates
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("alpha".equals(e.getKey())) {
                it.remove(); // remove the entry from the set (and thus from the map)
                break;
            }
        }
        assertFalse("Map should no longer contain key 'alpha' after removal via entrySet", map.containsKey("alpha"));
        assertEquals("Map size should be 1 after removal", 1, map.size());
        assertEquals("Entry set size should also be 1 after removal", 1, entrySet.size());

        // Add a new entry directly to the map and verify the entry set reflects it
        map.put("gamma", 30);
        assertEquals("Map size should be 2 after adding a new entry", 2, map.size());
        assertEquals("Entry set size should be 2 after map mutation", 2, entrySet.size());

        // Verify the newly added entry appears in the entry set
        boolean foundGamma = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("gamma".equals(e.getKey())) {
                foundGamma = true;
                assertEquals("Value for 'gamma' should be 30", Integer.valueOf(30), e.getValue());
            }
        }
        assertTrue("Entry set should contain the newly added key 'gamma'", foundGamma);
    }
}
