package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#putAll(Map)}.
 */
public class ThreadedLRUCacheStrategy_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a small capacity so we can verify eviction.
        // ThreadedLRUCacheStrategy does not have a single‑int constructor; it expects
        // a max size and an optional timeout (in milliseconds).  A timeout of 0 means
        // no expiration, which is suitable for this test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 0L);

        // Populate the cache with two entries.
        cache.put("a", 1);
        cache.put("b", 2);

        // Verify the initial state.
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(2, cache.size());

        // Prepare a map to add via putAll.
        Map<String, Integer> toAdd = new HashMap<>();
        toAdd.put("c", 3);
        toAdd.put("d", 4);

        // Perform the bulk put.
        cache.putAll(toAdd);

        // Because the cache capacity is 3, the least‑recently‑used entry ("a")
        // should have been evicted.
        assertNull("Entry 'a' should have been evicted", cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
        assertEquals(Integer.valueOf(4), cache.get("d"));
        assertEquals("Cache size should respect the max capacity", 3, cache.size());

        // Access 'b' to make it most‑recently used, then add another entry.
        cache.get("b");          // touch 'b' → most recent
        cache.put("e", 5);       // this should evict the least recent ('c')

        // Verify that the correct entry was evicted and the others remain.
        assertNull("Entry 'c' should have been evicted after adding 'e'", cache.get("c"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(4), cache.get("d"));
        assertEquals(Integer.valueOf(5), cache.get("e"));
        assertEquals("Cache size should still respect the max capacity", 3, cache.size());
    }
}
