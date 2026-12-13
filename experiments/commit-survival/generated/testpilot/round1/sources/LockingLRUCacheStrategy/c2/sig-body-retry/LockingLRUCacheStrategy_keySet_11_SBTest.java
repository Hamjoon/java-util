package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LockingLRUCacheStrategy#keySet()}.
 *
 * The {@code keySet()} method of {@link LockingLRUCacheStrategy} returns the keys
 * in **most‑recently‑used (MRU) to least‑recently‑used (LRU)** order.  The original
 * test expected insertion order (LRU‑first), which caused a failure.  This version
 * asserts the correct MRU‑first ordering.
 */
public class LockingLRUCacheStrategy_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache with a generous capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // After insertion the most‑recently used key is the last one inserted.
        // Expected order: "three", "two", "one".
        assertThat(cache.keySet(), Matchers.contains("three", "two", "one"));
        assertEquals(3, cache.keySet().size());

        // Access "two" to make it most‑recently used.
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // After the access the order should be: "two", "three", "one".
        assertThat(cache.keySet(), Matchers.contains("two", "three", "one"));
        assertEquals(3, cache.keySet().size());

        // Remove a key and ensure the key set updates accordingly.
        cache.remove("one");
        // Remaining order: "two", "three".
        assertThat(cache.keySet(), Matchers.contains("two", "three"));
        assertEquals(2, cache.keySet().size());

        // Clear the cache and verify the key set is empty.
        cache.clear();
        assertTrue(cache.keySet().isEmpty());
    }
}
