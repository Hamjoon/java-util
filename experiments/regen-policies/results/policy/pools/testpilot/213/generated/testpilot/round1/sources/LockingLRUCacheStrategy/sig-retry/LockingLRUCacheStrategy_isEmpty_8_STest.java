package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_8_STest {

    /**
     * The {@code LockingLRUCacheStrategy} class does not provide a no‑argument constructor.
     * It requires an initial capacity (the maximum number of entries the cache can hold)
     * to be supplied.  Using a small capacity is sufficient for the purpose of this
     * unit test, which only verifies the behaviour of {@code isEmpty()}, {@code put()},
     * {@code remove()} and {@code clear()}.
     */
    @Test
    public void testIsEmpty() {
        // Create a fresh cache instance with a small capacity – it should be empty.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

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
