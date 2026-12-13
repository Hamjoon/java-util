package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Tests for {@link LRUCache#entrySet()}.
 */
public class LRUCache_entrySet_11_STest {

    @Test
    public void testEntrySet() {
        // Create a small LRU cache (capacity 3) using the default locking strategy.
        LRUCache<String, Integer> cache = new LRUCache<>(3,
                new LockingLRUCacheStrategy<String, Integer>());

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "a" to make it most‑recently used.
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Add a fourth entry, causing the least‑recently used entry ("b") to be evicted.
        cache.put("d", 4);

        // Retrieve the entry set.
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();

        // Basic sanity checks.
        assertNotNull("entrySet should not be null", entrySet);
        assertEquals("entrySet should contain exactly 3 entries after eviction", 3, entrySet.size());

        // Verify that the expected keys are present.
        Set<String> keys = entrySet.stream()
                                   .map(Map.Entry::getKey)
                                   .collect(Collectors.toSet());
        assertThat("entrySet should contain the correct keys",
                keys, Matchers.containsInAnyOrder("a", "c", "d"));

        // Verify that each key maps to the correct value.
        for (Map.Entry<String, Integer> e : entrySet) {
            switch (e.getKey()) {
                case "a":
                    assertEquals(Integer.valueOf(1), e.getValue());
                    break;
                case "c":
                    assertEquals(Integer.valueOf(3), e.getValue());
                    break;
                case "d":
                    assertEquals(Integer.valueOf(4), e.getValue());
                    break;
                default:
                    fail("Unexpected key in entrySet: " + e.getKey());
            }
        }
    }
}
