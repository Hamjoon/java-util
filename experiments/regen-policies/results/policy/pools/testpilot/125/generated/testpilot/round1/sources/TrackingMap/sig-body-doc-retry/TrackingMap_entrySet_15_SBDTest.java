package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_entrySet_15_SBDTest {

    @Test
    public void testEntrySet() {
        // Create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Verify the entry set reflects the current map contents
        assertEquals("Entry set size should match map size", 2, entrySet.size());
        assertTrue("Entry set should contain key 'a'",
                entrySet.stream().anyMatch(e -> e.getKey().equals("a") && e.getValue().equals(1)));
        assertTrue("Entry set should contain key 'b'",
                entrySet.stream().anyMatch(e -> e.getKey().equals("b") && e.getValue().equals(2)));

        // Modify a value through the entry and verify the map reflects the change
        for (Map.Entry<String, Integer> entry : entrySet) {
            if (entry.getKey().equals("a")) {
                entry.setValue(10);
                break;
            }
        }
        assertEquals("Map should reflect updated value for key 'a'",
                Integer.valueOf(10), map.get("a"));

        // Remove an entry via the iterator and verify the map is updated
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> e = iterator.next();
            if (e.getKey().equals("b")) {
                iterator.remove();
            }
        }
        assertFalse("Map should no longer contain key 'b' after removal via entrySet iterator",
                map.containsKey("b"));
        assertEquals("Map size should be 1 after removal", 1, map.size());

        // Add a new entry to the map and verify the entry set view updates automatically
        map.put("c", 3);
        assertEquals("Entry set should reflect newly added entry", 2, entrySet.size());
        assertTrue("Entry set should now contain key 'c'",
                entrySet.stream().anyMatch(e -> e.getKey().equals("c") && e.getValue().equals(3)));
    }
}
