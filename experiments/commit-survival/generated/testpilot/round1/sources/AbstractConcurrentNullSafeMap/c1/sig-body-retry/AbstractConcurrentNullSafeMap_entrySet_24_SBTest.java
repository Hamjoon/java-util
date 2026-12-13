package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_entrySet_24_SBTest {

    @Test
    public void testEntrySet() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
            // no additional behaviour required
        };

        // Populate the map with normal, null‑key and null‑value entries.
        map.put("k1", "v1");
        map.put(null, "nullKeyValue");
        map.put("nullValueKey", null);

        // Obtain the entry set view.
        Set<Map.Entry<String, String>> entrySet = map.entrySet();

        // 1. Size must match the map size.
        assertEquals("Entry set size should equal map size", map.size(), entrySet.size());

        // 2. contains() must recognise entries (including nulls).
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("k1", "v1")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(null, "nullKeyValue")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("nullValueKey", null)));

        // 3. contains() must reject a non‑present entry.
        assertFalse(entrySet.contains(new AbstractMap.SimpleEntry<>("k1", "wrong")));

        // 4. Iterate and rebuild a map – it must be equal to the original map.
        Map<String, String> rebuilt = new HashMap<>();
        for (Map.Entry<String, String> e : entrySet) {
            // verify that the entry objects expose the correct key/value
            assertEquals("Value returned by entry must match map value for key " + e.getKey(),
                    e.getValue(), map.get(e.getKey()));
            rebuilt.put(e.getKey(), e.getValue());
        }
        assertEquals("Rebuilt map from entrySet iterator should equal original map", map, rebuilt);

        // 5. Remove an entry via the entrySet view and verify it disappears from the map.
        Map.Entry<String, String> toRemove = new AbstractMap.SimpleEntry<>("k1", "v1");
        assertTrue("Entry should be removable", entrySet.remove(toRemove));
        assertFalse("Map should no longer contain the removed key", map.containsKey("k1"));
        assertEquals("Map size should decrease after removal", 2, map.size());

        // 6. Clear the map via the entrySet view and verify emptiness.
        entrySet.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
        assertTrue("Entry set should be empty after clear()", entrySet.isEmpty());
    }
}
