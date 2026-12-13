package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_isEmpty_7_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a real cache instance – no mocking, so internal fields are properly initialised.
        // The generic types are irrelevant for the isEmpty() logic, so we use raw types.
        LockingLRUCacheStrategy cache = new LockingLRUCacheStrategy();

        // Initially the cache must be empty.
        assertTrue("Cache should be reported as empty when newly created", cache.isEmpty());

        // Add a single entry and verify that the cache is no longer empty.
        cache.put("key", "value");
        assertFalse("Cache should be reported as non‑empty after an entry is added", cache.isEmpty());

        // Remove the entry and verify that the cache becomes empty again.
        cache.remove("key");
        assertTrue("Cache should be reported as empty after the last entry is removed", cache.isEmpty());
    }
}
