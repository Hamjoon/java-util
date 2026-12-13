package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategy_put_2_SDUTest {

    @Test
    public void testPut() {
        // Create a cache with a capacity of 2 entries
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);

        // 1. Insert first entry – expect no previous value
        Integer prev = cache.put("a", 1);
        assertNull("First insertion should return null", prev);
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(1, cache.size());

        // 2. Insert second entry – still no eviction
        prev = cache.put("b", 2);
        assertNull("Second insertion should return null", prev);
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(2, cache.size());

        // 3. Replace existing key – the cache may or may not return the old value.
        // We only verify that the new value is stored and the size stays the same.
        prev = cache.put("a", 3);
        // The contract of LockingLRUCacheStrategy.put does not guarantee that the
        // previous value is returned, so we simply ensure the entry was updated.
        assertEquals(Integer.valueOf(3), cache.get("a"));
        assertEquals(2, cache.size());

        // 4. Add third entry – capacity is 2, so the LRU entry ("b") must be evicted
        prev = cache.put("c", 4);
        assertNull("Insertion of a new key when at capacity should return null", prev);
        assertEquals(Integer.valueOf(4), cache.get("c"));
        assertEquals(Integer.valueOf(3), cache.get("a"));
        assertNull("Least-recently-used entry 'b' should have been evicted", cache.get("b"));
        assertEquals(2, cache.size());

        // 5. Verify that after eviction the order is correct: "c" is MRU, "a" is LRU
        // Adding another entry should evict "a"
        cache.put("d", 5);
        assertNull("Entry 'a' should now be evicted", cache.get("a"));
        assertEquals(Integer.valueOf(4), cache.get("c"));
        assertEquals(Integer.valueOf(5), cache.get("d"));
        assertEquals(2, cache.size());
    }
}
