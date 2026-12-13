package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class CaseInsensitiveMap_keySet_12_SBTest {

    @Test
    public void testKeySet() {
        // Create a map with mixed‑case string keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Apple", 1);
        map.put("banana", 2);
        map.put("Cherry", 3);

        // Obtain the key set
        Set<String> keySet = map.keySet();

        // Size should reflect the number of entries
        assertEquals(3, keySet.size());

        // contains() must be case‑insensitive
        assertTrue(keySet.contains("apple"));
        assertTrue(keySet.contains("BANANA"));
        assertFalse(keySet.contains("Durian"));

        // The iterator must return the original keys (preserving case)
        List<String> iteratedKeys = new ArrayList<>();
        for (String k : keySet) {
            iteratedKeys.add(k);
        }
        assertThat(iteratedKeys, Matchers.containsInAnyOrder("Apple", "banana", "Cherry"));

        // toArray(T[]) must also return the original keys
        String[] array = keySet.toArray(new String[0]);
        assertThat(Arrays.asList(array), Matchers.containsInAnyOrder("Apple", "banana", "Cherry"));

        // Removing via the key set must be case‑insensitive and affect the map
        boolean removed = keySet.remove("CHERRY");
        assertTrue("Key should be removed", removed);
        assertEquals(2, keySet.size());
        assertFalse("Map should no longer contain the removed key", map.containsKey("Cherry"));
        assertFalse(keySet.contains("cherry"));
    }
}
