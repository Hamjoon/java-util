package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LRUCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // Create a cache instance (generic types are not important for this test)
        LRUCache<Object, Object> cache = new LRUCache<>(5);

        // -----------------------------------------------------------------
        // 1) When the strategy is a ThreadedLRUCacheStrategy, shutdown()
        //    must invoke the static ThreadedLRUCacheStrategy.shutdown().
        // -----------------------------------------------------------------
        // Mock a ThreadedLRUCacheStrategy instance
        ThreadedLRUCacheStrategy threadedStrategy = Mockito.mock(ThreadedLRUCacheStrategy.class);

        // Inject the mock into the private 'strategy' field of LRUCache
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, threadedStrategy);

        // Mock the static method on ThreadedLRUCacheStrategy
        try (MockedStatic<ThreadedLRUCacheStrategy> staticMock = Mockito.mockStatic(ThreadedLRUCacheStrategy.class)) {
            // Call shutdown on the cache
            cache.shutdown();

            // Verify that the static shutdown() method was called exactly once
            staticMock.verify(() -> ThreadedLRUCacheStrategy.shutdown(), Mockito.times(1));
        }

        // -----------------------------------------------------------------
        // 2) When the strategy is NOT a ThreadedLRUCacheStrategy, shutdown()
        //    must NOT invoke the static ThreadedLRUCacheStrategy.shutdown().
        // -----------------------------------------------------------------
        // Mock a generic LockingLRUCacheStrategy (not a ThreadedLRUCacheStrategy)
        LockingLRUCacheStrategy nonThreadedStrategy = Mockito.mock(LockingLRUCacheStrategy.class);
        strategyField.set(cache, nonThreadedStrategy);

        // Mock the static method again to verify that it is NOT called
        try (MockedStatic<ThreadedLRUCacheStrategy> staticMock = Mockito.mockStatic(ThreadedLRUCacheStrategy.class)) {
            // Call shutdown on the cache
            cache.shutdown();

            // Verify that the static shutdown() method was never called
            staticMock.verifyNoInteractions();
        }
    }
}
