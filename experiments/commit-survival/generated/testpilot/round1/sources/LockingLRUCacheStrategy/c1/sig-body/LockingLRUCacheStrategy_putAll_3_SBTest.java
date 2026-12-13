package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link LockingLRUCacheStrategy}.
 * The test verifies that all entries from the supplied map are inserted
 * into the cache and that the cache reports the correct size and values.
 */
public class LockingLRUCacheStrategy_putAll_3_SBTest {

    @Test
    public void testPutAll() {
        // Create a cache with a capacity larger than the number of entries we will add.
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // Prepare a map with several entries.
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        source.put("four", 4);
        source.put("five", 5);

        // Ensure the cache is initially empty.
        assertEquals(0, cache.size());

        // Invoke the method under test.
        cache.putAll(source);

        // Verify that the cache now contains exactly the entries from the source map.
        assertEquals(source.size(), cache.size());
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            assertTrue("Cache should contain key: " + e.getKey(), cache.containsKey(e.getKey()));
            assertEquals("Value for key " + e.getKey() + " should match", e.getValue(), cache.get(e.getKey()));
        }

        // Verify that calling putAll with an empty map does not change the cache.
        Map<String, Integer> empty = new HashMap<>();
        cache.putAll(empty);
        assertEquals(source.size(), cache.size()); // size unchanged
    }
}
