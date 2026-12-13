package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

public class CompactMap_entrySet_16_STest {

    @Test
    public void testEntrySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Verify size matches the map size
        assertEquals("Entry set size should match map size", map.size(), entrySet.size());

        // Verify that the entry set contains the expected key/value pairs
        Set<String> expectedKeys = new HashSet<>();
        expectedKeys.add("alpha");
        expectedKeys.add("beta");
        expectedKeys.add("gamma");

        Set<Integer> expectedValues = new HashSet<>();
        expectedValues.add(10);
        expectedValues.add(20);
        expectedValues.add(30);

        Set<String> actualKeys = new HashSet<>();
        Set<Integer> actualValues = new HashSet<>();

        for (Map.Entry<String, Integer> entry : entrySet) {
            actualKeys.add(entry.getKey());
            actualValues.add(entry.getValue());
        }

        assertEquals("Entry set should contain all keys", expectedKeys, actualKeys);
        assertEquals("Entry set should contain all values", expectedValues, actualValues);

        // Verify that the entry set is backed by the map: removing an entry removes it from the map
        Map.Entry<String, Integer> toRemove = null;
        for (Map.Entry<String, Integer> entry : entrySet) {
            if ("beta".equals(entry.getKey())) {
                toRemove = entry;
                break;
            }
        }
        assertNotNull("Entry with key 'beta' should be present", toRemove);
        boolean removed = entrySet.remove(toRemove);
        assertTrue("Removing entry via entrySet should succeed", removed);
        assertFalse("Map should no longer contain key 'beta'", map.containsKey("beta"));
        assertEquals("Map size should decrease after removal", 2, map.size());

        // Verify that modifying an entry's value updates the map
        Map.Entry<String, Integer> toUpdate = null;
        for (Map.Entry<String, Integer> entry : entrySet) {
            if ("alpha".equals(entry.getKey())) {
                toUpdate = entry;
                break;
            }
        }
        assertNotNull("Entry with key 'alpha' should be present", toUpdate);
        Integer oldValue = toUpdate.setValue(99);
        assertEquals("setValue should return the previous value", Integer.valueOf(10), oldValue);
        assertEquals("Map should reflect the updated value", Integer.valueOf(99), map.get("alpha"));

        // Verify iterator remove works and is reflected in the map
        var iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> e = iterator.next();
            if ("gamma".equals(e.getKey())) {
                iterator.remove();
                break;
            }
        }
        assertFalse("Map should no longer contain key 'gamma' after iterator.remove()", map.containsKey("gamma"));
        assertEquals("Final map size should be 1", 1, map.size());
        assertTrue("Remaining key should be 'alpha'", map.containsKey("alpha"));
        assertEquals("Remaining value should be 99", Integer.valueOf(99), map.get("alpha"));
    }
}
