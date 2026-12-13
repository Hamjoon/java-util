package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_put_2_STest {

    @Test
    public void testPut() {
        // The ThreadedLRUCacheStrategy constructor expects two integer arguments:
        // the maximum number of entries and the concurrency level (number of
        // internal lock stripes).  Using a small concurrency level keeps the test
        // fast while still exercising the threaded implementation.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 2);

        // First insertion – no previous value should be returned.
        Integer previous = cache.put("one", 1);
        assertNull("First put should return null", previous);
        assertEquals(Integer.valueOf(1), cache.get("one"));

        // Second insertion – also no previous value.
        previous = cache.put("two", 2);
        assertNull("Second put should return null", previous);
        assertEquals(Integer.valueOf(2), cache.get("two"));

        // Updating an existing key – should return the old value.
        previous = cache.put("one", 10);
        assertEquals("Updating existing key should return old value", Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(10), cache.get("one"));

        // Cache size should still be 2 (max size).
        assertEquals("Cache should contain exactly 2 entries", 2, cache.size());

        // Adding a third entry should evict the least‑recently‑used entry ("two").
        previous = cache.put("three", 3);
        assertNull("Putting a new key when under capacity returns null", previous);
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertNull("Least‑recently‑used entry should have been evicted", cache.get("two"));
        assertEquals(Integer.valueOf(10), cache.get("one"));
    }
}
