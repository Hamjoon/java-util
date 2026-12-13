package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link LockingLRUCacheStrategy#putAll(Map)}.
 */
public class LockingLRUCacheStrategy_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a small max size so we can verify eviction.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // First putAll – fill the cache to its capacity.
        Map<String, Integer> first = new HashMap<>();
        first.put("a", 1);
        first.put("b", 2);
        cache.putAll(first);

        // Verify that both entries are present.
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));

        // Second putAll – add two new entries, causing the oldest ones to be evicted.
        Map<String, Integer> second = new HashMap<>();
        second.put("c", 3);
        second.put("d", 4);
        cache.putAll(second);

        // Cache size must still respect the max size.
        assertEquals(2, cache.size());

        // The original entries should have been evicted (LRU policy).
        assertNull(cache.get("a"));
        assertNull(cache.get("b"));

        // The new entries must be present.
        assertEquals(Integer.valueOf(3), cache.get("c"));
        assertEquals(Integer.valueOf(4), cache.get("d"));

        // Verify that a null argument results in a NullPointerException.
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
