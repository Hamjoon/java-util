package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_putAll_3_SBTest {

    @Test
    public void testPutAll() {
        // The ThreadedLRUCacheStrategy constructor expects the maximum size
        // and a concurrency level (the number of internal segments).  A
        // small concurrency level is sufficient for this test.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 2);

        // First batch of entries – fits exactly into the cache.
        Map<String, Integer> firstBatch = new HashMap<>();
        firstBatch.put("a", 1);
        firstBatch.put("b", 2);
        firstBatch.put("c", 3);

        cache.putAll(firstBatch);

        // Verify that all three entries are present.
        assertEquals(3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));

        // Second batch – exceeds the cache capacity, causing evictions.
        Map<String, Integer> secondBatch = new HashMap<>();
        secondBatch.put("d", 4);
        secondBatch.put("e", 5);

        cache.putAll(secondBatch);

        // After inserting "d" and "e", the cache should still contain only 3 entries.
        // The LRU policy should have evicted the two oldest entries: "a" then "b".
        assertEquals(3, cache.size());

        // "c", "d", and "e" should remain.
        assertNull("Entry 'a' should have been evicted", cache.get("a"));
        assertNull("Entry 'b' should have been evicted", cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
        assertEquals(Integer.valueOf(4), cache.get("d"));
        assertEquals(Integer.valueOf(5), cache.get("e"));
    }
}
