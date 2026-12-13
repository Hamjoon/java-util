package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LRUCache#values()}.
 */
public class LRUCache_values_12_STest {

    @Test
    public void testValues() {
        // Create a cache with a capacity of 3 using the locking strategy.
        // The LockingLRUCacheStrategy constructor expects a concurrency level; 16 is a typical default.
        LRUCache<Integer, String> cache = new LRUCache<>(3,
                new LockingLRUCacheStrategy<Integer, String>(16));

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Initial values collection should contain all three values.
        Collection<String> values = cache.values();
        assertEquals("Cache should contain three values", 3, values.size());
        assertThat("Values collection should contain the inserted values (any order)",
                values, Matchers.containsInAnyOrder("one", "two", "three"));

        // Access an entry to change its recency.
        cache.get(2); // makes key 2 most recently used

        // The values view should still reflect the same set of values.
        Collection<String> valuesAfterAccess = cache.values();
        assertEquals("Cache should still contain three values after access", 3, valuesAfterAccess.size());
        assertThat("Values collection should still contain the same values after access",
                valuesAfterAccess, Matchers.containsInAnyOrder("one", "two", "three"));

        // Remove an entry and verify that the view updates accordingly.
        cache.remove(1);
        Collection<String> valuesAfterRemoval = cache.values();
        assertEquals("Cache should contain two values after removal", 2, valuesAfterRemoval.size());
        assertFalse("Removed value should no longer be present", valuesAfterRemoval.contains("one"));
        assertThat("Remaining values should be 'two' and 'three'",
                valuesAfterRemoval, Matchers.containsInAnyOrder("two", "three"));

        // Verify that the original collection reference reflects the removal (view semantics).
        assertEquals("Original values view should reflect removal", 2, values.size());
        assertFalse("Original view should no longer contain the removed value", values.contains("one"));
    }
}
