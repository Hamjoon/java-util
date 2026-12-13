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
        // TrackingMap does not have a zero‑argument constructor, so we wrap an empty HashMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Verify the entry set reflects the map contents
        assertEquals("Entry set size should match map size", 2, entrySet.size());

        boolean foundAlpha = false;
        boolean foundBeta = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                assertEquals(Integer.valueOf(1), e.getValue());
                foundAlpha = true;
            } else if ("beta".equals(e.getKey())) {
                assertEquals(Integer.valueOf(2), e.getValue());
                foundBeta = true;
            }
        }
        assertTrue("Entry set should contain key 'alpha'", foundAlpha);
        assertTrue("Entry set should contain key 'beta'", foundBeta);

        // Modify a value through the entry set and verify the map reflects the change
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        Map.Entry<String, Integer> firstEntry = it.next();
        firstEntry.setValue(99);
        assertEquals("Map should reflect updated value via entry set",
                Integer.valueOf(99), map.get(firstEntry.getKey()));

        // Remove an entry via the entry set and verify the map updates
        Map.Entry<String, Integer> toRemove = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("beta".equals(e.getKey())) {
                toRemove = e;
                break;
            }
        }
        assertNotNull("Entry to remove should be found", toRemove);
        boolean removed = entrySet.remove(toRemove);
        assertTrue("Entry should be removed via entry set", removed);
        assertFalse("Map should no longer contain removed key", map.containsKey("beta"));
        assertEquals("Map size should be 1 after removal", 1, map.size());

        // Add a new entry directly to the map and verify the entry set reflects it
        map.put("gamma", 3);
        assertEquals("Entry set should reflect new entry added to map", 2, entrySet.size());
        boolean foundGamma = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("gamma".equals(e.getKey())) {
                assertEquals(Integer.valueOf(3), e.getValue());
                foundGamma = true;
                break;
            }
        }
        assertTrue("Entry set should contain newly added key 'gamma'", foundGamma);
    }
}
