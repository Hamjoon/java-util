package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_1_SDTest {

    @Test
    public void testGet() {
        // Create a cache with a maximum size of 2 entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache with two entries
        cache.put("a", 1);
        cache.put("b", 2);

        // Verify that a normal get returns the correct value
        Integer aValue = cache.get("a");
        assertEquals(Integer.valueOf(1), aValue);

        // Access "a" again to trigger the LRU‑move‑to‑front logic inside get()
        cache.get("a");

        // Insert a third entry, which should cause the least‑recently‑used entry ("b") to be evicted
        cache.put("c", 3);

        // "b" must have been evicted because it was not accessed via get()
        assertNull("Entry 'b' should have been evicted", cache.get("b"));

        // The accessed entry "a" and the newly added entry "c" must still be present
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
