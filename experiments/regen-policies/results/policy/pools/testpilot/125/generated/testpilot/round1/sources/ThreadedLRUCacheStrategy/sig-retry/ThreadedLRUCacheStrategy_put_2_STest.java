package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_put_2_STest {

    @Test
    public void testPut() {
        // Create a cache instance with a reasonable max size (the constructor requires a size argument).
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10);

        // First insertion – should return null because the key was not present.
        Integer previous = cache.put("key1", 10);
        assertNull("First put should return null for a new key", previous);
        assertEquals("Value should be stored after first put", Integer.valueOf(10), cache.get("key1"));

        // Second insertion with a different key – also should return null.
        previous = cache.put("key2", 20);
        assertNull("Second put with a new key should also return null", previous);
        assertEquals("Second value should be stored correctly", Integer.valueOf(20), cache.get("key2"));

        // Update an existing key – should return the old value.
        previous = cache.put("key1", 30);
        assertEquals("Updating an existing key should return the previous value", Integer.valueOf(10), previous);
        assertEquals("The value associated with the key should be updated", Integer.valueOf(30), cache.get("key1"));

        // Ensure the other key is still intact.
        assertEquals("Other key should remain unchanged", Integer.valueOf(20), cache.get("key2"));
    }
}
