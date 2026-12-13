package com.cedarsoftware.util;

import java.util.Arrays;
import java.util.Collection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LRUCache_size_Test {

    private LRUCache<Integer, String> cache;

    private static final int DEFAULT_CAPACITY = 10;

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test to avoid cross‑test leakage.
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Returns the two supported strategy types for parameterised tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Creates a fresh cache with the given strategy and a small capacity.
     */
//     private void setUpCache(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(capacity, strategy);
//     }

    /**
     * Replaces the private final {@code strategy} field with the supplied map.
     */
    private void injectStrategy(Map<Integer, String> newStrategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        // Remove the {@code final} modifier (required for Java 12+ as well)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~Modifier.FINAL);
        f.set(cache, newStrategy);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void sizeReflectsNumberOfEntries(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        assertEquals(0, cache.size(), "Newly created cache must be empty");
        cache.put(1, "A");
        assertEquals(1, cache.size(), "Cache should contain one entry");
        cache.put(2, "B");
        cache.put(3, "C");
        assertEquals(3, cache.size(), "Cache should contain three entries");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void sizeDecreasesAfterRemoval(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        assertEquals(3, cache.size());
        cache.remove(2);
        assertEquals(2, cache.size(), "Size must decrease after a removal");
        // Removing a non‑existent key must not change the size.
        cache.remove(99);
        assertEquals(2, cache.size(), "Size must stay unchanged when removing absent key");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void sizeBecomesZeroAfterClear(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        assertFalse(cache.isEmpty());
        assertEquals(2, cache.size());
        cache.clear();
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
        assertEquals(0, cache.size(), "Size must be zero after clear()");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void sizeHandlesNullKeyAndValue(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(null, null);
        cache.put(1, null);
        // overwrites previous null‑key entry
        cache.put(null, "value");
        // After the overwrites we expect exactly two distinct keys.
        assertEquals(2, cache.size(), "Size must count distinct keys, even with nulls");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void sizeReflectsEvictionWhenCapacityExceeded(LRUCache.StrategyType strategy) {
        // Use a capacity of 2 to force eviction quickly.
        cache = new LRUCache<>(2, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        assertEquals(2, cache.size());
        // Adding a third entry should evict the least‑recently‑used one.
        cache.put(3, "C");
        // For the threaded strategy eviction happens asynchronously,
        // so we wait a short amount of time for it to settle.
        if (strategy == LRUCache.StrategyType.THREADED) {
            try {
                // give the cleanup thread a chance
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        }
        assertEquals(2, cache.size(), "Size must stay equal to the configured capacity after eviction");
        assertTrue(cache.containsKey(3), "Most recent entry must be present");
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void sizeBasicBehaviorWithPlainHashMap(LRUCache.StrategyType ignored) throws Exception {
//         // any strategy works – we replace it
//         setUpCache(LRUCache.StrategyType.LOCKING, 10);
//         // empty map
//         injectStrategy(new HashMap<>());
//         assertEquals(0, cache.size(), "Empty underlying map must report size 0");
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         assertEquals(3, cache.size(), "Three distinct entries must be counted");
//         cache.clear();
//         assertEquals(0, cache.size(), "After clear() size must be 0");
//         cache.put(10, "X");
//         cache.put(20, "Y");
//         cache.put(30, "Z");
//         cache.remove(20);
//         assertEquals(2, cache.size(), "Removal of an existing key reduces size by one");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void sizeDoesNotIncreaseOnDuplicateKey(LRUCache.StrategyType strategy) {
//         setUpCache(strategy, 5);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         assertEquals(2, cache.size());
//         // Duplicate key – value is replaced, size stays 2
//         cache.put(1, "A2");
//         assertEquals(2, cache.size(), "Replacing an existing key must not change size");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void sizeReflectsPutAllWithOverlappingKeys(LRUCache.StrategyType strategy) {
//         setUpCache(strategy, 10);
//         Map<Integer, String> first = new HashMap<>();
//         first.put(1, "a");
//         first.put(2, "b");
//         first.put(3, "c");
//         cache.putAll(first);
//         assertEquals(3, cache.size());
//         Map<Integer, String> second = new HashMap<>();
//         // overwrites existing key
//         second.put(3, "c2");
//         second.put(4, "d");
//         second.put(5, "e");
//         cache.putAll(second);
//         assertEquals(5, cache.size(), "putAll should add new keys and overwrite existing ones");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void sizeUnchangedWhenRemovingAbsentKey(LRUCache.StrategyType strategy) {
//         setUpCache(strategy, 5);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         assertEquals(2, cache.size());
//         // key not present
//         cache.remove(99);
//         assertEquals(2, cache.size(), "Size must remain unchanged when removing a missing key");
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest
    @MethodSource("strategies")
    void sizeZeroCapacityThreadedStrategy(LRUCache.StrategyType strategy) {
        // Only the threaded strategy respects a zero capacity; the locking one will also behave the same.
        cache = new LRUCache<>(0, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // For the threaded strategy eviction is asynchronous; give it a moment.
        if (strategy == LRUCache.StrategyType.THREADED) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        }
        assertEquals(0, cache.size(), "Cache with capacity 0 must never hold entries");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest
    @MethodSource("strategies")
    void sizeLockingStrategyBelowCapacity(LRUCache.StrategyType strategy) {
        // Use a capacity larger than the number of puts.
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        assertEquals(3, cache.size(), "Size should reflect actual entries when below capacity");
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void sizeUnaffectedByGet(LRUCache.StrategyType strategy) {
//         setUpCache(strategy, 3);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         cache.put(3, "C");
//         assertEquals(3, cache.size());
//         // Access one entry
//         assertEquals("B", cache.get(2));
//         assertEquals(3, cache.size(), "Calling get() must not modify the size");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void sizeThrowsWhenStrategyIsNull(LRUCache.StrategyType strategy) throws Exception {
//         setUpCache(strategy, 3);
//         // Force the internal strategy to null via reflection.
//         injectStrategy(null);
//         assertThrows(NullPointerException.class, () -> cache.size(), "Calling size() with a null strategy should throw NPE");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void sizePropagatesExceptionFromStrategy(LRUCache.StrategyType strategy) throws Exception {
//         setUpCache(strategy, 3);
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.size()).thenThrow(new UnsupportedOperationException("size not supported"));
//         injectStrategy(mockMap);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> cache.size(), "size() must propagate exceptions thrown by the underlying strategy");
//         assertEquals("size not supported", ex.getMessage());
//     }
}