package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_remove_6_SBUTest {

    @Test
    public void testRemove() {
        // The ThreadedLRUCacheStrategy constructor requires both a capacity and a concurrency level.
        // Use a small capacity (5) and a single‑threaded concurrency level (1) for deterministic testing.
        ThreadedLRUCacheStrategy<String, Integer> cache =
                new ThreadedLRUCacheStrategy<String, Integer>(5, 1);

        // 1. Verify that removing a non‑existent key returns null
        assertNull("Removing a key that was never added should return null", cache.remove("missing"));

        // 2. Add a key/value pair, then remove it and verify the returned value
        cache.put("one", 1);
        Integer removed = cache.remove("one");
        assertEquals("The value returned by remove() must be the one that was stored",
                     Integer.valueOf(1), removed);

        // 3. After removal the key must no longer be present – get() should return null
        assertNull("After removal, get() must return null for the same key", cache.get("one"));

        // 4. Removing the same key again must again return null
        assertNull("A second removal of the same key must return null", cache.remove("one"));

        // 5. Ensure that removal of a different key does not affect other entries
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals("Removing 'two' should return its value", Integer.valueOf(2), cache.remove("two"));
        assertNull("Key 'two' must be gone after removal", cache.get("two"));
        assertEquals("Key 'three' must still be present", Integer.valueOf(3), cache.get("three"));
    }
}
