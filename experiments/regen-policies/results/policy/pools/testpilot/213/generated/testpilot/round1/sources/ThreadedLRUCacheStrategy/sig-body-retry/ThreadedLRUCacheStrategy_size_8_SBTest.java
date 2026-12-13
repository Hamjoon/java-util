package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_size_8_SBTest {

    @Test
    public void testSize() {
        // Create a ThreadedLRUCacheStrategy with an empty underlying map and a max size
        ThreadedLRUCacheStrategy<String, String> strategy =
                new ThreadedLRUCacheStrategy<>(100, new ConcurrentHashMapNullSafe<String, String>());

        // Initially the cache should be empty
        assertEquals("Empty cache should have size 0", 0, strategy.size());

        // Add two entries
        strategy.put("key1", "value1");
        strategy.put("key2", "value2");
        assertEquals("Cache should contain 2 entries after two puts", 2, strategy.size());

        // Add a duplicate key – size should stay the same
        strategy.put("key1", "newValue1");
        assertEquals("Putting an existing key should not change size", 2, strategy.size());

        // Remove one entry
        strategy.remove("key2");
        assertEquals("Cache should contain 1 entry after a removal", 1, strategy.size());

        // Clear the cache
        strategy.clear();
        assertEquals("Cache should be empty after clear()", 0, strategy.size());
    }
}
