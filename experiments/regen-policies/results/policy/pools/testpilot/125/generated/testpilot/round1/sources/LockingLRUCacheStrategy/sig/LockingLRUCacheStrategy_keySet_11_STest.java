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
public class LockingLRUCacheStrategy_keySet_11_STest {

    @Test
    public void testKeySet() {
        // Create a cache with a small max size so we can trigger eviction.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that keySet reflects the three inserted keys.
        Set<String> keys = cache.keySet();
        assertThat(keys, Matchers.containsInAnyOrder("a", "b", "c"));
        assertEquals(3, keys.size());

        // The set returned by keySet should be unmodifiable – attempts to modify it must fail.
        try {
            keys.add("x");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Insert a fourth entry, causing the LRU entry ("a") to be evicted.
        cache.put("d", 4);

        // Obtain a fresh keySet view after eviction.
        Set<String> keysAfterEviction = cache.keySet();
        assertThat(keysAfterEviction, Matchers.containsInAnyOrder("b", "c", "d"));
        assertEquals(3, keysAfterEviction.size());
        assertFalse("Evicted key should no longer be present", keysAfterEviction.contains("a"));
    }
}
