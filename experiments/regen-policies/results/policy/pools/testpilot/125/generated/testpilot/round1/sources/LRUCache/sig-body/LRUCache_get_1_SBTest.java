package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link LRUCache#get(Object)} method.
 * The test verifies that the cache delegates to the underlying strategy
 * and returns the value (or {@code null}) supplied by that strategy.
 */
public class LRUCache_get_1_SBTest {

    @Test
    public void testGet() {
        // ----- Arrange -------------------------------------------------------
        // Create a mock strategy that the LRUCache will delegate to.
        @SuppressWarnings("unchecked")
        LRUCacheStrategy<String, String> mockStrategy =
                (LRUCacheStrategy<String, String>) Mockito.mock(LRUCacheStrategy.class);

        // Define the behavior of the mock for two different keys.
        Mockito.when(mockStrategy.get("present")).thenReturn("value");
        Mockito.when(mockStrategy.get("absent")).thenReturn(null);

        // Build the cache with a small capacity and the mocked strategy.
        LRUCache<String, String> cache = new LRUCache<>(3, mockStrategy);

        // ----- Act -----------------------------------------------------------
        String presentResult = cache.get("present");
        String absentResult  = cache.get("absent");

        // ----- Assert --------------------------------------------------------
        // The cache should return exactly what the strategy returns.
        assertEquals("value", presentResult);
        assertNull(absentResult);

        // Verify that the strategy's get method was invoked exactly once per key.
        Mockito.verify(mockStrategy, Mockito.times(1)).get("present");
        Mockito.verify(mockStrategy, Mockito.times(1)).get("absent");
    }
}
