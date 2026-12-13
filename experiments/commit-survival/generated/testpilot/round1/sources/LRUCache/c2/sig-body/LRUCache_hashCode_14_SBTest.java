package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests that {@link LRUCache#hashCode()} delegates to the underlying strategy's {@code hashCode()}
 * implementation.
 */
public class LRUCache_hashCode_14_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Arrange: create a cache instance (any size works) and replace its strategy with a mock.
        LRUCache<Integer, String> cache = new LRUCache<>(10);

        // Create a mock strategy whose hashCode() returns a known constant.
        LockingLRUCacheStrategy<Integer, String> mockStrategy = Mockito.mock(LockingLRUCacheStrategy.class);
        final int expectedHash = 0xDEADBEEF;
        Mockito.when(mockStrategy.hashCode()).thenReturn(expectedHash);

        // Use reflection to inject the mock strategy into the cache instance.
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockStrategy);

        // Act: invoke hashCode on the cache.
        int actualHash = cache.hashCode();

        // Assert: the cache's hashCode should be exactly the mock's hashCode.
        assertEquals("LRUCache.hashCode() should delegate to its strategy's hashCode()", expectedHash, actualHash);
    }
}
