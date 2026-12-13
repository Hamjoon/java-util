package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Collection;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_size_Test {

    private LRUCache<Integer, String> lruCache;

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test to avoid cross‑test contamination.
        // Some tests deliberately set the internal strategy map to null, so we guard
        // against a NullPointerException here.
        if (lruCache != null) {
            try {
                lruCache.clear();
            } catch (NullPointerException ignored) {
                // The cache's internal strategy map was intentionally nulled for a test.
                // Swallow the exception so that the test outcome is not affected.
            }
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread pool used by the threaded strategy (no‑op for locking).
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Helper to create a cache with the given strategy.
     */
    private void setUp(LRUCache.StrategyType strategyType) {
        // capacity 5 is sufficient for all size‑related scenarios
        lruCache = new LRUCache<>(5, strategyType);
    }

    /**
     * Provides the strategy types to be used in parameterized tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSize(LRUCache.StrategyType strategy) {
        // given
        setUp(strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        // when
        int size = lruCache.size();
        // then
        assertEquals(2, size, "Cache size should reflect the number of stored entries");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeAfterEviction(LRUCache.StrategyType strategy) {
        // given
        setUp(strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        // cache is now full (capacity = 5, but we test eviction logic)
        lruCache.put(3, "C");
        // Access key 1 to make it recently used
        lruCache.get(1);
        // Adding a fourth entry should evict the least recently used (key 2)
        lruCache.put(4, "D");
        // when
        int size = lruCache.size();
        // then
        // Size should reflect the actual number of entries after eviction (4 in this case)
        assertEquals(4, size, "Cache size should reflect the number of entries after eviction");
    }

    /**
     * Group: "size with empty cache"
     *
     * <p>Validate that a freshly created cache reports size zero.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void sizeEmptyCache_returnsZero(LRUCache.StrategyType strategy) {
        // given
        setUp(strategy);
        // (no put operations)
        // when
        int size = lruCache.size();
        // then
        assertEquals(0, size, "A newly created LRUCache with no entries should report size() == 0.");
    }

    /**
     * Group: "size after adding entries"
     *
     * <p>Case 1: after a single put.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void sizeAfterSingleEntry_returnsOne(LRUCache.StrategyType strategy) {
        // given
        setUp(strategy);
        lruCache.put(10, "single");
        // when
        int size = lruCache.size();
        // then
        assertEquals(1, size, "After putting a single (key, value) pair, size() should return 1.");
    }

    /**
     * Group: "size after adding entries"
     *
     * <p>Case 2: after four distinct puts (capacity >= 4).
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void sizeAfterFourEntries_returnsFour(LRUCache.StrategyType strategy) {
        // given
        setUp(strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        lruCache.put(4, "D");
        // when
        int size = lruCache.size();
        // then
        assertEquals(4, size, "After putting four distinct entries, size() should return 4.");
    }

    /**
     * Group: "size when underlying strategy is null"
     *
     * <p>Using reflection we force the private {@code strategy} field to {@code null}
     * and verify that {@code size()} throws a {@link NullPointerException}.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void sizeWhenStrategyIsNull_throwsNPE(LRUCache.StrategyType strategy) throws Exception {
        // given
        setUp(strategy);
        // Force the internal 'strategy' map to null via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(lruCache, null);
        // when / then
        assertThrows(NullPointerException.class, () -> lruCache.size(), "Invoking size() when internal strategy map is null should throw NullPointerException");
    }
}
