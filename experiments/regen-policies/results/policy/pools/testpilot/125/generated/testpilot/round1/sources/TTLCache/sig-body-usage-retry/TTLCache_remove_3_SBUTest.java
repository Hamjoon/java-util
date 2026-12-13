package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_remove_3_SBUTest {

    @Test
    public void testRemove() {
        // Create a TTLCache with a modest max size and a long TTL so entries do not expire during the test
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>(5, 60_000L);

        // Populate the cache with three entries
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", 3);

        // 1️⃣ Removing an existing key should return its value
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The removed entry must no longer be reachable
        assertNull(cache.get("two"));

        // The cache size must have decreased by one
        assertEquals(2, cache.size());

        // 2️⃣ Removing another existing key works the same way
        assertEquals(Integer.valueOf(1), cache.remove("one"));
        assertNull(cache.get("one"));
        assertEquals(1, cache.size());

        // 3️⃣ Removing a non‑existent key returns null and does not change the cache
        assertNull(cache.remove("nonexistent"));
        assertEquals(1, cache.size());

        // 4️⃣ After removing the final entry the cache is empty
        assertEquals(Integer.valueOf(3), cache.remove("three"));
        assertTrue(cache.isEmpty());
    }
}
