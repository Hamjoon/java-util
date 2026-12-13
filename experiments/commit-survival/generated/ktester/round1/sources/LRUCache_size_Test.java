package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_size_Test {

    private LRUCache<Integer, String> lruCache;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean reference before each test.
        lruCache = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache if it was created, helping the threaded strategy
        // to shut down its internal executor promptly.
        if (lruCache != null) {
            lruCache.clear();
            lruCache.shutdown();
        }
        lruCache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared executor used by the threaded strategy.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provide the two supported strategy types for the parameterized tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Replaces the private {@code strategy} field of the given {@link LRUCache}
     * instance with the supplied map. The field is final, but reflection can
     * still modify it for testing purposes.
     */
    private static void injectStrategy(LRUCache<?, ?> cache, Map<?, ?> newStrategy) throws Exception {
        Field field = LRUCache.class.getDeclaredField("strategy");
        field.setAccessible(true);
        field.set(cache, newStrategy);
    }

    /**
     * Utility to set the {@code strategy} field to a specific value (including {@code null}).
     */
    private static void setStrategyField(LRUCache<?, ?> cache, Map<?, ?> value) throws Exception {
        injectStrategy(cache, value);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeAfterPuts(LRUCache.StrategyType strategy) {
        // given
        lruCache = new LRUCache<>(3, strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        // when
        int size = lruCache.size();
        // then
        assertEquals(2, size, "Cache size should reflect the number of entries added");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeAfterRemove(LRUCache.StrategyType strategy) {
        // given
        lruCache = new LRUCache<>(3, strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        // when
        lruCache.remove(2);
        int size = lruCache.size();
        // then
        assertEquals(2, size, "Cache size should decrease after a removal");
        assertNull(lruCache.get(2), "Removed key should no longer be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeAfterClear(LRUCache.StrategyType strategy) {
        // given
        lruCache = new LRUCache<>(3, strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        // when
        lruCache.clear();
        int size = lruCache.size();
        // then
        assertEquals(0, size, "Cache size should be zero after clear");
        assertTrue(lruCache.isEmpty(), "Cache should report empty after clear");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeWhenEmpty(LRUCache.StrategyType strategy) {
        // given
        lruCache = new LRUCache<>(3, strategy);
        // when / then
        assertEquals(0, lruCache.size(), "Newly created cache should have size zero");
        assertTrue(lruCache.isEmpty(), "Newly created cache should be empty");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeWithPrepopulatedStrategy(LRUCache.StrategyType strategy) throws Exception {
        // given – a map already containing five entries
        Map<Integer, String> prepopulated = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            prepopulated.put(i, "V" + i);
        }
        lruCache = new LRUCache<>(10, strategy);
        injectStrategy(lruCache, prepopulated);
        // when
        int size = lruCache.size();
        // then
        assertEquals(5, size, "Size should reflect the pre‑populated underlying map");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeDuplicateKeyDoesNotIncrease(LRUCache.StrategyType strategy) {
        // given
        lruCache = new LRUCache<>(5, strategy);
        // size = 1
        lruCache.put(1, "A");
        // same key, value replaced
        lruCache.put(1, "B");
        // when
        int sizeAfterDuplicate = lruCache.size();
        // add a distinct key
        lruCache.put(2, "C");
        // then
        assertEquals(1, sizeAfterDuplicate, "Putting the same key again must not increase size");
        assertEquals(2, lruCache.size(), "Adding a second distinct key should increase size to 2");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizePutAllMixedKeys(LRUCache.StrategyType strategy) {
        // given – cache already contains three entries
        lruCache = new LRUCache<>(10, strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        // map for putAll: two existing keys (2,3) and two new keys (4,5)
        Map<Integer, String> extra = new HashMap<>();
        // existing key, value will be overwritten
        extra.put(2, "B2");
        // existing key, value will be overwritten
        extra.put(3, "C3");
        extra.put(4, "D");
        extra.put(5, "E");
        // when
        lruCache.putAll(extra);
        int size = lruCache.size();
        // then
        assertEquals(5, size, "Only new keys should increase the size");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeAfterThreadedEviction(LRUCache.StrategyType strategy) throws Exception {
        // This scenario only makes sense for the threaded strategy.
        if (strategy != LRUCache.StrategyType.THREADED) {
            return;
        }
        // given – capacity 2, three distinct puts
        lruCache = new LRUCache<>(2, strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        // triggers eviction of the least‑recently‑used entry
        lruCache.put(3, "C");
        // when – give the cleanup thread a moment to run
        TimeUnit.MILLISECONDS.sleep(200);
        int size = lruCache.size();
        // then
        assertEquals(2, size, "Size must respect the configured capacity after eviction");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeRemoveNonExistingKey(LRUCache.StrategyType strategy) {
        // given
        lruCache = new LRUCache<>(5, strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        // when
        // key not present
        lruCache.remove(99);
        int size = lruCache.size();
        // then
        assertEquals(3, size, "Removing a missing key must not affect the size");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeAfterValuesClear(LRUCache.StrategyType strategy) {
        // given
        lruCache = new LRUCache<>(5, strategy);
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        // when
        lruCache.values().clear();
        int size = lruCache.size();
        // then
        assertEquals(0, size, "Clearing the collection view must clear the underlying map");
        assertTrue(lruCache.isEmpty(), "Cache should be empty after values().clear()");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeAfterEntrySetRemoveIf(LRUCache.StrategyType strategy) {
        // given
        lruCache = new LRUCache<>(5, strategy);
        lruCache.put(1, "a1");
        lruCache.put(2, "a2");
        lruCache.put(3, "b1");
        // when – remove entries whose keys start with "a"
        lruCache.entrySet().removeIf(e -> e.getKey() == 1 || e.getKey() == 2);
        int size = lruCache.size();
        // then
        assertEquals(1, size, "Only the non‑matching entry should remain");
        assertTrue(lruCache.containsKey(3), "Key 3 must still be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeWhenStrategyIsNull(LRUCache.StrategyType strategy) throws Exception {
        // given
        lruCache = new LRUCache<>(5, strategy);
        // Force the private 'strategy' field to null via reflection
        setStrategyField(lruCache, null);
        // when / then
        assertThrows(NullPointerException.class, () -> lruCache.size(), "Calling size() with a null strategy should throw NPE");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeWhenStrategyThrowsUnsupportedOperation(LRUCache.StrategyType strategy) throws Exception {
        // given – a mock map that throws UnsupportedOperationException on size()
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.size()).thenThrow(new UnsupportedOperationException("size not supported"));
        lruCache = new LRUCache<>(5, strategy);
        injectStrategy(lruCache, mockMap);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> lruCache.size(), "LRUCache.size() must propagate UnsupportedOperationException from the strategy");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeWhenStrategyThrowsRuntimeException(LRUCache.StrategyType strategy) throws Exception {
        // given – a mock map that throws a generic RuntimeException on size()
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.size()).thenThrow(new RuntimeException("boom"));
        lruCache = new LRUCache<>(5, strategy);
        injectStrategy(lruCache, mockMap);
        // when / then
        assertThrows(RuntimeException.class, () -> lruCache.size(), "LRUCache.size() must let unchecked exceptions propagate");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testSizeAfterShutdownPropagatesIllegalState(LRUCache.StrategyType strategy) throws Exception {
        // given – a mock map that throws IllegalStateException when size() is called
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = mock(Map.class);
        when(mockMap.size()).thenThrow(new IllegalStateException("cache shut down"));
        lruCache = new LRUCache<>(5, strategy);
        injectStrategy(lruCache, mockMap);
        // simulate shutdown (the real shutdown does not affect the mock)
        lruCache.shutdown();
        // when / then
        assertThrows(IllegalStateException.class, () -> lruCache.size(), "After shutdown, size() should propagate IllegalStateException from the strategy");
    }
}
