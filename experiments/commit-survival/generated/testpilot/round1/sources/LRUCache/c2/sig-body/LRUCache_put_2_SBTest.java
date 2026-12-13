package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code put(K,V)} method of {@link LRUCache}.
 * The test verifies that the cache delegates the call to its underlying strategy
 * and returns the value supplied by the strategy (previous value or {@code null}).
 */
public class LRUCache_put_2_SBTest {

    @Test
    public void testPut() {
        // Arrange: create a mock strategy and configure its behaviour
        @SuppressWarnings("unchecked")
        LRUCacheStrategy<String, Integer> mockStrategy = Mockito.mock(LRUCacheStrategy.class);
        // First insertion – no previous value
        Mockito.when(mockStrategy.put("key1", 100)).thenReturn(null);
        // Second insertion with same key – previous value should be returned
        Mockito.when(mockStrategy.put("key1", 200)).thenReturn(100);

        // Create the cache with the mocked strategy
        LRUCache<String, Integer> cache = new LRUCache<>(5, mockStrategy);

        // Act & Assert: first put
        Integer firstResult = cache.put("key1", 100);
        assertNull("First put should return null when the key is new", firstResult);
        Mockito.verify(mockStrategy, Mockito.times(1)).put("key1", 100);

        // Act & Assert: second put (replace existing entry)
        Integer secondResult = cache.put("key1", 200);
        assertEquals("Second put should return the previous value associated with the key",
                     Integer.valueOf(100), secondResult);
        Mockito.verify(mockStrategy, Mockito.times(1)).put("key1", 200);
    }
}
