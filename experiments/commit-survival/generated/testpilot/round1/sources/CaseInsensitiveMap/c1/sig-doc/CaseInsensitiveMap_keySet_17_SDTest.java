package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_keySet_17_SDTest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);

        // The keySet view should reflect the current contents of the map
        Set<String> keySet = map.keySet();
        assertEquals("keySet size should match map size", 3, keySet.size());
        assertTrue("keySet should contain the original key \"One\"", keySet.contains("One"));
        assertTrue("keySet should contain the original key \"two\"", keySet.contains("two"));
        assertTrue("keySet should contain the original key \"THREE\"", keySet.contains("THREE"));

        // Removing a key via the set must remove the mapping from the map
        assertTrue("Removing \"two\" via keySet should succeed", keySet.remove("two"));
        assertFalse("Map should no longer contain key \"two\" after removal", map.containsKey("two"));
        assertEquals("Map size should decrease after removal via keySet", 2, map.size());
        assertEquals("keySet size should stay in sync with map size", 2, keySet.size());

        // Adding a new entry to the map must be reflected in the keySet view
        map.put("Four", 4);
        assertTrue("keySet should reflect newly added key \"Four\"", keySet.contains("Four"));
        assertEquals("Map and keySet sizes should both be 3 after addition", 3, map.size());
        assertEquals("Map and keySet sizes should both be 3 after addition", 3, keySet.size());

        // Iterator.remove() on the keySet must also remove the entry from the map
        Iterator<String> it = keySet.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("One".equals(k)) {
                it.remove(); // remove via iterator
            }
        }
        assertFalse("Map should no longer contain key \"One\" after iterator removal", map.containsKey("One"));
        assertFalse("keySet should no longer contain \"One\" after iterator removal", keySet.contains("One"));
        assertEquals("Map size should be 2 after iterator removal", 2, map.size());
        assertEquals("keySet size should be 2 after iterator removal", 2, keySet.size());

        // Verify case‑insensitive lookup still works after the above mutations
        assertTrue("Lookup should be case‑insensitive for existing key \"four\"", map.containsKey("FOUR"));
        assertEquals("Value for case‑insensitive key \"four\" should be 4", Integer.valueOf(4), map.get("fOuR"));
    }
}
