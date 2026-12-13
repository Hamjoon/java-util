package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.Arrays;
import java.util.Set;

import static org.junit.Assert.*;

public class LRUCache_keySet_11_STest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity larger than the number of entries we will add
        LRUCache<String, Integer> cache = new LRUCache<>(10);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the key set view – note that LRUCache.keySet() returns a snapshot,
        // therefore we need to re‑obtain it after each mutation to see the latest state.
        Set<String> keys = cache.keySet();

        // The view should contain exactly the keys we inserted
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("a", "b", "c")));

        // Removing an entry from the cache must be reflected in the key set view
        cache.remove("b");
        keys = cache.keySet();                     // re‑fetch snapshot
        assertFalse(keys.contains("b"));
        assertEquals(2, keys.size());

        // Adding a new entry to the cache must be reflected in the key set view
        cache.put("d", 4);
        keys = cache.keySet();                     // re‑fetch snapshot
        assertTrue(keys.contains("d"));
        assertEquals(3, keys.size());

        // The key set view should support removal which in turn removes the entry from the cache
        boolean removed = keys.remove("c");
        assertTrue("keySet.remove should return true for an existing key", removed);
        assertFalse(cache.containsKey("c"));
        keys = cache.keySet();                     // re‑fetch snapshot after removal
        assertEquals(2, keys.size());

        // Verify that the remaining keys are exactly the ones we expect
        assertTrue(keys.containsAll(Arrays.asList("a", "d")));
    }
}
