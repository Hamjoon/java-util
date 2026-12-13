package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Arrays;

/**
 * Tests for {@link LockingLRUCacheStrategy#values()}.
 */
public class LockingLRUCacheStrategy_values_13_STest {

    @Test
    public void testValues() {
        // Create a cache with a maximum size of 2 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache with two entries.
        cache.put("a", 1);
        cache.put("b", 2);

        // Verify that values() reflects both entries.
        Collection<Integer> values = cache.values();
        assertEquals("Cache should contain exactly 2 values", 2, values.size());
        assertThat("Values should contain 1 and 2 (any order)", values,
                Matchers.containsInAnyOrder(1, 2));

        // Add a third entry – this should evict the least‑recently‑used entry ("a").
        cache.put("c", 3);
        values = cache.values();
        assertEquals("Cache should still contain exactly 2 values after eviction", 2, values.size());
        assertFalse("Evicted value 1 should no longer be present", values.contains(1));
        assertTrue("Values should contain the newly added 3", values.contains(3));
        assertTrue("Values should still contain the existing 2", values.contains(2));

        // Access "b" to make it most‑recently‑used, then add another entry.
        // This should evict the least‑recently‑used entry, which is now "c".
        cache.get("b");
        cache.put("d", 4);
        values = cache.values();
        assertEquals("Cache should still contain exactly 2 values after second eviction", 2, values.size());
        assertTrue("Values should contain 2 (most‑recently accessed)", values.contains(2));
        assertTrue("Values should contain 4 (newly added)", values.contains(4));
        assertFalse("Evicted value 3 should no longer be present", values.contains(3));

        // Finally, verify that the collection returned by values() is a snapshot
        // (modifying the collection does not affect the cache).
        try {
            values.clear();
        } catch (UnsupportedOperationException ignored) {
            // Expected for an unmodifiable collection.
        }
        // The cache should still contain its entries.
        Collection<Integer> afterClear = cache.values();
        assertEquals("Cache size should remain unchanged after attempting to clear the values collection", 2, afterClear.size());
        assertTrue(afterClear.containsAll(Arrays.asList(2, 4)));
    }
}
