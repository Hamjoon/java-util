package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_5_SBUTest {

    @Test
    public void testRemove() {
        // Create a small LRU cache with capacity 3
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Verify that the entries are present
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // Remove an existing key and verify the returned value
        Integer removed = cache.remove("b");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key should no longer be in the cache
        assertNull(cache.get("b"));

        // The other keys must still be accessible
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // Removing a non‑existent key should return null and not affect the cache
        Integer notPresent = cache.remove("nonexistent");
        assertNull(notPresent);
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
