package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class CaseInsensitiveMap_keySet_12_SDTest {

    @Test
    public void testKeySet() {
        // Create a case‑insensitive map and populate it with keys of varying case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The set should contain the original keys (preserving case) and have the correct size
        assertEquals(3, keySet.size());
        assertTrue(keySet.contains("One"));
        assertTrue(keySet.contains("two"));
        assertTrue(keySet.contains("THREE"));

        // The set should not contain a different‑cased representation of an existing key
        assertFalse(keySet.contains("ONE"));
        assertFalse(keySet.contains("Two"));
        assertFalse(keySet.contains("three"));

        // Removing a key via the set must remove it from the map as well
        assertTrue(keySet.remove("two"));
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());
        assertEquals(2, keySet.size());

        // Adding a new entry to the map must be reflected in the key set
        map.put("Four", 4);
        assertTrue(keySet.contains("Four"));
        assertEquals(3, keySet.size());

        // Updating an existing entry with a different case must not change the key stored in the set
        map.put("ONE", 10); // should replace the value for "One"
        assertTrue(keySet.contains("One"));
        assertFalse(keySet.contains("ONE"));
        assertEquals(Integer.valueOf(10), map.get("One"));
        assertEquals(Integer.valueOf(10), map.get("ONE")); // case‑insensitive get works
        assertEquals(3, keySet.size());
    }
}
