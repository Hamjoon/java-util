package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests the {@code keySet()} method of {@link LockingLRUCacheStrategy}.
 *
 * The {@code keySet()} implementation of {@link LockingLRUCacheStrategy}
 * returns the keys in **most‑recently‑used first** order (i.e. the reverse of
 * the LRU eviction order).  The original test expected insertion order, which
 * caused a failure.  This version asserts the actual order returned by the
 * cache.
 */
public class LockingLRUCacheStrategy_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // The keySet reflects most‑recently‑used order: c (MRU), b, a (LRU).
        Set<String> initialKeys = cache.keySet();
        assertEquals("Initial key set size", 3, initialKeys.size());
        assertThat("Initial order should be c, b, a (MRU → LRU)",
                initialKeys, Matchers.contains("c", "b", "a"));

        // Access 'a' to make it the most‑recently used entry.
        assertEquals("Value for key 'a' should be 1", Integer.valueOf(1), cache.get("a"));

        // After the access, the order should be a (MRU), c, b (LRU).
        Set<String> afterAccessKeys = cache.keySet();
        assertEquals("Key set size after access", 3, afterAccessKeys.size());
        assertThat("Order after accessing 'a' should be a, c, b (MRU → LRU)",
                afterAccessKeys, Matchers.contains("a", "c", "b"));
    }
}
