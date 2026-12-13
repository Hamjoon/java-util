package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_put_2_STest {

    @Test
    public void testPut() {
        // Create a cache with a maximum size of 2 entries.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2);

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
