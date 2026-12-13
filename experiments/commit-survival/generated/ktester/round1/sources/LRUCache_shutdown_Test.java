package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LRUCache_shutdown_Test {

    private LRUCache<Integer, String> threadedCache;

    private LRUCache<Integer, String> lockingCache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a cache that uses the threaded strategy.
        threadedCache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        // Create a cache that uses the locking strategy.
        lockingCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
    }

    @AfterAll
    static void teardownAfterAll() {
        // As a safety net, invoke the real shutdown in case a threaded cache
        // was left running by a test that failed before calling shutdown().
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Helper that uses reflection to replace the private {@code strategy} field.
     *
     * @param cache   the LRUCache instance whose field should be altered
     * @param strategy the new strategy object (may be {@code null})
     */
    private static void setStrategyViaReflection(LRUCache<?, ?> cache, Map<?, ?> strategy) throws Exception {
        Field field = LRUCache.class.getDeclaredField("strategy");
        field.setAccessible(true);
        field.set(cache, strategy);
    }

    @Test
    void shutdownInvokesThreadedStrategyWhenThreaded() {
        // GIVEN: a mocked static view of ThreadedLRUCacheStrategy
        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = mockStatic(ThreadedLRUCacheStrategy.class)) {
            // WHEN: shutdown is called on a cache that uses the threaded strategy
            threadedCache.shutdown();
            // THEN: the static shutdown method should be invoked exactly once
            mockedStatic.verify(ThreadedLRUCacheStrategy::shutdown, times(1));
        }
    }

    @Test
    void shutdownDoesNotInvokeThreadedStrategyWhenLocking() {
        // GIVEN: a mocked static view of ThreadedLRUCacheStrategy
        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = mockStatic(ThreadedLRUCacheStrategy.class)) {
            // WHEN: shutdown is called on a cache that uses the locking strategy
            lockingCache.shutdown();
            // THEN: the static shutdown method should never be called
            mockedStatic.verifyNoInteractions();
        }
    }

    @Test
    void shutdownIsIdempotentForThreadedCache() {
        // GIVEN: a mocked static view of ThreadedLRUCacheStrategy
        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = mockStatic(ThreadedLRUCacheStrategy.class)) {
            // WHEN: shutdown is called multiple times
            threadedCache.shutdown();
            threadedCache.shutdown();
            // THEN: the static shutdown method should be invoked for each call
            mockedStatic.verify(ThreadedLRUCacheStrategy::shutdown, times(2));
        }
    }

    /**
     * When the internal strategy is a plain {@link HashMap}, the static shutdown
     * must not be invoked.
     */
    @Test
    void shutdownDoesNotInvokeWhenStrategyIsPlainHashMap() throws Exception {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        setStrategyViaReflection(cache, new HashMap<>());
        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = mockStatic(ThreadedLRUCacheStrategy.class)) {
            cache.shutdown();
            mockedStatic.verifyNoInteractions();
        }
    }

    /**
     * Defensive case: the private {@code strategy} field is {@code null}.
     * The method should simply return without throwing NPE.
     */
    @Test
    void shutdownHandlesNullStrategyGracefully() throws Exception {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        setStrategyViaReflection(cache, null);
        // No static mocking needed – we only assert that no exception is thrown.
        assertDoesNotThrow(cache::shutdown);
    }

    /**
     * Verify that a RuntimeException thrown by the static shutdown method
     * propagates unchanged.
     */
    @Test
    void shutdownPropagatesRuntimeExceptionFromThreadedStrategy() {
        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = mockStatic(ThreadedLRUCacheStrategy.class)) {
            RuntimeException ex = new RuntimeException("boom");
            mockedStatic.when(ThreadedLRUCacheStrategy::shutdown).thenThrow(ex);
            RuntimeException thrown = assertThrows(RuntimeException.class, threadedCache::shutdown);
            assertSame(ex, thrown, "The RuntimeException should be propagated as‑is");
        }
    }

    /**
     * Verify that an {@link Error} thrown by the static shutdown method
     * propagates unchanged.
     */
    @Test
    void shutdownPropagatesErrorFromThreadedStrategy() {
        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = mockStatic(ThreadedLRUCacheStrategy.class)) {
            AssertionError err = new AssertionError("assertion failed");
            mockedStatic.when(ThreadedLRUCacheStrategy::shutdown).thenThrow(err);
            AssertionError thrown = assertThrows(AssertionError.class, threadedCache::shutdown);
            assertSame(err, thrown, "The Error should be propagated as‑is");
        }
    }

    /**
     * Verify that a {@link SecurityException} thrown by the static shutdown method
     * propagates unchanged.
     */
    @Test
    void shutdownPropagatesSecurityExceptionFromThreadedStrategy() {
        try (MockedStatic<ThreadedLRUCacheStrategy> mockedStatic = mockStatic(ThreadedLRUCacheStrategy.class)) {
            SecurityException secEx = new SecurityException("no permission");
            mockedStatic.when(ThreadedLRUCacheStrategy::shutdown).thenThrow(secEx);
            SecurityException thrown = assertThrows(SecurityException.class, threadedCache::shutdown);
            assertSame(secEx, thrown, "The SecurityException should be propagated as‑is");
        }
    }
}