package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests the {@code putAll} method of {@link LRUCache}.
 * The cache is configured with a maximum size of 2, so inserting more than two entries
 * via {@code putAll} should cause the least‑recently‑used entries to be evicted.
 */
public class LRUCache_putAll_3_SBTest {

    @Test
    public void testPutAll() {
        // Create a cache that can hold at most 2 entries.
        LRUCache<String, Integer> cache = new LRUCache<>(2);

        // Prime the cache with a single entry so we can verify LRU eviction order.
        cache.put("x", 0); // this entry should become the LRU after the next puts.

        // Build a map with three entries; the cache can only keep two of them.
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // Invoke the method under test.
        cache.putAll(source);

        // The cache size must respect the configured maximum.
        assertEquals("Cache should contain exactly 2 entries after putAll", 2, cache.size());

        // Because the cache evicts the least‑recently‑used entry, the first entry
        // inserted ("a") and the earlier priming entry ("x") must have been removed.
        assertFalse("Entry 'a' should have been evicted", cache.containsKey("a"));
        assertFalse("Entry 'x' should have been evicted", cache.containsKey("x"));

        // The two most recent entries ("b" and "c") must be present with correct values.
        assertTrue("Entry 'b' should be present", cache.containsKey("b"));
        assertTrue("Entry 'c' should be present", cache.containsKey("c"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }
}
