package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import static org.junit.Assert.*;

public class CompactMap_entrySet_15_STest {

    @Test
    public void testEntrySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic non‑null and size checks
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet size should match map size", map.size(), entrySet.size());

        // Verify that the entry set contains exactly the expected entries
        Set<String> expectedKeys = new HashSet<>();
        expectedKeys.add("one");
        expectedKeys.add("two");
        expectedKeys.add("three");

        Set<Integer> expectedValues = new HashSet<>();
        expectedValues.add(1);
        expectedValues.add(2);
        expectedValues.add(3);

        for (Map.Entry<String, Integer> e : entrySet) {
            assertTrue("Unexpected key in entrySet: " + e.getKey(), expectedKeys.contains(e.getKey()));
            assertTrue("Unexpected value in entrySet: " + e.getValue(), expectedValues.contains(e.getValue()));
        }

        // Test that modifying an entry's value updates the map
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("two".equals(e.getKey())) {
                Integer old = e.setValue(22);
                assertEquals("setValue should return the previous value", Integer.valueOf(2), old);
                assertEquals("Map should reflect the updated value", Integer.valueOf(22), map.get("two"));
                break;
            }
        }

        // Test that removing an entry via the entrySet removes it from the map
        Map.Entry<String, Integer> toRemove = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("three".equals(e.getKey())) {
                toRemove = e;
                break;
            }
        }
        assertNotNull("Entry to remove should have been found", toRemove);
        boolean removed = entrySet.remove(toRemove);
        assertTrue("remove should return true for existing entry", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("three"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertEquals("Entry set size should reflect map size after removal", 2, entrySet.size());

        // Ensure that the entry set is still backed by the map after modifications
        map.put("four", 4);
        assertTrue("Newly added key should appear in entrySet", 
                   entrySet.stream().anyMatch(e -> "four".equals(e.getKey()) && e.getValue().equals(4)));
    }
}
