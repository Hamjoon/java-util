package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#putAll(java.util.Map)}.
 */
public class ThreadedLRUCacheStrategy_putAll_3_STest {

    @Test
    public void testPutAll() {
        // Create a cache with a modest capacity.
        ThreadedLRUCacheStrategy<Integer, String> cache =
                new ThreadedLRUCacheStrategy<Integer, String>(5);

        // First put a few entries via putAll.
        Map<Integer, String> firstBatch = new HashMap<>();
        firstBatch.put(1, "one");
        firstBatch.put(2, "two");
        cache.putAll(firstBatch);

        // Verify that the entries are present.
        assertEquals("Cache should contain 2 entries after first putAll", 2, cache.size());
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));

        // Now put a second batch that overwrites an existing key and adds a new one.
        Map<Integer, String> secondBatch = new HashMap<>();
        secondBatch.put(1, "ONE");   // overwrite existing key 1
        secondBatch.put(3, "three"); // new key
        cache.putAll(secondBatch);

        // Verify that the cache now contains three distinct keys.
        assertEquals("Cache should contain 3 entries after second putAll", 3, cache.size());
        // Overwritten value should be visible.
        assertEquals("ONE", cache.get(1));
        // Previously existing entry that wasn't overwritten should stay unchanged.
        assertEquals("two", cache.get(2));
        // New entry should be present.
        assertEquals("three", cache.get(3));

        // Finally, put an empty map and ensure the cache state is unchanged.
        Map<Integer, String> emptyBatch = new HashMap<>();
        cache.putAll(emptyBatch);
        assertEquals("Cache size should remain unchanged after putting an empty map", 3, cache.size());
        assertEquals("ONE", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
    }
}
