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
        // Create a TrackingMap with an underlying HashMap and populate it with two entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the entry set and verify its initial size
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals("Initial entrySet size should be 2", 2, entrySet.size());

        // Grab one entry via iterator and modify its value using setValue()
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        Map.Entry<String, Integer> entry = iterator.next();
        String key = entry.getKey();
        Integer oldValue = entry.getValue();
        Integer newValue = oldValue + 10;
        entry.setValue(newValue);

        // Verify that the map reflects the updated value
        assertEquals("Map should contain the updated value for the key",
                newValue, map.get(key));

        // Remove the same entry via the entrySet view
        boolean removed = entrySet.remove(entry);
        assertTrue("Entry should be removable via entrySet.remove()", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey(key));
        assertEquals("EntrySet size should decrease after removal", 1, entrySet.size());

        // Add a new entry directly to the map and verify the entrySet view updates
        map.put("gamma", 3);
        assertTrue("EntrySet should reflect newly added entry", map.containsKey("gamma"));
        assertEquals("EntrySet size should reflect addition", 2, entrySet.size());

        // Verify that the entrySet still contains the remaining original entry ("beta")
        assertTrue("EntrySet should still contain the remaining original entry",
                entrySet.stream().anyMatch(e -> "beta".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())));
    }
}
