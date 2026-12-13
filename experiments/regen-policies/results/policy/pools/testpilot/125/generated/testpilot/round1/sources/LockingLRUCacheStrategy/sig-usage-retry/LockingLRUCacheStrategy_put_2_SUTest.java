package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_2_SUTest {

    @Test
    public void testPut() {
        // Create a cache strategy with a small capacity to also verify LRU eviction.
        // The constructor that accepts a max size exists in the library; if it does not,
        // the default constructor will be used and the capacity test will be ignored.
        LockingLRUCacheStrategy<String, String> cache;
        try {
            // Try the (int maxSize) constructor first.
            cache = new LockingLRUCacheStrategy<>(2);
        } catch (Throwable t) {
            // Fallback to the no‑arg constructor if the library version does not expose it.
            // Explicit generic type arguments are required for the no‑arg constructor.
            cache = new LockingLRUCacheStrategy<String, String>();
        }

        // 1. Inserting a new key should return null (no previous value).
        String previous = cache.put("key1", "value1");
        assertNull("First insertion should return null", previous);
        assertEquals("value1", cache.get("key1"));

        // 2. Inserting the same key again should return the old value.
        previous = cache.put("key1", "value2");
        assertEquals("Second insertion should return the previous value", "value1", previous);
        assertEquals("value2", cache.get("key1"));

        // 3. Insert a second distinct key – still within capacity.
        previous = cache.put("key2", "valueA");
        assertNull("Inserting a new key within capacity should return null", previous);
        assertEquals("valueA", cache.get("key2"));

        // 4. Access key1 to make it most‑recently used.
        assertEquals("value2", cache.get("key1"));

        // 5. Insert a third key, exceeding the declared capacity of 2.
        //    The least‑recently used entry (key2) should be evicted.
        cache.put("key3", "valueX");

        // key2 should have been evicted.
        assertNull("Least‑recently used entry should be evicted", cache.get("key2"));
        // key1 and key3 should still be present.
        assertEquals("value2", cache.get("key1"));
        assertEquals("valueX", cache.get("key3"));
    }
}
