package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_toString_14_STest {

    @Test
    public void testToString() {
        // Create an LRUCache with a capacity of 3 using the locking strategy
        LRUCache<Integer, String> cache = new LRUCache<>(3, new LockingLRUCacheStrategy<Integer, String>());

        // Populate the cache with two entries
        cache.put(1, "one");
        cache.put(2, "two");

        // Verify that the string representation contains the inserted entries
        String s = cache.toString();
        assertTrue("toString should contain entry 1=one", s.contains("1=one"));
        assertTrue("toString should contain entry 2=two", s.contains("2=two"));

        // Add more entries to trigger eviction (capacity is 3)
        cache.put(3, "three");
        cache.put(4, "four"); // This should evict the least‑recently‑used entry (key 1)

        // Verify the new string representation reflects the eviction
        s = cache.toString();
        assertFalse("toString should no longer contain evicted entry 1=one", s.contains("1=one"));
        assertTrue("toString should contain entry 2=two", s.contains("2=two"));
        assertTrue("toString should contain entry 3=three", s.contains("3=three"));
        assertTrue("toString should contain entry 4=four", s.contains("4=four"));
    }
}
