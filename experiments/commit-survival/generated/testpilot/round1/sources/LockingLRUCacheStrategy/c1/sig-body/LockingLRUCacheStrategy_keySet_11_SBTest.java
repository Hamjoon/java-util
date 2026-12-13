package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link LockingLRUCacheStrategy#keySet()}.
 */
public class LockingLRUCacheStrategy_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // -----------------------------------------------------------------
        // 1. Verify that keySet returns all keys in the order they are stored.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        Set<String> keys = cache.keySet();
        // LinkedHashMap.keySet() preserves insertion order, so we expect a, b, c.
        assertThat(keys, Matchers.contains("a", "b", "c"));

        // -----------------------------------------------------------------
        // 2. Modifying the returned set must not affect the cache's internal state.
        // -----------------------------------------------------------------
        keys.remove("a");                     // mutate the returned set
        Set<String> keysAfterMutation = cache.keySet();
        // The cache should still contain "a".
        assertTrue("Cache should still contain key 'a' after external set mutation", keysAfterMutation.contains("a"));
        // The order should still be a, b, c.
        assertThat(keysAfterMutation, Matchers.contains("a", "b", "c"));

        // -----------------------------------------------------------------
        // 3. Verify that eviction (LRU) is reflected in keySet.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> evictCache = new LockingLRUCacheStrategy<>(2);
        evictCache.put("x", 10);   // first entry
        evictCache.put("y", 20);   // second entry, cache is full now
        evictCache.put("z", 30);   // third entry triggers eviction of the least‑recently‑used ("x")

        Set<String> evictKeys = evictCache.keySet();
        // After eviction the remaining keys should be "y" then "z" in that order.
        assertThat(evictKeys, Matchers.contains("y", "z"));
    }
}
