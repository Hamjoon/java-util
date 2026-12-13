package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class LRUCache_keySet_11_SBTest {

    @Test
    public void testKeySet() {
        // Create a cache with a max size of 3 entries
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Verify that keySet contains exactly the inserted keys
        Set<Integer> keys = cache.keySet();
        assertEquals("keySet size should be 3 after three puts", 3, keys.size());
        assertTrue("keySet should contain key 1", keys.contains(1));
        assertTrue("keySet should contain key 2", keys.contains(2));
        assertTrue("keySet should contain key 3", keys.contains(3));

        // Adding a fourth entry should evict the least‑recently‑used entry (key 1)
        cache.put(4, "four");
        Set<Integer> keysAfterEviction = cache.keySet();
        assertEquals("keySet size should still be 3 after eviction", 3, keysAfterEviction.size());
        assertFalse("keySet should no longer contain evicted key 1", keysAfterEviction.contains(1));
        assertTrue("keySet should contain key 2", keysAfterEviction.contains(2));
        assertTrue("keySet should contain key 3", keysAfterEviction.contains(3));
        assertTrue("keySet should contain newly added key 4", keysAfterEviction.contains(4));

        // The keySet view should be live: removing a key via the set removes it from the cache
        boolean removed = keysAfterEviction.remove(2);
        assertTrue("remove(2) should return true", removed);
        assertFalse("Cache should no longer contain key 2 after removal via keySet", cache.containsKey(2));
        assertEquals("Cache size should be 2 after removal", 2, cache.size());

        // Adding another entry should fill the cache back to its max size without further eviction
        cache.put(5, "five");
        Set<Integer> finalKeys = cache.keySet();
        assertEquals("Cache should be back to max size 3", 3, finalKeys.size());
        assertTrue(finalKeys.contains(3));
        assertTrue(finalKeys.contains(4));
        assertTrue(finalKeys.contains(5));
    }
}
