package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_toString_15_SBTest {

    @Test
    public void testToString() {
        // Create a cache instance (uses the default constructor)
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>();

        // Populate the cache with a single entry – this makes the expected output deterministic
        cache.put("key", "value");

        // Invoke the method under test
        String actual = cache.toString();

        // Verify that the string representation matches the format defined in ThreadedLRUCacheStrategy#toString()
        assertEquals("{key=value}", actual);
    }
}
