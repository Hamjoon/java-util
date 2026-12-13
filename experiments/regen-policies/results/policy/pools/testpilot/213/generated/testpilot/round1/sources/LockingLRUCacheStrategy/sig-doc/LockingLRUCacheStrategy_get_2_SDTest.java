package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_2_SDTest {

    @Test
    public void testGet() {
        // Create a cache with a maximum size of 2 entries.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache with two entries.
        cache.put("a", "A");
        cache.put("b", "B");

        // Access the first entry. This should move it to the front of the LRU list.
        assertEquals("A", cache.get("a"));

        // Insert a third entry, which forces eviction of the least‑recently‑used entry.
        // Because we accessed "a" just before, "b" should be evicted.
        cache.put("c", "C");

        // Verify that "b" has been evicted, while "a" and "c" remain.
        assertNull("Entry 'b' should have been evicted", cache.get("b"));
        assertEquals("A", cache.get("a"));
        assertEquals("C", cache.get("c"));
    }
}
