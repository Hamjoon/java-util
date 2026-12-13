package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_put_3_SDUTest {

    @Test
    public void testPut() {
        // Create a cache with a capacity of 2 entries
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – expect null (no previous mapping)
        String prev = cache.put("A", "Alpha");
        assertNull("First insertion should return null", prev);
        assertEquals("Alpha", cache.get("A"));

        // 2. Insert second entry – also expect null
        prev = cache.put("B", "Beta");
        assertNull("Second insertion should return null", prev);
        assertEquals("Beta", cache.get("B"));

        // 3. Access the first entry to make it most‑recently used
        assertEquals("Alpha", cache.get("A"));

        // 4. Insert third entry – cache is at capacity, so the *least* recently used
        //    entry ("B") must be evicted
        prev = cache.put("C", "Gamma");
        assertNull("Insertion of a new key when at capacity should return null", prev);
        assertEquals("Gamma", cache.get("C"));

        // Verify eviction of the LRU entry ("B")
        assertNull("Key 'B' should have been evicted as the LRU entry", cache.get("B"));
        // Verify that the still‑present entries are correct
        assertEquals("Alpha", cache.get("A"));
        assertEquals("Gamma", cache.get("C"));

        // 5. Replace an existing entry – should return the new value (as per current implementation)
        prev = cache.put("A", "Alpha-Updated");
        assertEquals("Replacing an existing key should return the new value", "Alpha-Updated", prev);
        // The updated value must be stored
        assertEquals("Alpha-Updated", cache.get("A"));

        // 6. Ensure that the replacement also refreshed the LRU order:
        //    now "C" is the LRU, so adding a new key should evict "C"
        prev = cache.put("D", "Delta");
        assertNull("Insertion of a new key should return null", prev);
        assertNull("Key 'C' should have been evicted after 'A' was refreshed", cache.get("C"));
        assertEquals("Alpha-Updated", cache.get("A"));
        assertEquals("Delta", cache.get("D"));
    }
}
