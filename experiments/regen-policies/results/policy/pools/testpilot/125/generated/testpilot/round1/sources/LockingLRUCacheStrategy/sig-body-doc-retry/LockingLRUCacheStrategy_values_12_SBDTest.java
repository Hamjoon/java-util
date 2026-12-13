package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.util.Collection;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertFalse;

/**
 * Tests the {@code values()} method of {@link LockingLRUCacheStrategy}.
 *
 * The {@code values()} method returns a snapshot of the cache contents ordered from
 * most‑recently‑used (MRU) to least‑recently‑used (LRU). This test reflects that
 * ordering.
 */
public class LockingLRUCacheStrategy_values_12_SBDTest {

    @Test
    public void testValues() {
        // Create a cache with a capacity of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("A", 1);
        cache.put("B", 2);
        cache.put("C", 3);

        // Access "B" to make it the most‑recently‑used entry.
        cache.get("B");

        // The internal linked list should now be ordered LRU → MRU as: A, C, B.
        // The snapshot returned by values() is ordered MRU → LRU, i.e. B, C, A.
        Collection<Integer> values = cache.values();
        assertThat(values, contains(2, 3, 1));

        // Verify that the collection is a snapshot – later changes to the cache do not affect it.
        cache.put("D", 4); // This insertion evicts the least‑recently‑used entry ("A").
        assertFalse(values.contains(1));

        // After the eviction the cache holds C, B, D with order LRU → MRU: C, B, D.
        // Therefore the snapshot should be ordered MRU → LRU: D, B, C.
        Collection<Integer> newValues = cache.values();
        assertThat(newValues, contains(4, 2, 3));
    }
}
