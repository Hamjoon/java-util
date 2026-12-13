package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_8_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh cache instance – it should be empty.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>();

        assertTrue("Newly created cache must be empty", cache.isEmpty());

        // Add a single entry and verify the cache reports non‑empty.
        cache.put("one", 1);
        assertFalse("Cache should not be empty after a put()", cache.isEmpty());

        // Remove the entry via remove() and verify emptiness again.
        cache.remove("one");
        assertTrue("Cache should be empty after removing the only entry", cache.isEmpty());

        // Add two entries, clear the cache and verify it is empty.
        cache.put("first", 10);
        cache.put("second", 20);
        assertFalse("Cache should not be empty after adding two entries", cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear()", cache.isEmpty());
    }
}
