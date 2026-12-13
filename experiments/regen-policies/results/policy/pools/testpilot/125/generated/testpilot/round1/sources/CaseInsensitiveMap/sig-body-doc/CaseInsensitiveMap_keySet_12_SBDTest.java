package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class CaseInsensitiveMap_keySet_12_SBDTest {

    @Test
    public void testKeySet() {
        // Create a map with case‑insensitive keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // 1. Size must match the number of entries
        assertEquals("Key set size should equal map size", 3, keySet.size());

        // 2. The set must contain the original keys (preserving case)
        assertTrue(keySet.contains("One"));
        assertTrue(keySet.contains("two"));
        assertTrue(keySet.contains("THREE"));

        // 3. contains() is case‑insensitive (delegates to map.containsKey)
        assertTrue(keySet.contains("one"));
        assertTrue(keySet.contains("TWO"));
        assertTrue(keySet.contains("three"));

        // 4. Iterator must return the original strings, not the internal case‑insensitive representation
        List<String> iterated = new ArrayList<>();
        for (String k : keySet) {
            iterated.add(k);
        }
        assertThat("Iterator should yield original keys (any order)",
                iterated, Matchers.containsInAnyOrder("One", "two", "THREE"));

        // 5. Removing via the set must affect the underlying map (case‑insensitively)
        assertTrue("Removal should succeed for different case", keySet.remove("ONE"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertFalse("Map should no longer contain the removed key", map.containsKey("One"));
        assertFalse("Key set should no longer contain the removed key", keySet.contains("One"));
        assertFalse("Key set should be case‑insensitive on removal", keySet.contains("one"));

        // 6. Adding a new entry to the map must be reflected in the key set
        map.put("Four", 4);
        assertEquals("Key set should reflect new entry", 3, keySet.size());
        assertTrue(keySet.contains("Four"));
        assertTrue(keySet.contains("four")); // case‑insensitive check

        // 7. toArray() must return the original keys
        Object[] array = keySet.toArray();
        assertEquals("Array length must match key set size", 3, array.length);
        assertThat("toArray should contain original keys (any order)",
                Arrays.asList(array), Matchers.containsInAnyOrder("two", "THREE", "Four"));
    }
}
