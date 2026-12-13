package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_1_STest {

    @Test
    public void testGet() {
        // Create a cache with a maximum size of 2 entries.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache with two entries.
        cache.put("first", "ONE");
        cache.put("second", "TWO");

        // Verify that both entries are retrievable.
        assertEquals("ONE", cache.get("first"));
        assertEquals("TWO", cache.get("second"));

        // Access the first entry again – this should make it the most‑recently used.
        assertEquals("ONE", cache.get("first"));

        // Add a third entry, which should cause the least‑recently used entry ("second") to be evicted.
        cache.put("third", "THREE");

        // The "second" entry must have been evicted.
        assertNull("The least‑recently used entry should have been evicted", cache.get("second"));

        // The "first" entry should still be present because it was accessed via get().
        assertEquals("ONE", cache.get("first"));

        // The newly added "third" entry must be present.
        assertEquals("THREE", cache.get("third"));
    }
}
