package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_get_1_STest {

    @Test
    public void testGet() {
        // The ThreadedLRUCacheStrategy constructor expects the maximum size of the cache
        // and a concurrency level (the number of internal segments).  Supplying both
        // arguments allows the generic type arguments to be inferred correctly.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 1);

        // Populate the cache.
        cache.put("first", "ONE");
        cache.put("second", "TWO");

        // Verify that values are retrievable.
        assertEquals("ONE", cache.get("first"));
        assertEquals("TWO", cache.get("second"));

        // Access "first" again to make it the most‑recently used entry.
        assertEquals("ONE", cache.get("first"));

        // Add a third entry – this should evict the least‑recently used entry ("second").
        cache.put("third", "THREE");

        // "second" must have been evicted.
        assertNull("Expected 'second' to be evicted", cache.get("second"));

        // The remaining entries must still be present.
        assertEquals("ONE", cache.get("first"));
        assertEquals("THREE", cache.get("third"));
    }
}
