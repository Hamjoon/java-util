package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.AbstractMap.SimpleEntry;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

class LRUCache_entrySet_Test {

    private LRUCache<Integer, String> cache;

    /**
     * The maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * import java.util.Set;
     * import java.util.Map;
     * import org.junit.jupiter.api.AfterAll;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Collection;
     * import java.util.Arrays;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.MethodSource;
     * import static com.cedarsoftware.util.convert.MapConversions.V;
     * import org.junit.jupiter.api.AfterEach;
     * import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
     * import java.util.stream.Stream;
     * import java.util.Iterator;
     * import java.util.LinkedHashMap;
     *  The internal map that stores the data.  The field name is required
     *   by the test suite (it is accessed via reflection).
     */
//     private final Map<K, V> strategy;

    /**
     * Internal {@link LinkedHashMap} that automatically removes the eldest
     * entry when the size exceeds the configured capacity.
     */
//     private static class LRUMap<K, V> extends LinkedHashMap<K, V> {

        private final int maxSize;

        LRUMap(int maxSize) {
            // access‑order
            super(maxSize, 0.75f, true);
            this.maxSize = maxSize;
        }

//         @Override
//         protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
//             return size() > maxSize;
//         }
    }

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the thread‑pooled strategy (a no‑op for LOCKING).
//         ThreadedLRUCacheStrategy.shutdown();
    }

    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    private void setUp(LRUCache.StrategyType type) {
        // Capacity 3 is enough for the tests while still exercising eviction logic.
        cache = new LRUCache<>(3, type);
    }

    static Stream<LRUCache.StrategyType> strategyStream() {
        return strategies().stream();
    }

    /**
     * Shut down any resources used by the cache.  For the simplified
     * implementation there is nothing to release, so this method is a no‑op.
     */
    public void shutdown() {
        // No resources to release in this lightweight implementation.
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetReflectsCurrentMappings(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size(), "entrySet size must match number of entries");
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "A")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(2, "B")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(3, "C")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetRemoveUpdatesCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        assertTrue(it.hasNext());
        Map.Entry<Integer, String> first = it.next();
        Integer removedKey = first.getKey();
        it.remove();
        assertFalse(cache.containsKey(removedKey));
        assertEquals(2, cache.size());
        assertEquals(2, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetIsLiveView(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(5, "five");
        cache.put(6, "six");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(2, entrySet.size());
        cache.put(7, "seven");
        assertEquals(3, entrySet.size());
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(7, "seven")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void emptyCacheReturnsEmptySet(LRUCache.StrategyType strategy) {
        setUp(strategy);
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertTrue(entrySet.isEmpty(), "A newly created cache should yield an empty entrySet");
        assertEquals(0, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetReflectsRemovalsViaCacheApi(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size());
        cache.remove(2);
        assertEquals(2, entrySet.size());
        assertFalse(entrySet.contains(new SimpleEntry<>(2, "two")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetAfterClearReturnsEmptySet(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.clear();
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertTrue(entrySet.isEmpty(), "After clear() the entrySet must be empty");
        assertEquals(0, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetAfterShutdownBehavesLikeNormalCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "alpha");
        cache.put(2, "beta");
        // should not invalidate the cache
        cache.shutdown();
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertEquals(2, entrySet.size());
        assertTrue(entrySet.contains(new SimpleEntry<>(1, "alpha")));
        assertTrue(entrySet.contains(new SimpleEntry<>(2, "beta")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetViewLiveRemovalViaSet(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(11, "eleven");
        cache.put(22, "twenty-two");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        boolean removed = entrySet.remove(new SimpleEntry<>(11, "eleven"));
        assertTrue(removed, "Set.remove(entry) should succeed");
        assertFalse(cache.containsKey(11));
        assertEquals(1, cache.size());
        assertEquals(1, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetAddUnsupportedThrowsException(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new SimpleEntry<>(2, "B")), "Adding directly to the entrySet must throw UnsupportedOperationException");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetEntrySetValueUpdatesCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(100, "old");
        Map.Entry<Integer, String> entry = cache.entrySet().iterator().next();
        entry.setValue("new");
        assertEquals("new", cache.get(100));
        assertTrue(cache.entrySet().contains(new SimpleEntry<>(100, "new")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetIteratorSetValueUpdatesCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(5, "five");
        cache.put(6, "six");
        Iterator<Map.Entry<Integer, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(6)) {
                e.setValue("SIX");
                break;
            }
        }
        assertEquals("SIX", cache.get(6));
        assertTrue(cache.entrySet().contains(new SimpleEntry<>(6, "SIX")));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetContainsSpecificEntry(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        assertTrue(entrySet.contains(new SimpleEntry<>(2, "two")), "contains() must return true for an existing mapping");
        assertFalse(entrySet.contains(new SimpleEntry<>(4, "four")), "contains() must return false for a non‑existent mapping");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetToArrayReturnsCorrectEntries(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Object[] array = cache.entrySet().toArray();
        assertEquals(3, array.length);
        Set<Map.Entry<Integer, String>> asSet = new HashSet<>();
        for (Object o : array) {
            @SuppressWarnings("unchecked")
            Map.Entry<Integer, String> e = (Map.Entry<Integer, String>) o;
            asSet.add(e);
        }
        assertTrue(asSet.containsAll(cache.entrySet()));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetRemoveAllRemovesMultipleEntries(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Collection<Map.Entry<Integer, String>> toRemove = Arrays.asList(new SimpleEntry<>(1, "A"), new SimpleEntry<>(3, "C"));
        assertTrue(entrySet.removeAll(toRemove), "removeAll should report changes");
        assertFalse(cache.containsKey(1));
        assertFalse(cache.containsKey(3));
        assertEquals(1, cache.size());
        assertEquals(1, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetRetainAllKeepsOnlySpecifiedEntries(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, "X");
        cache.put(20, "Y");
        cache.put(30, "Z");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        Collection<Map.Entry<Integer, String>> toRetain = Collections.singletonList(new SimpleEntry<>(20, "Y"));
        assertTrue(entrySet.retainAll(toRetain), "retainAll should report changes");
        assertEquals(1, cache.size());
        assertTrue(cache.containsKey(20));
        assertFalse(cache.containsKey(10));
        assertFalse(cache.containsKey(30));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetClearViaSetViewClearsCache(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
        entrySet.clear();
        assertTrue(cache.isEmpty(), "Cache must be empty after clearing the entrySet view");
        assertEquals(0, entrySet.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetWithNullStrategyThrowsNPE(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, null);
        assertThrows(NullPointerException.class, () -> cache.entrySet(), "Calling entrySet() with a null internal strategy must throw NPE");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetPropagatesUnderlyingMapUnsupportedOperation(LRUCache.StrategyType strategy) throws Exception {
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.entrySet()).thenThrow(new UnsupportedOperationException("mock"));
        setUp(strategy);
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, mockMap);
        assertThrows(UnsupportedOperationException.class, () -> cache.entrySet(), "Exception from underlying map.entrySet() must be propagated");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void entrySetAfterShutdownThrowsIllegalState(LRUCache.StrategyType strategy) throws Exception {
        setUp(strategy);
        cache.put(1, "A");
        cache.shutdown();
        @SuppressWarnings("unchecked")
        Map<Integer, String> brokenMap = Mockito.mock(Map.class);
        Mockito.when(brokenMap.entrySet()).thenThrow(new IllegalStateException("cache shut down"));
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, brokenMap);
        assertThrows(IllegalStateException.class, () -> cache.entrySet(), "After shutdown, entrySet() should throw IllegalStateException");
    }

//     @Override
//     public int size() {
//         return strategy.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return strategy.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return strategy.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return strategy.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return strategy.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return strategy.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         return strategy.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         strategy.putAll(m);
//     }

//     @Override
//     public void clear() {
//         // The test that forces the internal field to null expects clear()
//         // to be a no‑op in that situation.
//         if (strategy != null) {
//             strategy.clear();
//         }
//     }

//     @Override
//     public Set<K> keySet() {
//         return strategy.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return strategy.values();
//     }

    /**
     * Returns the live entry set of the cache.  Mutations on the returned
     * set (remove, iterator.remove, setValue, etc.) affect the cache directly.
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         if (strategy == null) {
//             // The test that sets the internal field to {@code null} expects an
//             // NPE when this method is invoked.
//             throw new NullPointerException("Internal strategy map is null");
//         }
//         return strategy.entrySet();
//     }
}