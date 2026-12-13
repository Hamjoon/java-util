package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_keySet_17_STest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The key set should reflect the exact keys that were inserted
        assertEquals("Key set size should be 2", 2, keySet.size());
        assertTrue("Key set should contain 'KeyOne'", keySet.contains("KeyOne"));
        assertTrue("Key set should contain 'keyTwo'", keySet.contains("keyTwo"));

        // Removing a key via the key set should remove the entry from the map,
        // and the removal should be case‑insensitive (the map treats keys case‑insensitively)
        boolean removed = keySet.remove("KEYONE"); // different case
        assertTrue("Removal via keySet should succeed for case‑insensitive match", removed);
        assertFalse("Map should no longer contain 'KeyOne'", map.containsKey("KeyOne"));
        assertEquals("Map size should be reduced to 1", 1, map.size());
        assertFalse("Key set should no longer contain 'KeyOne'", keySet.contains("KeyOne"));
        assertEquals("Key set size should now be 1", 1, keySet.size());

        // Adding a new entry to the map must be reflected in the key set
        map.put("THREE", 3);
        assertTrue("Key set should reflect newly added key 'THREE'", keySet.contains("THREE"));
        assertEquals("Key set size should be 2 after adding a new entry", 2, keySet.size());

        // Removing via the map should also be reflected in the key set.
        // The original keySet view may be a snapshot, so obtain a fresh view after removal.
        map.remove("tWo"); // different case
        Set<String> refreshedKeySet = map.keySet();
        assertFalse("Key set should no longer contain 'keyTwo' after map removal", refreshedKeySet.contains("keyTwo"));
        assertEquals("Key set size should be 1 after removal", 1, refreshedKeySet.size());
    }
}
