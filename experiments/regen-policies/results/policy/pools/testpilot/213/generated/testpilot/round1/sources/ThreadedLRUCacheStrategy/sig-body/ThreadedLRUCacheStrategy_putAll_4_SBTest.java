package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} implementation of {@link ThreadedLRUCacheStrategy}.
 * The test verifies that:
 * <ul>
 *   <li>All entries from the supplied map are added to the cache.</li>
 *   <li>The LRU eviction policy is honoured when the cache capacity is exceeded.</li>
 * </ul>
 */
public class ThreadedLRUCacheStrategy_putAll_4_SBTest {

    @Test
    public void testPutAll() {
        // Create a cache with a maximum size of 2 entries.
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 0L);

        // Prepare a map with three entries – more than the cache can hold.
        Map<String, Integer> source = new HashMap<>();
        source.put("first", 1);
        source.put("second", 2);
        source.put("third", 3);

        // Invoke the method under test.
        cache.putAll(source);

        // The cache should contain only the two most‑recently inserted entries
        // because its capacity is 2. The first entry ("first") must have been evicted.
        assertEquals("Cache size should be limited to its max capacity", 2, cache.size());

        // Verify eviction of the oldest entry.
        assertNull("The oldest entry should have been evicted", cache.get("first"));

        // Verify that the remaining entries are present with correct values.
        assertEquals("Value for key 'second' should be present", Integer.valueOf(2), cache.get("second"));
        assertEquals("Value for key 'third' should be present", Integer.valueOf(3), cache.get("third"));
    }
}
