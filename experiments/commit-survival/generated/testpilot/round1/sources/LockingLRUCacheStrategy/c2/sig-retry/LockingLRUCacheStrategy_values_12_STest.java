package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests for {@link LockingLRUCacheStrategy#values()}.
 */
public class LockingLRUCacheStrategy_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache with a maximum size of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that values() returns all three values.
        Collection<Integer> initialValues = cache.values();
        assertThat(initialValues, Matchers.containsInAnyOrder(1, 2, 3));

        // Access one entry to make it most‑recently used.
        cache.get("a");

        // Insert a fourth entry, which should evict the least‑recently used entry ("b").
        cache.put("d", 4);

        // Verify that the evicted value is no longer present and the new value appears.
        Collection<Integer> afterEviction = cache.values();
        assertThat(afterEviction, Matchers.containsInAnyOrder(1, 3, 4));

        // The collection returned by values() is modifiable, but modifications should not affect the cache.
        // Clear the collection and verify it becomes empty.
        afterEviction.clear();
        assertTrue("The values collection should be empty after clear()", afterEviction.isEmpty());

        // The cache itself must still contain the three entries.
        assertEquals("Cache size should remain unchanged after clearing the values view", 3, cache.size());

        // A fresh call to values() should still return the original values.
        Collection<Integer> refreshedValues = cache.values();
        assertThat(refreshedValues, Matchers.containsInAnyOrder(1, 3, 4));
    }
}
