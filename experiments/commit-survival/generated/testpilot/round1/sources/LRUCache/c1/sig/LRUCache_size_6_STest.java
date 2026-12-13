package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code size()} method of {@link LRUCache}.
 */
public class LRUCache_size_6_STest {

    @Test
    public void testSize() {
        // Create a cache with a maximum of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Initially the cache is empty.
        assertEquals("Cache should start empty", 0, cache.size());

        // Add two entries and verify the size.
        cache.put(1, "one");
        cache.put(2, "two");
        assertEquals("Cache size after two puts", 2, cache.size());

        // Add a third entry – cache should now be full.
        cache.put(3, "three");
        assertEquals("Cache size after reaching capacity", 3, cache.size());

        // Adding a fourth entry should evict the least‑recently‑used (key 1).
        cache.put(4, "four");
        assertEquals("Cache size should stay at max capacity after eviction", 3, cache.size());
        assertNull("Least‑recently‑used entry should have been evicted", cache.get(1));
        assertThat("Cache should still contain the newly added entry",
                cache.get(4), Matchers.is("four"));

        // Access key 2 to make it most‑recently‑used, then add another entry.
        cache.get(2);
        cache.put(5, "five");
        assertEquals("Cache size remains at capacity after second eviction", 3, cache.size());
        assertNull("Key 3 should now be evicted (it was LRU after accessing 2)", cache.get(3));

        // Remove an entry explicitly and verify the size decreases.
        cache.remove(2);
        assertEquals("Cache size after explicit removal", 2, cache.size());
        assertNull("Removed entry should no longer be present", cache.get(2));
    }
}
