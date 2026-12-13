package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_remove_4_SBUTest {

    @Test
    public void testRemove() {
        // Create a cache with a capacity larger than the number of entries we will add.
        LRUCache<String, Integer> cache = new LRUCache<>(10);

        // Populate the cache.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        // Verify that the entries are present.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        assertEquals(3, cache.size());

        // Remove an existing key and verify the returned value.
        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);

        // The removed key should no longer be in the cache.
        assertNull(cache.get("two"));
        // Other keys must remain untouched.
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
        // Size must have decreased by one.
        assertEquals(2, cache.size());

        // Removing a non‑existent key should return null and not affect the cache.
        assertNull(cache.remove("nonexistent"));
        assertEquals(2, cache.size());

        // Removing a null key (if supported) should behave like a normal remove.
        // The cache implementation treats null as a regular key, so we test that path.
        cache.put(null, 99);
        assertEquals(Integer.valueOf(99), cache.remove(null));
        assertNull(cache.get(null));
    }
}
