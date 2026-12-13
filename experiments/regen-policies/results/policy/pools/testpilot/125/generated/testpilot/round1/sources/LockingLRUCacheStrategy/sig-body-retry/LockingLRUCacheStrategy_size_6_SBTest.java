package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the {@code size()} method of {@link LockingLRUCacheStrategy}.
 * The method should simply delegate to the underlying cache's {@code size()} method.
 */
public class LockingLRUCacheStrategy_size_6_SBTest {

    @Test
    public void testSize() throws Exception {
        // Arrange: create a mock underlying cache that returns a known size.
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<String, Integer> mockCache =
                (ConcurrentHashMapNullSafe<String, Integer>) Mockito.mock(ConcurrentHashMapNullSafe.class);
        when(mockCache.size()).thenReturn(5);

        // Create the strategy instance.  The constructor requires a maximum size; we can use any
        // positive integer because the underlying cache will be replaced by the mock.
        LockingLRUCacheStrategy<String, Integer> strategy = new LockingLRUCacheStrategy<>(10);

        // Inject the mock cache via reflection.
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // Act: call size()
        int result = strategy.size();

        // Assert: the result matches the mock's size and the delegate was invoked exactly once.
        assertEquals("LockingLRUCacheStrategy.size() should return the underlying cache size", 5, result);
        verify(mockCache, times(1)).size();
    }
}
