package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LRUCache_shutdown_16_SBTest {

    @Test
    public void testShutdown() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a cache and force its strategy to be a
        // ThreadedLRUCacheStrategy instance.
        // ------------------------------------------------------------
        LRUCache<Object, Object> cache = new LRUCache<>(5); // any ctor that exists

        // Explicitly specify the generic types for the strategy so the compiler can
        // infer the correct constructor signature.
        ThreadedLRUCacheStrategy<Object, Object> threadedStrategy =
                new ThreadedLRUCacheStrategy<Object, Object>(5);

        // The 'strategy' field in LRUCache is private; make it accessible and replace it.
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, threadedStrategy);

        // ------------------------------------------------------------
        // Act – invoke shutdown while mocking the static method.
        // ------------------------------------------------------------
        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic =
                     Mockito.mockStatic(ThreadedLRUCacheStrategy.class)) {

            cache.shutdown();   // should call ThreadedLRUCacheStrategy.shutdown()

            // ------------------------------------------------------------
            // Assert – verify that the static shutdown method was indeed called.
            // ------------------------------------------------------------
            mockedStatic.verify(() -> ThreadedLRUCacheStrategy.shutdown());
        }
    }
}
