package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code shutdown()} method of {@link LRUCache}.
 *
 * The test creates a cache with a mocked {@link ThreadedLRUCacheStrategy}
 * and verifies that invoking {@code shutdown()} on the cache delegates the
 * call to the strategy's {@code shutdown()} method exactly once.
 */
public class LRUCache_shutdown_16_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testShutdown() {
        // Arrange: create a mock strategy and a cache that uses it.
        ThreadedLRUCacheStrategy<Integer, String> mockStrategy =
                (ThreadedLRUCacheStrategy<Integer, String>) Mockito.mock(ThreadedLRUCacheStrategy.class);

        // The LRUCache constructor that accepts a custom strategy is used.
        LRUCache<Integer, String> cache = new LRUCache<Integer, String>(10, mockStrategy);

        // Act: shut the cache down.
        cache.shutdown();

        // Assert: the strategy's shutdown method must have been called exactly once.
        Mockito.verify(mockStrategy, Mockito.times(1)).shutdown();
    }
}
