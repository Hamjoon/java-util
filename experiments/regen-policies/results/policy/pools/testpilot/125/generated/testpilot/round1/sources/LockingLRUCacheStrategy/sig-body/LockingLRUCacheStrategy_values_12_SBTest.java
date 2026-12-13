package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

/**
 * Tests the {@code values()} method of {@link LockingLRUCacheStrategy}.
 * The test verifies that the collection returned reflects the internal LRU order
 * (most‑recently used first) and that the order changes appropriately after a
 * cache access.
 */
public class LockingLRUCacheStrategy_values_12_SBTest {

    @Test
    public void testValues() {
        // Create a cache with a capacity of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // The initial order should be insertion order (most‑recent = last inserted).
        Collection<Integer> initialValues = cache.values();
        assertThat("Initial values should be in LRU order (most‑recent first)",
                initialValues, contains(3, 2, 1));

        // Access "one" to make it the most‑recently used entry.
        assertEquals(Integer.valueOf(1), cache.get("one"));

        // After the access the order must be updated: "one" becomes most‑recent.
        Collection<Integer> afterAccessValues = cache.values();
        assertThat("Values should reflect LRU order after a get()",
                afterAccessValues, contains(1, 3, 2));

        // Verify that the collection returned is a snapshot – mutating it does not affect the cache.
        try {
            afterAccessValues.clear();
        } catch (UnsupportedOperationException ignored) {
            // Expected for an unmodifiable view.
        }
        // The cache should still contain the three entries.
        assertEquals(3, cache.size());
        assertThat("Cache contents must remain unchanged after attempting to modify the returned collection",
                cache.values(), contains(1, 3, 2));
    }
}
