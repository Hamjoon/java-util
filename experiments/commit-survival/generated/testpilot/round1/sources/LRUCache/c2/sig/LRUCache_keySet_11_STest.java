package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

/**
 * Tests for {@link LRUCache#keySet()}.
 */
public class LRUCache_keySet_11_STest {

    @Test
    public void testKeySet() {
        // Create a cache with a generous capacity so that no eviction occurs during the test.
        LRUCache<Integer, String> cache = new LRUCache<>(10);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Obtain the key set view.
        Set<Integer> keys = cache.keySet();

        // The key set must contain exactly the three inserted keys.
        assertEquals("Key set size after inserts", 3, keys.size());
        assertTrue("Key set should contain 1,2,3",
                keys.containsAll(Arrays.asList(1, 2, 3)));

        // Removing a key via the key set must also remove it from the cache.
        assertTrue("Removing key 2 via keySet should succeed", keys.remove(2));
        assertFalse("Cache should no longer contain key 2", cache.containsKey(2));
        assertEquals("Cache size after removal via keySet", 2, cache.size());
        assertFalse("Key set should no longer contain 2", keys.contains(2));

        // Adding a new entry must be reflected in the same key set view.
        cache.put(4, "four");
        assertEquals("Key set size after adding a new entry", 3, keys.size());
        assertTrue("Key set should now contain 1,3,4",
                keys.containsAll(Arrays.asList(1, 3, 4)));
        assertFalse("Key set should not contain removed key 2", keys.contains(2));
    }
}
