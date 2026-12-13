package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code getCapacity()} method of {@link LRUCache}.
 * The test verifies that the method correctly delegates to the underlying
 * strategy, whether it is a {@link ThreadedLRUCacheStrategy} or a
 * {@link LockingLRUCacheStrategy}.
 */
public class LRUCache_getCapacity_1_SBTest {

    @Test
    public void testGetCapacity() throws Exception {
        // Create a cache instance – the concrete capacity is irrelevant because we will
        // replace the internal strategy with mocks.
        LRUCache<Integer, String> cache = new LRUCache<>(1);

        // Access the private 'strategy' field via reflection.
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);

        // ----- Test with ThreadedLRUCacheStrategy -----
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<Integer, String> threadedMock =
                (ThreadedLRUCacheStrategy<Integer, String>) Mockito.mock(ThreadedLRUCacheStrategy.class);
        Mockito.when(threadedMock.getCapacity()).thenReturn(42);
        strategyField.set(cache, threadedMock);

        assertEquals("Capacity should be delegated to ThreadedLRUCacheStrategy",
                42, cache.getCapacity());

        // ----- Test with LockingLRUCacheStrategy -----
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy<Integer, String> lockingMock =
                (LockingLRUCacheStrategy<Integer, String>) Mockito.mock(LockingLRUCacheStrategy.class);
        Mockito.when(lockingMock.getCapacity()).thenReturn(7);
        strategyField.set(cache, lockingMock);

        assertEquals("Capacity should be delegated to LockingLRUCacheStrategy",
                7, cache.getCapacity());
    }
}
