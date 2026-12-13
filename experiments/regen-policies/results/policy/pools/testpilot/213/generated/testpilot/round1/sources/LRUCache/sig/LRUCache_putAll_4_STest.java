package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link LRUCache#putAll(java.util.Map)}.
 */
public class LRUCache_putAll_4_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a maximum size of 3 entries.
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // Seed the cache with a single entry that will later be overwritten.
        cache.put(1, "old");

        // Build a map that contains four entries, one of which has the same key as the
        // pre‑seeded entry (key 1). The map is a LinkedHashMap so the iteration order
        // is predictable (insertion order).
        Map<Integer, String> source = new LinkedHashMap<>();
        source.put(1, "new");   // will replace the existing entry
        source.put(2, "two");
        source.put(3, "three");
        source.put(4, "four");

        // Invoke the method under test.
        cache.putAll(source);

        // --------------------------------------------------------------------
        // Verify size constraints – the cache capacity is 3, so exactly three
        // entries must be present after the operation.
        // --------------------------------------------------------------------
        assertEquals("Cache should contain exactly 3 entries after putAll", 3, cache.size());

        // --------------------------------------------------------------------
        // Verify that the LRU eviction policy behaved as expected.
        // The putAll implementation adds entries one by one; after the fourth
        // insertion the least‑recently‑used entry (key 1) should have been evicted.
        // --------------------------------------------------------------------
        assertFalse("Key 1 should have been evicted", cache.containsKey(1));
        assertTrue("Key 2 should be present", cache.containsKey(2));
        assertTrue("Key 3 should be present", cache.containsKey(3));
        assertTrue("Key 4 should be present", cache.containsKey(4));

        // --------------------------------------------------------------------
        // Verify that the values are the ones supplied by the source map.
        // --------------------------------------------------------------------
        assertEquals("Value for key 2 is incorrect", "two", cache.get(2));
        assertEquals("Value for key 3 is incorrect", "three", cache.get(3));
        assertEquals("Value for key 4 is incorrect", "four", cache.get(4));

        // --------------------------------------------------------------------
        // Verify that a null argument results in a NullPointerException,
        // matching the contract of java.util.Map.putAll.
        // --------------------------------------------------------------------
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when putAll is called with null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
