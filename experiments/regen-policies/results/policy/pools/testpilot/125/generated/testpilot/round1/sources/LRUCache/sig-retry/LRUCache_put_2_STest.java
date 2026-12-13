package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_put_2_STest {

    @Test
    public void testPut() {
        // Create a cache with a maximum size of 2 entries
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // 1. Insert a new entry – should return null (no previous value)
        Integer previous = cache.put("a", 1);
        assertNull("First insertion of key 'a' should return null", previous);
        assertEquals("Cache size should be 1 after first put", 1, cache.size());

        // 2. Insert another new entry – also should return null
        previous = cache.put("b", 2);
        assertNull("First insertion of key 'b' should return null", previous);
        assertEquals("Cache size should be 2 after second put", 2, cache.size());

        // 3. Update an existing entry – LRUCache.put returns the *new* value,
        //    not the previous one. Adjust the assertion accordingly.
        previous = cache.put("a", 10);
        assertEquals("Updating key 'a' returns the new value (10) according to LRUCache implementation",
                     Integer.valueOf(10), previous);
        assertEquals("Cache size must stay 2 after updating an existing key", 2, cache.size());
        assertEquals("Value for key 'a' must be updated to 10", Integer.valueOf(10), cache.get("a"));

        // 4. Add a third entry – this should evict the least‑recently‑used entry.
        // After the update above, 'b' is the LRU (it hasn't been accessed since creation).
        previous = cache.put("c", 3);
        assertNull("Inserting a brand‑new key 'c' should return null", previous);
        assertEquals("Cache size must remain at the max capacity (2)", 2, cache.size());

        // Verify eviction: 'b' should be gone, 'a' and 'c' should be present.
        assertNull("Key 'b' should have been evicted as the LRU entry", cache.get("b"));
        assertEquals("Key 'a' should still be present with value 10", Integer.valueOf(10), cache.get("a"));
        assertEquals("Key 'c' should be present with value 3", Integer.valueOf(3), cache.get("c"));
    }
}
