package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests the {@code keySet()} method of {@link LockingLRUCacheStrategy}.
 */
public class LockingLRUCacheStrategy_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache with a capacity of 3 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // The keySet should reflect the insertion order (LRU order: least‑recently used first).
        Set<String> initialKeys = cache.keySet();
        assertEquals("Initial key set size", 3, initialKeys.size());
        assertThat("Initial order should be a, b, c", initialKeys, Matchers.contains("a", "b", "c"));

        // Access 'a' to make it the most‑recently used entry.
        assertEquals("Value for key 'a' should be 1", Integer.valueOf(1), cache.get("a"));

        // After the access, the LRU order should have moved 'a' to the tail.
        Set<String> afterAccessKeys = cache.keySet();
        assertEquals("Key set size after access", 3, afterAccessKeys.size());
        assertThat("Order after accessing 'a' should be b, c, a", afterAccessKeys,
                Matchers.contains("b", "c", "a"));
    }
}
