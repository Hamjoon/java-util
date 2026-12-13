package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_remove_4_SDUTest {

    @Test
    public void testRemove() {
        // Create a cache with a modest capacity.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);

        // Populate the cache.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify initial state.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertEquals(3, cache.size());

        // Remove an existing entry and verify the returned value.
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key should no longer be present.
        assertNull(cache.get("two"));
        // Other entries must remain untouched.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        // Size must have decreased by one.
        assertEquals(2, cache.size());

        // Attempt to remove a non‑existent key; should return null and leave cache unchanged.
        assertNull(cache.remove("nonexistent"));
        assertEquals(2, cache.size());

        // Removing a null key should be a no‑op and return null (no exception should be thrown).
        assertNull(cache.remove(null));
        assertEquals(2, cache.size());
    }
}
