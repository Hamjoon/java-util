package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests for {@link LRUCache#putAll(Map)}.
 */
public class LRUCache_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a maximum size of 2 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Seed the cache with a single entry.
        cache.put("a", 1);
        assertEquals("Initial cache size should be 1", 1, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // Build a map with three entries; one key overlaps the existing cache entry.
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("b", 2);          // new entry
        map.put("c", 3);          // new entry
        map.put("b", 20);         // duplicate key with a different value (will overwrite previous "b")

        // Apply putAll – this should add/overwrite entries and respect the LRU capacity.
        cache.putAll(map);

        // After putAll the cache must contain only the two most‑recently used keys.
        // Because the capacity is 2, the original key "a" should have been evicted.
        assertEquals("Cache size must respect the max capacity of 2", 2, cache.size());

        // Verify that "a" has been evicted.
        assertNull("Key 'a' should have been evicted", cache.get("a"));

        // Verify that "b" has been overwritten with the new value (20) and is present.
        assertEquals("Key 'b' should contain the overwritten value", Integer.valueOf(20), cache.get("b"));

        // Verify that "c" is present with its original value.
        assertEquals("Key 'c' should be present with value 3", Integer.valueOf(3), cache.get("c"));

        // Finally, ensure that passing a null map throws NPE.
        try {
            cache.putAll(null);
            fail("putAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
