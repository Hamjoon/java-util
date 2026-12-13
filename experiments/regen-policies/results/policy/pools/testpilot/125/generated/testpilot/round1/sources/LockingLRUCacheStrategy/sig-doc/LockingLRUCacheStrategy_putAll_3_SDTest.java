package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Tests for {@link LockingLRUCacheStrategy#putAll(Map)}.
 */
public class LockingLRUCacheStrategy_putAll_3_SDTest {

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // 1. Verify that a null argument causes a NullPointerException.
        // -----------------------------------------------------------------
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when calling putAll(null)");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }

        // -----------------------------------------------------------------
        // 2. Verify that putAll adds all entries atomically and respects the
        //    LRU eviction policy when the cache capacity is exceeded.
        // -----------------------------------------------------------------
        // Use a LinkedHashMap to guarantee insertion order (a, b, c).
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        // The cache capacity is 2, so after putting three entries the
        // least‑recently‑used entry ("a") must be evicted.
        cache.putAll(source);

        // "a" should have been evicted.
        assertNull("Entry 'a' should have been evicted by LRU policy", cache.get("a"));

        // "b" and "c" should be present.
        assertEquals("Entry 'b' should be present with value 2", Integer.valueOf(2), cache.get("b"));
        assertEquals("Entry 'c' should be present with value 3", Integer.valueOf(3), cache.get("c"));

        // The cache size must reflect the maximum capacity (2).
        assertEquals("Cache size should be equal to its max capacity (2)", 2, cache.size());
    }
}
