package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LRUCache#remove(Object)}.
 */
public class LRUCache_remove_4_STest {

    @Test
    public void testRemove() {
        // Create a small LRU cache with a capacity of 3 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify initial size.
        assertThat(cache.size(), Matchers.is(3));

        // Remove an existing key and verify the returned value.
        Integer removed = cache.remove("two");
        assertThat(removed, Matchers.is(2));

        // The key should no longer be present.
        assertNull(cache.get("two"));

        // Size must have decreased by one.
        assertThat(cache.size(), Matchers.is(2));

        // Removing a non‑existent key should return null and not affect size.
        assertNull(cache.remove("nonexistent"));
        assertThat(cache.size(), Matchers.is(2));

        // Ensure the remaining entries are still accessible.
        assertThat(cache.get("one"),   Matchers.is(1));
        assertThat(cache.get("three"), Matchers.is(3));
    }
}
