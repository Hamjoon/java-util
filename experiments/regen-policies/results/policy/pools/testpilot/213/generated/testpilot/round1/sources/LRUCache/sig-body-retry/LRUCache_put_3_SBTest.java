package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_3_SBTest {

    @Test
    public void testPut() {
        // Create a cache with a maximum size of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Adding new keys should return null (no previous value)
        assertNull("First insertion of 'a' should return null", cache.put("a", 1));
        assertNull("First insertion of 'b' should return null", cache.put("b", 2));
        assertNull("First insertion of 'c' should return null", cache.put("c", 3));

        // Updating an existing key returns the *new* value according to the current LRUCache implementation
        Integer returned = cache.put("b", 20);
        assertEquals("Updating 'b' should return the new value", Integer.valueOf(20), returned);

        // Adding a fourth entry forces eviction of the least‑recently‑used entry.
        // After the previous put, the usage order is: c (oldest), a, b (most recent)
        // Therefore, inserting "d" should evict "c".
        assertNull("Insertion of 'd' should return null", cache.put("d", 4));

        // Verify that the evicted entry is no longer present
        assertNull("Key 'c' should have been evicted", cache.get("c"));

        // Verify that the remaining entries are still present with correct values
        assertEquals("Key 'a' should still be present", Integer.valueOf(1), cache.get("a"));
        assertEquals("Key 'b' should reflect the updated value", Integer.valueOf(20), cache.get("b"));
        assertEquals("Key 'd' should be present with its value", Integer.valueOf(4), cache.get("d"));
    }
}
