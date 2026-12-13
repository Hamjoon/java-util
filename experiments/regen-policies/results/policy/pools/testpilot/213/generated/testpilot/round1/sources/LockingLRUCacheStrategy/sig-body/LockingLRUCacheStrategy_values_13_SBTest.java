package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests the {@code values()} method of {@link LockingLRUCacheStrategy}.
 * The method should return a snapshot of the cache values in LRU order,
 * and modifications to the returned collection must not affect the cache.
 */
public class LockingLRUCacheStrategy_values_13_SBTest {

    @Test
    public void testValues() {
        // Create a cache with a capacity of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "a" to make it the most‑recently‑used entry.
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Retrieve the values snapshot.
        Collection<Integer> values = cache.values();

        // The expected order is most‑recently‑used first: a, c, b.
        assertThat(values, Matchers.contains(1, 3, 2));
        assertEquals(3, values.size());

        // Modifying the returned collection must not affect the cache.
        // Clear the snapshot and verify the cache still reports three values.
        values.clear();
        assertEquals(3, cache.values().size());
    }
}
