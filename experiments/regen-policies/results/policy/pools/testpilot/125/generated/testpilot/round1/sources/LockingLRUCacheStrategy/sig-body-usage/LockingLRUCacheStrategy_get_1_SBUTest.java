package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_get_1_SBUTest {

    @Test
    public void testGet() {
        // Create a cache with a capacity of 2 entries.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // Populate the cache.
        cache.put("a", "A");
        cache.put("b", "B");

        // Access "a" – this should move the node for "a" to the head of the LRU list.
        assertEquals("A", cache.get("a"));

        // Insert a third entry, which exceeds the capacity.
        // The least‑recently‑used entry ("b") should be evicted because "a" was just accessed.
        cache.put("c", "C");

        // Verify that "b" has been evicted.
        assertNull("Entry 'b' should have been evicted after inserting 'c'", cache.get("b"));

        // Verify that the remaining entries are still accessible.
        assertEquals("C", cache.get("c"));
        assertEquals("A", cache.get("a"));
    }
}
