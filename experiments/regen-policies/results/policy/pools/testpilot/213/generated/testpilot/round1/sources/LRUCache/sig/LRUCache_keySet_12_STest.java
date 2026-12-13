package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

public class LRUCache_keySet_12_STest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity larger than the number of entries we will add
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain the key set view
        Set<String> keys = cache.keySet();

        // Basic sanity checks
        assertNotNull("keySet() should not return null", keys);
        assertEquals("keySet size should match number of entries", 3, keys.size());
        assertTrue("keySet should contain all inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // Verify that the key set is backed by the cache – removing via the set removes from the cache
        boolean removed = keys.remove("b");
        assertTrue("Removing a key via keySet should succeed", removed);
        assertFalse("Cache should no longer contain the removed key", cache.containsKey("b"));
        assertEquals("Cache size should reflect removal", 2, cache.size());
        assertFalse("keySet should no longer contain the removed key", keys.contains("b"));

        // Adding a new entry to the cache should be reflected in the key set
        cache.put("d", 4);
        assertTrue("keySet should reflect newly added keys", keys.contains("d"));
        assertEquals("keySet size should be updated after addition", 3, keys.size());

        // Ensure the key set reflects the current state of the cache after a clear operation
        cache.clear();
        assertTrue("keySet should be empty after cache.clear()", keys.isEmpty());
        assertEquals("Cache size should be zero after clear", 0, cache.size());
    }
}
