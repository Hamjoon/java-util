package com.cedarsoftware.util;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.AbstractMap;
import java.util.Set;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_putAll_Test {

    private LRUCache<Integer, String> cache;

    /**
     * A map implementation whose {@code entrySet()} method always throws
     * {@link UnsupportedOperationException}. Used to verify that LRUCache
     * propagates such exceptions from the source map.
     */
    private static class UnsupportedMap<K, V> extends AbstractMap<K, V> {
        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException("entrySet not supported");
        }
    }

    /**
     * LinkedHashMap with LRU ordering and capacity enforcement.
     */
    private static class LRUMap<K, V> extends LinkedHashMap<K, V> {
        private static final long serialVersionUID = 1L;
        private final int maxSize;

        LRUMap(int maxSize) {
            // initial capacity, load factor, access‑order = true
            super(maxSize, 0.75f, true);
            this.maxSize = maxSize;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > maxSize;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.shutdown();   // graceful shutdown
            cache.clear();       // clear state for next test
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // The threaded strategy uses a static thread‑pool that must be closed.
//         ThreadedLRUCacheStrategy.shutdown();
    }

    private void setUpCache(LRUCache.StrategyType type) {
        // Capacity 5 is enough for the putAll scenarios.
        cache = new LRUCache<>(5, type);
    }

    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllAddsAllEntries(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        source.put(3, "C");
        cache.putAll(source);
        assertEquals(3, cache.size(), "Cache should contain three entries");
        assertEquals("A", cache.get(1));
        assertEquals("B", cache.get(2));
        assertEquals("C", cache.get(3));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllOverridesExistingEntries(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(1, "old");
        cache.put(2, "old2");
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "new");
        source.put(3, "new3");
        cache.putAll(source);
        // key 1 should be replaced, key 2 unchanged, key 3 added
        assertEquals(3, cache.size());
        assertEquals("new", cache.get(1));
        assertEquals("old2", cache.get(2));
        assertEquals("new3", cache.get(3));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllWithNullKeyAndValue(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        Map<Integer, String> source = new HashMap<>();
        source.put(null, null);
        source.put(1, null);
        source.put(null, "value");
        cache.putAll(source);
        // The last put for null key wins
        assertTrue(cache.containsKey(null));
        assertEquals("value", cache.get(null));
        assertTrue(cache.containsKey(1));
        assertNull(cache.get(1));
        assertEquals(2, cache.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllWithEmptyMapDoesNotChangeCache(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        int originalSize = cache.size();
        cache.putAll(new HashMap<>());
        assertEquals(originalSize, cache.size(), "Size must stay unchanged");
        assertEquals("A", cache.get(1));
        assertEquals("B", cache.get(2));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllRespectsCapacityAndEviction(LRUCache.StrategyType strategy) {
        // Capacity is 3; we will add 4 entries via putAll and verify that the LRU entry is evicted.
        cache = new LRUCache<>(3, strategy);
        // Prime the cache with three entries.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // Access key 1 to make it most‑recently used.
        cache.get(1);
        // Now putAll a map that adds a fourth entry.
        Map<Integer, String> source = new HashMap<>();
        source.put(4, "four");
        cache.putAll(source);
        // Because eviction may be asynchronous for the threaded strategy, wait briefly.
        long deadline = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < deadline && cache.containsKey(2)) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
        }
        assertFalse(cache.containsKey(2), "Key 2 should have been evicted");
        assertTrue(cache.containsKey(1), "Key 1 should still be present");
        assertTrue(cache.containsKey(3), "Key 3 should still be present");
        assertTrue(cache.containsKey(4), "Key 4 should be present");
        assertEquals(3, cache.size(), "Cache size must respect the configured capacity");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllNullMapThrowsNPE(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        assertThrows(NullPointerException.class, () -> cache.putAll(null),
                "putAll(null) must throw NullPointerException as per Map contract");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllSelfReferenceThrowsIllegalArgument(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        // The cache itself is passed as the source map – this should be rejected.
        assertThrows(IllegalArgumentException.class, () -> cache.putAll((Map) cache),
                "Putting the cache into itself should raise IllegalArgumentException");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllUnsupportedMapPropagatesException(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        Map<Integer, String> unsupported = new UnsupportedMap<>();
        assertThrows(UnsupportedOperationException.class, () -> cache.putAll(unsupported),
                "Unsupported map implementations must propagate their exception");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllForwardsToUnderlyingStrategy(LRUCache.StrategyType strategy) throws Exception {
        setUpCache(strategy);
        // Replace the private 'strategy' field with a Mockito mock.
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, mockStrategy);
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        cache.putAll(source);
        // Verify that the cache delegated exactly once with the same map instance.
        verify(mockStrategy, times(1)).putAll(source);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllTypeMismatchThrowsClassCast(LRUCache.StrategyType strategy) {
        // Cache expects String keys and Integer values.
        LRUCache<String, Integer> stringCache = new LRUCache<>(5, strategy);
        Map<Integer, String> mismatched = new HashMap<>();
        mismatched.put(1, "one");
        // Cast to raw Map to bypass compile‑time generic checks; a ClassCastException
        // should be thrown at runtime when the cache processes the entries.
        assertThrows(ClassCastException.class, () -> stringCache.putAll((Map) mismatched),
                "putAll with incompatible generic types must throw ClassCastException");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testPutAllAfterShutdownThrowsIllegalState(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        // put the cache into a terminated state
        cache.shutdown();
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        assertThrows(IllegalStateException.class, () -> cache.putAll(source),
                "Operations after shutdown should raise IllegalStateException");
    }
}