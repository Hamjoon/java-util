package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#values()}.
 */
public class ThreadedLRUCacheStrategy_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache with a maximum of 3 entries.
        // ThreadedLRUCacheStrategy expects a max size and a concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 16);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that values() contains exactly the three inserted values.
        Collection<Integer> initialValues = cache.values();
        assertThat(initialValues, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, initialValues.size());

        // Access "a" to make it most‑recently used.
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Insert a fourth entry, which should evict the least‑recently used entry ("b").
        cache.put("d", 4);

        // The cache should now contain values 1, 3, and 4 (value 2 has been evicted).
        Collection<Integer> afterEviction = cache.values();
        assertThat(afterEviction, Matchers.containsInAnyOrder(1, 3, 4));
        assertEquals(3, afterEviction.size());

        // Ensure that the collection returned by values() is a snapshot – mutating it does not affect the cache.
        afterEviction.clear();
        // The cache should still report three entries.
        Collection<Integer> stillThere = cache.values();
        assertEquals(3, stillThere.size());
        assertThat(stillThere, Matchers.containsInAnyOrder(1, 3, 4));

        // Removing a key directly should also be reflected in values().
        cache.remove("c");
        Collection<Integer> afterRemoval = cache.values();
        assertEquals(2, afterRemoval.size());
        assertThat(afterRemoval, Matchers.containsInAnyOrder(1, 4));
    }
}
