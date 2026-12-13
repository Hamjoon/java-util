package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests for {@link LRUCache#values()}.
 */
public class LRUCache_values_12_SBTest {

    @Test
    public void testValues() {
        // Create an LRU cache with a capacity of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3, new LockingLRUCacheStrategy<Integer, String>());

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify that values() reflects all inserted values.
        Collection<String> initialValues = cache.values();
        assertThat(initialValues, Matchers.containsInAnyOrder("one", "two", "three"));
        assertEquals(3, initialValues.size());

        // Access one entry to change its recency.
        cache.get(1); // makes key 1 most recently used

        // Add a fourth entry, causing the least‑recently used entry to be evicted.
        cache.put(4, "four");

        // After eviction, the cache should contain keys 1,3,4 (key 2 should be gone).
        Collection<String> postEvictionValues = cache.values();
        assertThat(postEvictionValues, Matchers.containsInAnyOrder("one", "three", "four"));
        assertEquals(3, postEvictionValues.size());
        assertFalse("Evicted value should not be present", postEvictionValues.contains("two"));
    }
}
