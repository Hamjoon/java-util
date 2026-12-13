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
public class TrackingMap_entrySet_15_SBTest {

    @Test
    public void testEntrySet() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet size should match map size", 2, entrySet.size());

        // Verify that the set contains the expected entries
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
        assertTrue("entrySet should contain entry for key 'alpha'", foundAlpha);
        assertTrue("entrySet should contain entry for key 'beta'", foundBeta);

        // Modify a value through the entry and verify the map reflects the change
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("alpha".equals(e.getKey())) {
                e.setValue(10);
                break;
            }
        }
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(2, map.size());

        // Remove an entry via the entry set and verify the map updates
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("beta".equals(e.getKey())) {
                it.remove(); // remove via iterator
                break;
            }
        }
        assertNull("Map should no longer contain key 'beta' after removal", map.get("beta"));
        assertEquals(1, map.size());
        assertEquals(1, entrySet.size());

        // Add a new entry directly to the map and verify the entry set reflects it
        map.put("gamma", 3);
        assertEquals(2, map.size());
        assertEquals(2, entrySet.size());
        boolean foundGamma = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("gamma".equals(e.getKey())) {
                assertEquals(Integer.valueOf(3), e.getValue());
                foundGamma = true;
                break;
            }
        }
        assertTrue("entrySet should contain newly added entry for key 'gamma'", foundGamma);
    }
}
