package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_4_STest {

    @Test
    public void testRemove() {
        // Create a cache strategy with a small max size so we can easily reason about its state.
        // Explicitly specify the generic types for the constructor to avoid type‑inference issues.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);

        // Populate the cache with two entries.
        cache.put("first", 1);
        cache.put("second", 2);

        // Verify that the entries are present.
        assertEquals(Integer.valueOf(1), cache.get("first"));
        assertEquals(Integer.valueOf(2), cache.get("second"));
        assertEquals(2, cache.size());

        // Remove an existing key and verify the returned value.
        Integer removed = cache.remove("first");
        assertEquals("remove should return the previous value associated with the key",
                     Integer.valueOf(1), removed);

        // After removal the key must no longer be present.
        assertNull("removed key should no longer be in the cache", cache.get("first"));
        assertEquals("size should be decremented after removal", 1, cache.size());

        // Removing a non‑existent key should return null and not affect the cache.
        Integer notPresent = cache.remove("nonexistent");
        assertNull("remove on a missing key must return null", notPresent);
        assertEquals("size must stay unchanged when removing a missing key", 1, cache.size());

        // Ensure that the remaining entry is still accessible.
        assertEquals(Integer.valueOf(2), cache.get("second"));
    }
}
