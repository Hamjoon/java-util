package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_keySet_12_STest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and add two keys that differ only by case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);
        map.put("key", 2); // should replace the previous entry

        // The map must contain only one entry (case‑insensitive view)
        assertEquals("Map should contain a single entry after case‑insensitive put", 1, map.size());
        assertEquals("Value for any case variation must be the last one stored", Integer.valueOf(2), map.get("KEY"));

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The key set must reflect the single logical key and be case‑insensitive
        assertEquals("Key set size must match map size", 1, keySet.size());
        assertTrue("Key set must contain the original key (preserving case)", keySet.contains("Key"));
        // The key set is case‑insensitive, so it should also contain the lower‑case variant
        assertTrue("Key set must contain a different‑cased string (set is case‑insensitive)", keySet.contains("key"));

        // The key set should be backed by the map – adding a new entry updates the set
        map.put("Another", 3);
        assertTrue("Key set must reflect newly added key", keySet.contains("Another"));
        assertEquals("Key set size must now be 2", 2, keySet.size());

        // Removing via the key set must remove the entry from the map
        boolean removed = keySet.remove("Key");
        assertTrue("Removing the key via keySet should succeed", removed);
        assertFalse("Map must no longer contain the removed key", map.containsKey("Key"));
        assertTrue("Map must now contain only the remaining entry", map.containsKey("Another"));
        assertEquals("Map size must be 1 after removal", 1, map.size());

        // Removing the last key empties the map
        keySet.remove("Another");
        assertTrue("Map should be empty after removing all keys via keySet", map.isEmpty());
        assertTrue("Key set should also be empty", keySet.isEmpty());
    }
}
