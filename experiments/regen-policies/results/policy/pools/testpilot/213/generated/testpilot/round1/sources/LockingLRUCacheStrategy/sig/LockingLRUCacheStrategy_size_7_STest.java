package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LockingLRUCacheStrategy#size()}.
 */
public class LockingLRUCacheStrategy_size_7_STest {

    @Test
    public void testSize() {
        // Create an empty backing map and a strategy with a max capacity of 10
        ConcurrentHashMapNullSafe<String, String> backingMap = new ConcurrentHashMapNullSafe<>();
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(backingMap, 10);

        // Initially the cache should be empty
        assertEquals("Initial size should be 0", 0, strategy.size());

        // Add a couple of entries directly to the backing map
        backingMap.put("one", "1");
        backingMap.put("two", "2");
        assertEquals("Size should reflect two entries added directly to the map", 2, strategy.size());

        // Remove one entry and verify the size updates
        backingMap.remove("one");
        assertEquals("Size should reflect removal of one entry", 1, strategy.size());

        // Add more entries via the strategy's put method to trigger LRU eviction
        for (int i = 0; i < 20; i++) {
            strategy.put("key" + i, "value" + i);
        }

        // The size must never exceed the configured maximum (10)
        assertThat("Size must be bounded by the max capacity", strategy.size(),
                Matchers.lessThanOrEqualTo(10));
    }
}
