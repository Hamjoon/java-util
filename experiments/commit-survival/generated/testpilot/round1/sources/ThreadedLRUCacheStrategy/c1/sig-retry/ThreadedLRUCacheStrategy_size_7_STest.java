package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#size()}.
 */
public class ThreadedLRUCacheStrategy_size_7_STest {

    @Test
    public void testSize() {
        // Create a cache with a maximum of 3 entries.
        // ThreadedLRUCacheStrategy requires two int arguments: maxSize and concurrencyLevel.
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(3, 1);

        // Initially the cache should be empty.
        assertThat("Initial size should be 0", cache.size(), Matchers.is(0));

        // Add a single entry and verify size increments.
        cache.put("key1", "value1");
        assertThat("Size after one put", cache.size(), Matchers.is(1));

        // Fill the cache to its capacity.
        cache.put("key2", "value2");
        cache.put("key3", "value3");
        assertThat("Size after reaching capacity", cache.size(), Matchers.is(3));

        // Adding a fourth entry should evict the least‑recently‑used entry,
        // keeping the size constant at the configured maximum.
        cache.put("key4", "value4");
        assertThat("Size after eviction (still at max capacity)", cache.size(), Matchers.is(3));

        // Verify that the evicted key is no longer present.
        assertNull("LRU entry should have been evicted", cache.get("key1"));

        // Remove an existing entry and verify size decrements.
        cache.remove("key2");
        assertThat("Size after explicit removal", cache.size(), Matchers.is(2));

        // Clear the cache and ensure size returns to zero.
        cache.clear();
        assertThat("Size after clear", cache.size(), Matchers.is(0));
    }
}
