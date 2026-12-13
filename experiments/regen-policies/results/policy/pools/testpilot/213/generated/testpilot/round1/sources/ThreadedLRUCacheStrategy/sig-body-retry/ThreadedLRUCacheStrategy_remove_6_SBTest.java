package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_6_SBTest {

    @Test
    public void testRemove() {
        // Create a cache with a modest capacity and a single‑threaded concurrency level.
        // The ThreadedLRUCacheStrategy constructor expects both a max size and a concurrency level.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 1);

        // Populate the cache with two entries.
        cache.put("first", 10);
        cache.put("second", 20);

        // Verify that the entries are present.
        assertEquals(Integer.valueOf(10), cache.get("first"));
        assertEquals(Integer.valueOf(20), cache.get("second"));

        // Remove the first entry and check the returned value.
        Integer removed = cache.remove("first");
        assertEquals(Integer.valueOf(10), removed);

        // The removed key should no longer be retrievable.
        assertNull(cache.get("first"));

        // The other entry must remain untouched.
        assertEquals(Integer.valueOf(20), cache.get("second"));

        // Removing a non‑existent key should return null and not affect the cache.
        assertNull(cache.remove("nonexistent"));
        assertEquals(Integer.valueOf(20), cache.get("second"));
    }
}
