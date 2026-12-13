package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_2_STest {

    @Test
    public void testGet() {
        // Create a cache with a maximum of 2 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache.
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify normal retrieval.
        Integer v1 = cache.get("first");
        assertEquals(Integer.valueOf(1), v1);
        // The same instance should be returned (no copy).
        assertSame(v1, cache.get("first"));

        // Access "first" again to make it most‑recently used.
        cache.get("first");

        // Insert a third entry, which should cause eviction of the *least* recently used entry.
        cache.put("third", 3);

        // Because "first" was accessed just before the insertion, "second" must have been evicted.
        assertNull("The least‑recently used entry should have been evicted", cache.get("second"));
        assertEquals(Integer.valueOf(1), cache.get("first"));
        assertEquals(Integer.valueOf(3), cache.get("third"));

        // A key that was never added must also return null.
        assertNull("Non‑existent keys must return null", cache.get("nonexistent"));
    }
}
