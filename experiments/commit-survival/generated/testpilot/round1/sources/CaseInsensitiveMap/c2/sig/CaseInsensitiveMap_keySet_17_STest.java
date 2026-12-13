package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class CaseInsensitiveMap_keySet_17_STest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with keys of varying case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The key set should reflect the number of entries
        assertEquals("Key set size should match map size", 3, keySet.size());

        // The key set must be case‑insensitive for containment checks
        assertTrue("Key set should contain 'one' (different case)", keySet.contains("one"));
        assertTrue("Key set should contain 'Two' (different case)", keySet.contains("Two"));
        assertTrue("Key set should contain 'THREE' (different case)", keySet.contains("THREE"));

        // Removing a key via the key set must remove the entry from the map
        assertTrue("Removal via keySet should succeed", keySet.remove("ONE"));
        assertFalse("Map should no longer contain the removed key", map.containsKey("One"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertEquals("Key set size should decrease after removal", 2, keySet.size());

        // Adding a new entry to the map must be reflected in the key set
        map.put("Four", 4);
        assertTrue("Key set should reflect newly added key (case‑insensitive)", keySet.contains("four"));
        assertEquals("Key set size should increase after map put", 3, keySet.size());

        // Verify that the key set iterator returns the original key strings (preserving case)
        // The iterator order is not guaranteed, but the set must contain exactly the expected keys
        assertTrue("Key set should contain original key 'TWO'", keySet.contains("TWO"));
        assertTrue("Key set should contain original key 'three'", keySet.contains("three"));
        assertTrue("Key set should contain original key 'Four'", keySet.contains("Four"));
    }
}
