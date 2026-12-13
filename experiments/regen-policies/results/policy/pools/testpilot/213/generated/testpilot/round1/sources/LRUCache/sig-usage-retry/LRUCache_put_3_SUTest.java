package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class LRUCache_put_3_SUTest {

    @Test
    public void testPut() {
        // Create an LRUCache with a maximum size of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // 1. Put a new key – should return null (no previous mapping)
        Integer previous = cache.put("a", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Cache should contain the new entry", Integer.valueOf(1), cache.get("a"));
        assertEquals("Cache size should be 1", 1, cache.size());

        // 2. Put a second new key – also should return null
        previous = cache.put("b", 2);
        assertNull("Second insertion should return null", previous);
        assertEquals("Cache should contain the second entry", Integer.valueOf(2), cache.get("b"));
        assertEquals("Cache size should be 2", 2, cache.size());

        // 3. Insert a third key, causing eviction of the least‑recently‑used entry ("a")
        previous = cache.put("c", 3);
        assertNull("Insertion of a new key when cache is full should return null", previous);
        assertNull("Least‑recently‑used entry 'a' should have been evicted", cache.get("a"));
        assertEquals("Cache should now contain key 'b'", Integer.valueOf(2), cache.get("b"));
        assertEquals("Cache should now contain key 'c'", Integer.valueOf(3), cache.get("c"));
        assertEquals("Cache size should remain at max capacity (2)", 2, cache.size());

        // 4. Update an existing key – LRUCache returns the *new* value on update
        previous = cache.put("b", 20);
        assertEquals("Updating an existing key returns the new value (per LRUCache contract)", Integer.valueOf(20), previous);
        assertEquals("Value for key 'b' should be updated", Integer.valueOf(20), cache.get("b"));
        assertEquals("Cache size should still be 2 after update", 2, cache.size());

        // 5. Verify that the order is still LRU‑compliant after an update
        // Adding another entry should evict the least‑recently‑used key, which is now "c"
        cache.put("d", 4);
        assertNull("Key 'c' should be evicted after adding 'd'", cache.get("c"));
        assertEquals("Key 'b' should still be present", Integer.valueOf(20), cache.get("b"));
        assertEquals("Key 'd' should be present", Integer.valueOf(4), cache.get("d"));
    }
}
