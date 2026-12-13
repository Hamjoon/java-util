package com.cedarsoftware.util.cache;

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
        // Create a strategy with a max capacity of 10
        LockingLRUCacheStrategy<String, String> strategy = new LockingLRUCacheStrategy<>(10);

        // Initially the cache should be empty
        assertEquals("Initial size should be 0", 0, strategy.size());

        // Add a couple of entries via the strategy
        strategy.put("one", "1");
        strategy.put("two", "2");
        assertEquals("Size should reflect two entries added via the strategy", 2, strategy.size());

        // Remove one entry and verify the size updates
        strategy.remove("one");
        assertEquals("Size should reflect removal of one entry", 1, strategy.size());

        // Add more entries via the strategy's put method to trigger LRU eviction
        for (int i = 0; i < 20; i++) {
            strategy.put("key" + i, "value" + i);
        }

        // The size must never exceed the configured maximum (10)
        assertThat("Size must be bounded by the max capacity",
                strategy.size(),
                Matchers.lessThanOrEqualTo(10));
    }
}
