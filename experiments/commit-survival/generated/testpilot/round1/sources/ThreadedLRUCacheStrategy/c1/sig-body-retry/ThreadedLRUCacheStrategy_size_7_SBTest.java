package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code size()} method of {@link ThreadedLRUCacheStrategy}.
 * The test injects a mocked {@code ConcurrentHashMapNullSafe} into the strategy
 * and verifies that {@code size()} returns the value supplied by the mock.
 */
public class ThreadedLRUCacheStrategy_size_7_SBTest {

    @Test
    public void testSize() throws Exception {
        // Create the strategy instance using the required constructor (capacity, concurrencyLevel)
        ThreadedLRUCacheStrategy<Object, Object> strategy = new ThreadedLRUCacheStrategy<>(16, 4);

        // Mock the underlying cache and stub its size() method
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> mockCache =
                (ConcurrentHashMapNullSafe<Object, Object>) Mockito.mock(ConcurrentHashMapNullSafe.class);
        Mockito.when(mockCache.size()).thenReturn(42);

        // Inject the mock into the private 'cache' field of the strategy
        Field cacheField = ThreadedLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(strategy, mockCache);

        // Verify that size() delegates to the mocked cache
        int reportedSize = strategy.size();
        assertEquals("The size reported by ThreadedLRUCacheStrategy should match the mocked cache size.", 42, reportedSize);
    }
}
