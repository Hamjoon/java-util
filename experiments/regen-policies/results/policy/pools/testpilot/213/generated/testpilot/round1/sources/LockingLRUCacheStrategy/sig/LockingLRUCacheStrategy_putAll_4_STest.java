package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link LockingLRUCacheStrategy#putAll(Map)}.
 */
public class LockingLRUCacheStrategy_putAll_4_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a maximum size of 2 entries.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // Seed the cache with a single entry.
        cache.put("a", 1);
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(1, cache.size());

        // Prepare a map containing two new entries.
        Map<String, Integer> incoming = new ConcurrentHashMapNullSafe<>();
        incoming.put("b", 2);
        incoming.put("c", 3);

        // Invoke putAll – this should add both entries and evict the least‑recently‑used entry ("a").
        cache.putAll(incoming);

        // The cache capacity is 2, so it must contain exactly the two most recent entries.
        assertEquals(2, cache.size());
        assertNull("Entry 'a' should have been evicted by LRU policy", cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // Verify that passing a null map results in a NullPointerException.
        try {
            cache.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
