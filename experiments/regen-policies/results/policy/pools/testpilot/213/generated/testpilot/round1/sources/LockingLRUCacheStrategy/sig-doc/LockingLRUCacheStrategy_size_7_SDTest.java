package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_size_7_SDTest {

    @Test
    public void testSize() {
        // Create a cache with a maximum size of 3 entries.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);

        // Initially the cache should be empty.
        assertEquals(0, cache.size());

        // Add two entries and verify the size.
        cache.put("a", "1");
        cache.put("b", "2");
        assertEquals(2, cache.size());

        // Add a third entry – the cache reaches its capacity.
        cache.put("c", "3");
        assertEquals(3, cache.size());

        // Adding a fourth entry should evict the least‑recently‑used entry ("a").
        cache.put("d", "4");
        assertEquals(3, cache.size());
        assertNull("Entry 'a' should have been evicted", cache.get("a"));
        assertEquals("2", cache.get("b"));
        assertEquals("3", cache.get("c"));
        assertEquals("4", cache.get("d"));

        // Remove an entry and verify the size decreases.
        cache.remove("b");
        assertEquals(2, cache.size());
        assertNull("Entry 'b' should have been removed", cache.get("b"));
    }
}
