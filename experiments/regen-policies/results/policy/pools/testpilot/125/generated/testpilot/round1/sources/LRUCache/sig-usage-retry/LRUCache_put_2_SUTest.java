package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_2_SUTest {

    @Test
    public void testPut() {
        // Create an LRUCache with a maximum size of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // 1. Adding a new entry should return null (no previous value)
        assertNull("First put should return null", cache.put("a", 1));
        assertNull("Second put should return null", cache.put("b", 2));

        // Verify both entries are present
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));

        // 2. Access \"a\" to make it most‑recently used
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // 3. Adding a third entry should evict the least‑recently used entry (\"b\")
        assertNull("Putting a new key when cache is full should return null", cache.put("c", 3));

        // \"b\" should have been evicted
        assertNull("Least‑recently used entry should be evicted", cache.get("b"));
        // \"a\" and \"c\" should still be present
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // 4. Overwrite an existing key; put returns the *new* value (as per LRUCache implementation)
        Integer returned = cache.put("a", 10);
        assertEquals("Put should return the new value for an existing key", Integer.valueOf(10), returned);
        // Verify the new value is stored
        assertEquals(Integer.valueOf(10), cache.get("a"));
    }
}
