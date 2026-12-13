package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#get(Object)}.
 */
public class ThreadedLRUCacheStrategy_get_1_SUTest {

    @Test
    public void testGet() {
        // Create a cache with a small capacity so we can test eviction.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<String, String>(2);

        // 1. Getting a non‑existent key should return null.
        assertNull("Cache should return null for missing key", cache.get("missing"));

        // 2. Populate the cache.
        cache.put("a", "Alpha");
        cache.put("b", "Beta");

        // Verify that the values are retrievable.
        assertEquals("Alpha", cache.get("a"));
        assertEquals("Beta", cache.get("b"));

        // 3. Access 'a' to make it the most‑recently used entry.
        assertEquals("Alpha", cache.get("a"));

        // 4. Insert a third entry, which should evict the least‑recently used entry ('b').
        cache.put("c", "Gamma");

        // 'b' must have been evicted.
        assertNull("Least‑recently used entry should have been evicted", cache.get("b"));

        // The remaining entries should still be present.
        assertEquals("Alpha", cache.get("a"));
        assertEquals("Gamma", cache.get("c"));

        // 5. Additional sanity check: the cache size should not exceed its capacity.
        // (ThreadedLRUCacheStrategy does not expose size directly, but we can infer it.)
        // After the eviction we should be able to add another entry without further evictions.
        cache.put("d", "Delta");
        // At this point, one of the earlier entries ('a' or 'c') will be evicted.
        // Since 'a' was accessed most recently, 'c' should be evicted.
        assertNull("Entry 'c' should have been evicted after adding 'd'", cache.get("c"));
        assertEquals("Alpha", cache.get("a"));
        assertEquals("Delta", cache.get("d"));
    }
}
