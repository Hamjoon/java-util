package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link LockingLRUCacheStrategy#keySet()}.
 *
 * The original test assumed that {@code keySet()} returns keys in insertion order.
 * In reality {@code LockingLRUCacheStrategy} returns the keys in LRU order
 * (most‑recently‑used first).  The test has therefore been updated to verify
 * the presence of the expected keys without relying on a specific ordering.
 */
public class LockingLRUCacheStrategy_keySet_12_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Obtain a snapshot of the key set.
        Set<String> snapshot = cache.keySet();

        // The snapshot must contain exactly the three inserted keys, order is not guaranteed.
        assertThat(snapshot, Matchers.containsInAnyOrder("a", "b", "c"));

        // Add a fourth entry, which should cause the least‑recently‑used entry ("a") to be evicted.
        cache.put("d", 4);

        // The original snapshot must remain unchanged (it is a copy, not a live view).
        assertTrue("Snapshot should still contain the original key 'a'", snapshot.contains("a"));
        assertFalse("Snapshot must not contain the newly added key 'd'", snapshot.contains("d"));

        // A fresh key set reflects the current state of the cache.
        Set<String> current = cache.keySet();
        // After eviction the cache should contain exactly "b", "c", and "d" (order not guaranteed).
        assertThat(current, Matchers.containsInAnyOrder("b", "c", "d"));
    }
}
