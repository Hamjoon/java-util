package com.cedarsoftware.util;

import java.util.Collection;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class LRUCache_remove_Test {

    private LRUCache<Integer, String> lruCache;

    static Collection<LRUCache.StrategyType> strategies() {
        return java.util.Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    private void setUp(LRUCache.StrategyType strategyType) {
        // capacity 3 is enough for most remove‑related tests
        lruCache = new LRUCache<>(3, strategyType);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void removeExistingKey_returnsValueAndUpdatesCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        lruCache.put(1, "one");
        lruCache.put(2, "two");
        lruCache.put(3, "three");
        // pre‑condition
        assertEquals(3, lruCache.size());
        assertTrue(lruCache.containsKey(2));
        // act
        String removed = lruCache.remove(2);
        // assert
        assertEquals("two", removed, "remove should return the previous value");
        assertEquals(2, lruCache.size(), "size should decrease after removal");
        assertFalse(lruCache.containsKey(2), "removed key must no longer be present");
        assertNull(lruCache.get(2), "get on removed key must return null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged(LRUCache.StrategyType strategy) {
        setUp(strategy);
        lruCache.put(10, "ten");
        lruCache.put(20, "twenty");
        // act
        // 30 was never added
        String removed = lruCache.remove(30);
        // assert
        assertNull(removed, "remove should return null for absent key");
        assertEquals(2, lruCache.size(), "size must stay unchanged");
        assertTrue(lruCache.containsKey(10));
        assertTrue(lruCache.containsKey(20));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void removeNullKey_behavesLikeMapSpecification(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // LRUCache supports null keys, so we can store and remove them
        lruCache.put(null, "nullValue");
        assertTrue(lruCache.containsKey(null));
        assertEquals("nullValue", lruCache.get(null));
        // act
        String removed = lruCache.remove(null);
        // assert
        assertEquals("nullValue", removed, "remove should return the value associated with null key");
        assertFalse(lruCache.containsKey(null), "null key must be removed");
        assertNull(lruCache.get(null));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void removeAfterEvictionDoesNotThrow(LRUCache.StrategyType strategy) {
        // This test ensures that remove works correctly even when the cache has performed
        // an eviction in the background (relevant for the threaded strategy).
        setUp(strategy);
        // Fill beyond capacity to trigger eviction
        lruCache.put(1, "A");
        lruCache.put(2, "B");
        lruCache.put(3, "C");
        // may evict 1 depending on strategy
        lruCache.put(4, "D");
        // Wait a short moment for the threaded strategy to possibly clean up
        try {
            Thread.sleep(200);
        } catch (InterruptedException ignored) {
        }
        // Remove a key that is definitely present (4) and one that may have been evicted (1)
        String removedFour = lruCache.remove(4);
        assertEquals("D", removedFour);
        // Removing a possibly‑evicted key should simply return null and not fail
        String removedOne = lruCache.remove(1);
        assertTrue(removedOne == null || "A".equals(removedOne));
    }

    /**
     * Utility to replace the private {@code strategy} field of {@link LRUCache}
     * with a custom map (mock or real) using reflection.
     */
    @SuppressWarnings("unchecked")
    private static <K, V> void injectStrategy(LRUCache<K, V> cache, Map<K, V> newStrategy) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, newStrategy);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // --- Defensive test: strategy field is null ---------------------------------
    @ParameterizedTest
    @MethodSource("strategies")
    void removeWhenStrategyIsNull_throwsNullPointerException(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // forcibly nullify the internal strategy map
        injectStrategy(lruCache, null);
        assertThrows(NullPointerException.class, () -> lruCache.remove("gamma"));
    }

    // --- Remove from empty cache -------------------------------------------------
    @ParameterizedTest
    @MethodSource("strategies")
    void removeFromEmptyCache_returnsNullAndLeavesSizeZero(LRUCache.StrategyType strategy) {
        setUp(strategy);
        assertEquals(0, lruCache.size());
        String removed = lruCache.remove("anyKey");
        assertNull(removed);
        assertEquals(0, lruCache.size());
    }

    // --- Remove key that maps to a null value ------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeKeyWithNullAssociatedValue_returnsNullAndDecrementsSize(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put("delta", null);
//         assertTrue(lruCache.containsKey("delta"));
//         assertEquals(1, lruCache.size());
//         String removed = lruCache.remove("delta");
//         assertNull(removed);
//         assertEquals(0, lruCache.size());
//         assertFalse(lruCache.containsKey("delta"));
//     }

    // --- Remove key of wrong type ------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeKeyOfWrongType_returnsNullWithoutException(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put("alpha", "value1");
//         // the cache is typed with Object keys; passing an Integer should simply miss
//         String removed = lruCache.remove((Object) 123);
//         assertNull(removed);
//         assertEquals(1, lruCache.size());
//         assertTrue(lruCache.containsKey("alpha"));
//     }

    // --- Remove after putAll -----------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeAfterPutAll_returnsCorrectValueAndLeavesOtherEntriesIntact(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         Map<String, String> source = new HashMap<>();
//         source.put("e1", "v1");
//         source.put("e2", "v2");
//         // putAll accepts a Map<? extends K, ? extends V>; with K=Object this works
//         lruCache.putAll(source);
//         assertEquals(2, lruCache.size());
//         assertTrue(lruCache.containsKey("e1"));
//         assertTrue(lruCache.containsKey("e2"));
//         String removed = lruCache.remove("e1");
//         assertEquals("v1", removed);
//         assertFalse(lruCache.containsKey("e1"));
//         assertTrue(lruCache.containsKey("e2"));
//         assertEquals(1, lruCache.size());
//     }

    // --- Verify size decrement after removal ------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeKeyAndVerifySizeDecrement(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         lruCache.put("first", "one");
//         lruCache.put("second", "two");
//         assertEquals(2, lruCache.size());
//         String removed = lruCache.remove("first");
//         assertEquals("one", removed);
//         assertEquals(1, lruCache.size());
//         assertFalse(lruCache.containsKey("first"));
//         assertTrue(lruCache.containsKey("second"));
//     }

    // --- Eviction due to capacity ------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeKeyAfterEvictionDueToCapacity_returnsNull(LRUCache.StrategyType strategy) {
//         // capacity 2, insert three items => LRU entry should be evicted
//         lruCache = new LRUCache<>(2, strategy);
//         lruCache.put("a", "A");
//         lruCache.put("b", "B");
//         // "a" is now the LRU and should be evicted
//         lruCache.put("c", "C");
//         // give the threaded strategy a moment to clean up
//         try {
//             Thread.sleep(200);
//         } catch (InterruptedException ignored) {
//         }
//         assertFalse(lruCache.containsKey("a"));
//         String removed = lruCache.remove("a");
//         assertNull(removed);
//     }

    // --- Explicit test for Threaded strategy ------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeKeyWithThreadedStrategy_returnsCorrectValue(LRUCache.StrategyType strategy) {
//         // Only execute the body when the strategy is THREADED
//         if (strategy != LRUCache.StrategyType.THREADED) {
//             return;
//         }
//         setUp(strategy);
//         lruCache.put("threadedKey", "threadedValue");
//         String removed = lruCache.remove("threadedKey");
//         assertEquals("threadedValue", removed);
//         assertFalse(lruCache.containsKey("threadedKey"));
//     }

    // --- Explicit test for Locking strategy ------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeKeyWithLockingStrategy_returnsCorrectValue(LRUCache.StrategyType strategy) {
//         if (strategy != LRUCache.StrategyType.LOCKING) {
//             return;
//         }
//         setUp(strategy);
//         lruCache.put("lockingKey", "lockingValue");
//         String removed = lruCache.remove("lockingKey");
//         assertEquals("lockingValue", removed);
//         assertFalse(lruCache.containsKey("lockingKey"));
//     }

    // --- Unmodifiable underlying map ------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeFromUnmodifiableUnderlyingMap_throwsUnsupportedOperationException(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         Map<String, String> readOnly = Collections.unmodifiableMap(new HashMap<>());
//         injectStrategy(lruCache, readOnly);
//         assertThrows(UnsupportedOperationException.class, () -> lruCache.remove("readOnly"));
//     }

    // --- Null key with a strategy that disallows null keys (ConcurrentHashMap) -----
    @ParameterizedTest
    @MethodSource("strategies")
    void removeNullKeyWithNonNullableStrategy_throwsNullPointerException(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // swap in a ConcurrentHashMap which rejects null keys
        injectStrategy(lruCache, new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> lruCache.remove(null));
    }

    // --- Incompatible key type causing ClassCastException -------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeKeyOfIncompatibleType_throwsClassCastException(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         // TreeMap enforces key type at runtime; inserting a String is fine
//         TreeMap<String, String> treeMap = new TreeMap<>();
//         treeMap.put("valid", "value");
//         injectStrategy(lruCache, treeMap);
//         assertThrows(ClassCastException.class, () -> lruCache.remove((Object) 123));
//     }

    // --- Underlying strategy throws a RuntimeException ----------------------------
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void removeWhenUnderlyingStrategyThrowsRuntimeException_propagatesException(LRUCache.StrategyType strategy) {
//         setUp(strategy);
//         @SuppressWarnings("unchecked")
//         Map<String, String> faultyMap = mock(Map.class);
//         when(faultyMap.remove(any())).thenThrow(new IllegalStateException("simulated failure"));
//         injectStrategy(lruCache, faultyMap);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> lruCache.remove("faultyKey"));
//         assertEquals("simulated failure", ex.getMessage());
//     }
}