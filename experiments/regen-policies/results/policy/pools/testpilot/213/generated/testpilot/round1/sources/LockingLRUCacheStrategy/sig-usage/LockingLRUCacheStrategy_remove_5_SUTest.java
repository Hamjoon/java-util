package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategy_remove_5_SUTest {

    @Test
    public void testRemove() {
        // Create a cache with a reasonable capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache.
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // Verify the entries are present.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertThat(cache.size(), is(3));

        // Remove an existing key and verify the returned value.
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The key should no longer be present.
        assertNull(cache.get("two"));
        assertThat(cache.size(), is(2));

        // Removing a non‑existent key should return null and not affect the cache.
        assertNull(cache.remove("nonexistent"));
        assertThat(cache.size(), is(2));
    }
}
