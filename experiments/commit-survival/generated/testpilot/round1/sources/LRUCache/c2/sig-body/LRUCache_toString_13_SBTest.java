package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LRUCache_toString_13_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a cache instance (capacity 5 is arbitrary)
        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // Create a mock strategy and program its toString()
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Integer, String> mockStrategy =
                (LockingLRUCacheStrategy<Integer, String>) Mockito.mock(LockingLRUCacheStrategy.class);
        when(mockStrategy.toString()).thenReturn("MockStrategyString");

        // Inject the mock strategy into the cache via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Act: call toString on the cache
        String result = cache.toString();

        // Assert: the result should be exactly what the strategy returns
        assertEquals("MockStrategyString", result);

        // Verify that the strategy's toString was invoked exactly once
        verify(mockStrategy, times(1)).toString();
    }
}
