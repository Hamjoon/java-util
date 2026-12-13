package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_7_STest {

    @Test
    public void testSize() throws Exception {
        // Create an instance using the no‑arg constructor (if none exists, reflection will throw and the test will fail,
        // indicating that the class under test needs a public no‑arg constructor for this simple test).
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy();

        // Verify initial size is zero.
        assertEquals("Initial cache size should be 0", 0, cache.size());

        // Use reflection to call put(Object key, Object value) – this avoids compile‑time coupling to generic signatures.
        Method put = cache.getClass().getMethod("put", Object.class, Object.class);
        Method remove = cache.getClass().getMethod("remove", Object.class);
        Method clear = cache.getClass().getMethod("clear");

        // Add first entry and verify size.
        put.invoke(cache, "key1", "value1");
        assertEquals("Cache size should be 1 after one put", 1, cache.size());

        // Add second entry and verify size.
        put.invoke(cache, "key2", "value2");
        assertEquals("Cache size should be 2 after two puts", 2, cache.size());

        // Remove one entry and verify size decrements.
        remove.invoke(cache, "key1");
        assertEquals("Cache size should be 1 after removing one entry", 1, cache.size());

        // Clear the cache and verify size returns to zero.
        clear.invoke(cache);
        assertEquals("Cache size should be 0 after clear", 0, cache.size());
    }
}
