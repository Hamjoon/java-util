package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map;
import java.util.Iterator;
import java.util.HashMap;

/**
 * Tests the {@code entrySet()} view of {@link TrackingMap}.
 */
public class TrackingMap_entrySet_15_SDTest {

    @Test
    public void testEntrySet() {
        // Create a TrackingMap with an underlying HashMap and populate it with a few entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic non‑null and size checks
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet should contain exactly 2 entries", 2, entrySet.size());

        // Verify that each entry reflects the underlying map contents
        for (Map.Entry<String, Integer> entry : entrySet) {
            String key = entry.getKey();
            Integer value = entry.getValue();
            assertTrue("Map should contain key " + key, map.containsKey(key));
            assertEquals("Value for key " + key + " should match map", map.get(key), value);
        }

        // Modify an entry's value via the entry set and ensure the map reflects the change
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if ("alpha".equals(entry.getKey())) {
                entry.setValue(42);
                break;
            }
        }
        assertEquals("Map should reflect the updated value for 'alpha'", Integer.valueOf(42), map.get("alpha"));

        // Remove an entry via the entry set iterator and verify the map updates accordingly
        it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if ("beta".equals(entry.getKey())) {
                it.remove(); // removes the entry from the map as well
                break;
            }
        }
        assertFalse("Map should no longer contain key 'beta' after removal via entrySet", map.containsKey("beta"));
        assertEquals("entrySet size should now be 1 after removal", 1, entrySet.size());

        // Add a new entry directly to the map and confirm the entry set view reflects it
        map.put("gamma", 3);
        assertEquals("entrySet should reflect the newly added entry", 2, entrySet.size());
        assertTrue("entrySet should contain the new key 'gamma'", entrySet.stream()
                .anyMatch(e -> "gamma".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));
    }
}
