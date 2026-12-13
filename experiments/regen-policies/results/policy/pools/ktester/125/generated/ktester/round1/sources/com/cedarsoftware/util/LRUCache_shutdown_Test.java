package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class LRUCache_shutdown_Test {

    private LRUCache<Integer, String> cache;

    private MockedStatic<ThreadedLRUCacheStrategy> threadedStrategyMock;

    /**
     * Minimal concrete subclass of {@link ThreadedLRUCacheStrategy}. The
     * implementation details are irrelevant for the shutdown test – we only
     * need an object that is {@code instanceof ThreadedLRUCacheStrategy}.
     *
     * The superclass constructor requires a capacity and a cleanup‑delay in
     * milliseconds. The original test used a delay of {@code 1} which violates
     * the {@code ThreadedLRUCacheStrategy} contract (the delay must be at least
     * 10 ms). Using {@code 10} satisfies the requirement while still keeping the
     * values trivial.
     */
    private static class SubThreadedLRUCacheStrategy extends ThreadedLRUCacheStrategy {

        SubThreadedLRUCacheStrategy() {
            // capacity = 1 (arbitrary), cleanupDelayMillis = 10 (minimum allowed)
            super(1, 10);
        }
    }

    /**
     * Create a fresh static‑mock for every test so that interactions are isolated.
     */
    @BeforeEach
    void setupBeforeEach() {
        threadedStrategyMock = mockStatic(ThreadedLRUCacheStrategy.class);
    }

    /**
     * Close the static‑mock after each test to avoid leaking state between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        threadedStrategyMock.close();
    }

    @Test
    @DisplayName("shutdown() should trigger ThreadedLRUCacheStrategy.shutdown() when using THREADed strategy")
    void shutdownInvokesThreadedStrategy() {
        // given
        cache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        // when
        cache.shutdown();
        // then
        threadedStrategyMock.verify(() -> ThreadedLRUCacheStrategy.shutdown(), times(1));
    }

    @Test
    @DisplayName("shutdown() must NOT call ThreadedLRUCacheStrategy.shutdown() when using LOCKING strategy")
    void shutdownDoesNotInvokeThreadedWhenLocking() {
        // given
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        // when
        cache.shutdown();
        // then
        threadedStrategyMock.verifyNoInteractions();
    }

    @Test
    @DisplayName("shutdown() should invoke static shutdown() when strategy is a subclass of ThreadedLRUCacheStrategy")
    void shutdownInvokesWhenStrategyIsSubclass() throws Exception {
        // given – create a cache with any strategy, then replace the private field
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        ThreadedLRUCacheStrategy subclassInstance = new SubThreadedLRUCacheStrategy();
        // inject the subclass instance via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, subclassInstance);
        // when
        cache.shutdown();
        // then – static shutdown must be called exactly once
        threadedStrategyMock.verify(() -> ThreadedLRUCacheStrategy.shutdown(), times(1));
    }

    @Test
    @DisplayName("shutdown() should do nothing and not throw when internal strategy is null")
    void shutdownDoesNothingWhenStrategyIsNull() throws Exception {
        // given – construct a cache and set its strategy to null
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, null);
        // when / then – no exception and no static interaction
        assertDoesNotThrow(() -> cache.shutdown());
        threadedStrategyMock.verifyNoInteractions();
    }

    @Test
    @DisplayName("shutdown() should invoke static shutdown() even when strategy is a Mockito mock of ThreadedLRUCacheStrategy")
    void shutdownInvokesWhenStrategyIsMockedThreadedStrategy() throws Exception {
        // given – mock the concrete class
        ThreadedLRUCacheStrategy mockedStrategy = mock(ThreadedLRUCacheStrategy.class);
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        // inject the mock via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cache, mockedStrategy);
        // when
        cache.shutdown();
        // then – static shutdown must still be called once
        threadedStrategyMock.verify(() -> ThreadedLRUCacheStrategy.shutdown(), times(1));
    }

    @Test
    @DisplayName("shutdown() should propagate RuntimeException thrown by ThreadedLRUCacheStrategy.shutdown()")
    void shutdownPropagatesRuntimeException() {
        // given – a cache that uses the threaded strategy
        cache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        RuntimeException expected = new RuntimeException("boom");
        threadedStrategyMock.when(ThreadedLRUCacheStrategy::shutdown).thenThrow(expected);
        // when / then – the same exception should be re‑thrown
        RuntimeException actual = assertThrows(RuntimeException.class, () -> cache.shutdown());
        Assertions.assertSame(expected, actual);
    }
}
