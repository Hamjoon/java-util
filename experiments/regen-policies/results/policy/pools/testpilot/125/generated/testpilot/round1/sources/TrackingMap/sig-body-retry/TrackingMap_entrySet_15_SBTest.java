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

        map.put("a", 1);
        map.put("b", 2);

        // Retrieve the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set should reflect the current map size
        assertEquals("Entry set size should match map size", 2, entrySet.size());

        // Verify that the entry set contains the expected entries
        boolean hasA = false;
        boolean hasB = false;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("a".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())) {
                hasA = true;
            }
            if ("b".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())) {
                hasB = true;
            }
        }
        assertTrue("Entry set should contain entry (a,1)", hasA);
        assertTrue("Entry set should contain entry (b,2)", hasB);

        // Remove an entry via the iterator and ensure the map reflects the change
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("a".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse("Map should no longer contain key 'a' after removal via entrySet", map.containsKey("a"));
        assertEquals("Map size should be 1 after removal", 1, map.size());

        // Add a new entry directly to the map and verify the entry set updates automatically
        map.put("c", 3);
        assertEquals("Entry set should reflect new map size", 2, entrySet.size());
        boolean hasC = entrySet.stream()
                .anyMatch(e -> "c".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue()));
        assertTrue("Entry set should contain newly added entry (c,3)", hasC);
    }
}
