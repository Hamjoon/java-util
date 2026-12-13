package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_put_2_SUTest {

    @Test
    public void testPut() {
        // Create a cache with a maximum size of 2 entries.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2);

        // 1. Simple insertion – the value should be retrievable.
        cache.put("a", "alpha");
        assertEquals("alpha", cache.get("a"));

        // 2. Insert a second entry – both should be present.
        cache.put("b", "beta");
        assertEquals("beta", cache.get("b"));
        assertEquals("alpha", cache.get("a"));

        // 3. Update an existing key – the new value should replace the old one.
        cache.put("a", "ALPHA");
        assertEquals("ALPHA", cache.get("a"));
        // The other entry must still be present.
        assertEquals("beta", cache.get("b"));

        // 4. Insert a third entry, exceeding the capacity.
        // The least‑recently‑used entry ("b") should be evicted because "a" was accessed
        // (via the previous get/put) more recently.
        cache.put("c", "gamma");

        // Verify eviction of the LRU entry.
        assertNull("Entry 'b' should have been evicted", cache.get("b"));
        // Verify that the remaining entries are still present with correct values.
        assertEquals("ALPHA", cache.get("a"));
        assertEquals("gamma", cache.get("c"));
    }
}
