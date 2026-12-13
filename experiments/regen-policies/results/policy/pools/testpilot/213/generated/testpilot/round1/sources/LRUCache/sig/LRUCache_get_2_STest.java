package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_get_2_STest {

    @Test
    public void testGet() {
        // Create a cache with a maximum size of 3 entries
        LRUCache<String, Integer> cache = new LRUCache<>(3);

        // Populate the cache
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Access "a" – this should return the correct value
        Integer aValue = cache.get("a");
        assertEquals(Integer.valueOf(1), aValue);

        // After the get, "a" becomes the most‑recently‑used entry.
        // Insert a new entry, causing the cache to exceed its capacity.
        cache.put("d", 4);

        // The least‑recently‑used entry should have been evicted.
        // Because "a" was accessed, "b" is now the LRU and should be gone.
        assertNull("Entry 'b' should have been evicted", cache.get("b"));

        // The remaining entries must still be present.
        assertEquals(Integer.valueOf(3), cache.get("c"));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(4), cache.get("d"));
    }
}
