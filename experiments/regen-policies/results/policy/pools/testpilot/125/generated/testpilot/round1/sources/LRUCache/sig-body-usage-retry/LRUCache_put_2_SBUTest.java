package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_2_SBUTest {

    @Test
    public void testPut() {
        // Create an LRUCache with a maximum size of 2 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // 1. Adding new entries should return null (no previous value).
        assertNull("First put should return null", cache.put("a", 1));
        assertNull("Second put should return null", cache.put("b", 2));

        // Verify that the entries are present.
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));

        // 2. Updating an existing key should return the *new* value (as per LRUCache implementation).
        Integer returned = cache.put("b", 20);
        assertEquals("Updating key 'b' should return the new value", Integer.valueOf(20), returned);
        assertEquals("Key 'b' should now hold the new value", Integer.valueOf(20), cache.get("b"));

        // 3. Adding a third entry should evict the least‑recently‑used entry ("a").
        assertNull("Putting a new key should return null", cache.put("c", 3));

        // Verify eviction and current contents.
        assertNull("Key 'a' should have been evicted", cache.get("a"));
        assertEquals(Integer.valueOf(20), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
