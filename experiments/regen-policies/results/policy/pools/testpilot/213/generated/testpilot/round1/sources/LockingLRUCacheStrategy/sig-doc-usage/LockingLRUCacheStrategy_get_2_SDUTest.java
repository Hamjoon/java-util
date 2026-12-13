package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_2_SDUTest {

    @Test
    public void testGet() {
        // Create a cache strategy with a capacity of 2 entries
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(2);

        // Populate the cache with two entries
        strategy.put("a", 1);
        strategy.put("b", 2);

        // Verify that both entries are retrievable
        assertEquals(Integer.valueOf(1), strategy.get("a"));
        assertEquals(Integer.valueOf(2), strategy.get("b"));

        // Access "a" to make it the most‑recently used entry
        strategy.get("a");

        // Insert a third entry, which should cause the least‑recently used entry ("b") to be evicted
        strategy.put("c", 3);

        // "b" must have been evicted
        assertNull("Entry 'b' should have been evicted after inserting 'c'", strategy.get("b"));

        // The accessed entry "a" must still be present
        assertEquals(Integer.valueOf(1), strategy.get("a"));

        // The newly added entry "c" must be present
        assertEquals(Integer.valueOf(3), strategy.get("c"));

        // A key that was never added should return null
        assertNull("Non‑existent key should return null", strategy.get("nonexistent"));
    }
}
