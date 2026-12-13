package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_toString_15_SBDUTest {

    @Test
    public void testToString() {
        // Create a cache with a small capacity so we can test eviction.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Empty cache should be represented by "{}"
        assertEquals("{}", cache.toString());

        // Populate the cache.
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        // At this point the most‑recently used order is: c, b, a

        // Access "a" to make it most‑recently used.
        cache.get("a");
        // Expected order now: a, c, b
        assertEquals("{a=1, c=3, b=2}", cache.toString());

        // Add a fourth entry, causing the least‑recently used entry ("b") to be evicted.
        cache.put("d", 4);
        // Expected order after eviction: d (newest), a, c
        assertEquals("{d=4, a=1, c=3}", cache.toString());
    }
}
