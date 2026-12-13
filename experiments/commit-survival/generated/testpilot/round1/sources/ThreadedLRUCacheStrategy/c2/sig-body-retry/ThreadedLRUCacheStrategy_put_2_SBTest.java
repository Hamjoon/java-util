package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_put_2_SBTest {

    @Test
    public void testPut() {
        // Create a cache with a small capacity so we can trigger eviction.
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<Integer, String>(2);

        // 1. Adding a new entry should return null.
        assertNull("First insertion should return null", cache.put(1, "one"));
        assertEquals("one", cache.get(1));

        // 2. Adding another new entry should also return null.
        assertNull("Second insertion should return null", cache.put(2, "two"));
        assertEquals("two", cache.get(2));

        // 3. Adding a third entry exceeds capacity; the oldest (key 1) should be evicted.
        assertNull("Third insertion (causing eviction) should return null", cache.put(3, "three"));
        assertNull("Key 1 should have been evicted", cache.get(1));
        assertEquals("three", cache.get(3));

        // 4. Updating an existing key should return the previous value.
        assertEquals("Updating key 2 should return its old value", "two", cache.put(2, "TWO"));
        assertEquals("The new value should be stored", "TWO", cache.get(2));
    }
}
