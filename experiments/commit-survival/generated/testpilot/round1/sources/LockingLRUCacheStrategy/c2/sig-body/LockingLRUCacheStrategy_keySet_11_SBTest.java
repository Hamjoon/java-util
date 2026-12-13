package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LockingLRUCacheStrategy#keySet()}.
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

        // Verify the initial key set reflects insertion order (LRU order = oldest first).
        assertThat(cache.keySet(), Matchers.contains("one", "two", "three"));
        assertEquals(3, cache.keySet().size());

        // Access "two" to make it most‑recently used.
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // After the access the LRU order should have moved "two" to the tail.
        // Expected order: "one", "three", "two".
        assertThat(cache.keySet(), Matchers.contains("one", "three", "two"));
        assertEquals(3, cache.keySet().size());

        // Remove a key and ensure the key set updates accordingly.
        cache.remove("one");
        assertThat(cache.keySet(), Matchers.contains("three", "two"));
        assertEquals(2, cache.keySet().size());

        // Clear the cache and verify the key set is empty.
        cache.clear();
        assertTrue(cache.keySet().isEmpty());
    }
}
