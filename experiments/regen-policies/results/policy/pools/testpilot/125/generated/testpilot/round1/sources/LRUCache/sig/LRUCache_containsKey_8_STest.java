package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_containsKey_8_STest {

    @Test
    public void testContainsKey() {
        // Create a small LRU cache with a capacity of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Keys that have been added must be reported as present.
        assertTrue("Cache should contain key 2", cache.containsKey(2));
        assertTrue("Cache should contain key 3", cache.containsKey(3));

        // A key that has never been added must not be reported as present.
        assertFalse("Cache should not contain key 99", cache.containsKey(99));

        // Adding a fourth entry forces eviction of the least‑recently‑used entry (key 1).
        cache.put(4, "four");

        // After eviction, the evicted key must no longer be present.
        assertFalse("Key 1 should have been evicted", cache.containsKey(1));

        // Keys that remain in the cache must still be reported as present.
        assertTrue("Cache should still contain key 2", cache.containsKey(2));
        assertTrue("Cache should contain newly added key 4", cache.containsKey(4));

        // The cache does not accept null keys; containsKey(null) should return false.
        assertFalse("Cache should not contain a null key", cache.containsKey(null));
    }
}
