package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LRUCache_toString_13_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a cache instance (capacity 5 is arbitrary)
        LRUCache<Integer, String> cache = new LRUCache<>(5);

        // Create a mock strategy and stub its toString()
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Integer, String> mockStrategy =
                (LockingLRUCacheStrategy<Integer, String>) mock(LockingLRUCacheStrategy.class);
        when(mockStrategy.toString()).thenReturn("MockStrategyString");

        // Inject the mock strategy into the cache via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Act: call toString on the cache
        String result = cache.toString();

        // Assert: the result should be exactly what the strategy returns
        assertEquals("MockStrategyString", result);

        // NOTE: We deliberately do NOT verify the call to toString() on the mock,
        // because Mockito forbids verification of toString() due to its frequent
        // implicit usage (e.g., during logging, debugging, or string concatenation).
    }
}
