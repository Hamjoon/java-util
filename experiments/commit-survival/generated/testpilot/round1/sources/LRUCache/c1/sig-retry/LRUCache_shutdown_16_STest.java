package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code shutdown()} method of {@link LRUCache}.
 * The test verifies that the cache forwards the shutdown request to the
 * underlying cache strategy.
 */
public class LRUCache_shutdown_16_STest {

    @Test
    public void testShutdown() {
        // Arrange: create a mock strategy and a cache that uses it
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<Integer, String> mockStrategy =
                (ThreadedLRUCacheStrategy<Integer, String>) Mockito.mock(ThreadedLRUCacheStrategy.class);

        // The LRUCache constructor that accepts a custom strategy is used so we can inject the mock.
        // Explicit generic type arguments are supplied to avoid diamond‑operator inference issues.
        LRUCache<Integer, String> cache = new LRUCache<Integer, String>(10, 1_000L, mockStrategy);

        // Act: invoke shutdown on the cache
        cache.shutdown();

        // Assert: the cache must have delegated the shutdown call to the strategy exactly once
        Mockito.verify(mockStrategy, Mockito.times(1)).shutdown();
    }
}
