package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.util.Collection;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Tests the {@code values()} method of {@link LockingLRUCacheStrategy}.
 * The test verifies that:
 * <ul>
 *   <li>The collection reflects the current LRU order (most‑recently used first).</li>
 *   <li>Accessing an entry updates its position to most‑recently used.</li>
 *   <li>Adding a new entry beyond the capacity evicts the current LRU entry.</li>
 * </ul>
 */
public class LockingLRUCacheStrategy_values_12_SBTest {

    @Test
    public void testValues() {
        // Create a cache with a maximum size of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Initial order should be most‑recently used first: c, b, a.
        Collection<Integer> initial = cache.values();
        assertThat(initial, contains(3, 2, 1));

        // Access "a" – this should move it to the most‑recently used position.
        cache.get("a");

        // Order should now be: a, c, b.
        Collection<Integer> afterAccess = cache.values();
        assertThat(afterAccess, contains(1, 3, 2));

        // Insert a fourth entry, causing eviction of the current LRU entry ("b").
        cache.put("d", 4);

        // Expected order after eviction: d, a, c.
        Collection<Integer> afterEviction = cache.values();
        assertThat(afterEviction, contains(4, 1, 3));
    }
}
