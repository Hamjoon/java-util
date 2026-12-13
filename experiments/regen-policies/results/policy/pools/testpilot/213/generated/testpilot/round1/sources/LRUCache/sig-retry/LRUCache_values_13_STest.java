package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LRUCache#values()}.
 */
public class LRUCache_values_13_STest {

    @Test
    public void testValues() {
        // Create a cache with a maximum size of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3,
                new LockingLRUCacheStrategy<Integer, String>());

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // The values collection should reflect insertion order (least‑recently used first).
        assertThat(cache.values(), Matchers.contains("one", "two", "three"));
        assertEquals(3, cache.values().size());

        // Access key 2 – it becomes the most‑recently used entry.
        cache.get(2);
        // Order should now be: 1 (LRU), 3, 2 (MRU)
        assertThat(cache.values(), Matchers.contains("one", "three", "two"));

        // Insert a fourth entry, causing the eldest (key 1) to be evicted.
        cache.put(4, "four");
        // Expected remaining entries: 3 (LRU), 2, 4 (MRU)
        assertThat(cache.values(), Matchers.contains("three", "two", "four"));
        assertEquals(3, cache.values().size());

        // Remove an entry directly and verify the view updates accordingly.
        cache.remove(2);
        assertThat(cache.values(), Matchers.contains("three", "four"));
        assertEquals(2, cache.values().size());
    }
}
