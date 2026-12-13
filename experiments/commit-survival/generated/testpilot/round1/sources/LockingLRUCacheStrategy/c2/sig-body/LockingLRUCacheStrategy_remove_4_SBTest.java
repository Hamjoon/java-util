package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_4_SBTest {

    @Test
    public void testRemove() {
        // Create a cache with a small capacity so we can easily verify its behaviour.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache.
        assertNull(cache.put("a", "valueA"));   // first insertion returns null (no previous value)
        assertNull(cache.put("b", "valueB"));   // second insertion returns null

        // Verify that the values are present.
        assertEquals("valueA", cache.get("a"));
        assertEquals("valueB", cache.get("b"));
        assertEquals(2, cache.size());

        // Remove an existing entry and verify the returned value.
        String removed = cache.remove("a");
        assertEquals("valueA", removed);

        // The removed entry should no longer be in the cache.
        assertNull(cache.get("a"));
        assertEquals(1, cache.size());

        // Removing a non‑existent key should simply return null and leave the cache unchanged.
        assertNull(cache.remove("nonexistent"));
        assertEquals(1, cache.size());

        // The remaining entry must still be retrievable.
        assertEquals("valueB", cache.get("b"));
    }
}
