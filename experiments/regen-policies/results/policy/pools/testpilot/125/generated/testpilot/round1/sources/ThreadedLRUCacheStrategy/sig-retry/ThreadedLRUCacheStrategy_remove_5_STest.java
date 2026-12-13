package com.cedarsoftware.util.cache;

import org.junit.Test;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_5_STest {

    @Test
    public void testRemove() {
        // The ThreadedLRUCacheStrategy constructor requires both a max size and a
        // concurrency level (the number of internal segments).  Using a concurrency
        // level of 1 keeps the test deterministic while still exercising the
        // threaded implementation.
        ThreadedLRUCacheStrategy<String, Integer> strategy = new ThreadedLRUCacheStrategy<>(3, 1);

        // Populate the cache.
        assertNull(strategy.put("a", 1));   // first insertion returns null (no previous value)
        assertNull(strategy.put("b", 2));
        assertNull(strategy.put("c", 3));

        // Verify that the entries are present.
        assertEquals(Integer.valueOf(1), strategy.get("a"));
        assertEquals(Integer.valueOf(2), strategy.get("b"));
        assertEquals(Integer.valueOf(3), strategy.get("c"));
        assertEquals(3, strategy.size());

        // Remove an existing key and verify the returned value.
        Integer removed = strategy.remove("b");
        assertEquals(Integer.valueOf(2), removed);

        // After removal the key should no longer be present.
        assertNull(strategy.get("b"));
        // Size should have decreased.
        assertEquals(2, strategy.size());

        // Removing a non‑existent key should return null and not affect size.
        assertNull(strategy.remove("nonexistent"));
        assertEquals(2, strategy.size());

        // Ensure the remaining entries are still accessible.
        assertEquals(Integer.valueOf(1), strategy.get("a"));
        assertEquals(Integer.valueOf(3), strategy.get("c"));
    }
}
