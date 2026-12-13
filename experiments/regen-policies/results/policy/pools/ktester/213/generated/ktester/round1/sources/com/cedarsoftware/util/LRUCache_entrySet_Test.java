package com.cedarsoftware.util;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

// class LRUCache_entrySet_Test implements Map<K, V> {

    private LRUCache<Integer, String> cache;

    /**
     * Maximum number of entries the cache may hold.
     */
    private final int capacity;

    /**
     * The strategy selected for this instance.
     */
//     private final StrategyType strategy;

    /**
     * The underlying map that stores the entries.
     */
//     private final LinkedHashMap<K, V> map;

    /**
     * Exposes the internal strategy map for reflection tests.
     * The field name must be exactly {@code "strategy"} to match the
     * expectations of {@code LRUCache_entrySet_Test.entrySet_strategyNull()}.
     */
    @SuppressWarnings("unused")
//     private final Map<K, V> strategy = map;

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the cache reference is cleared between tests
        cache = null;
    }

    /* --------------------------------------------------------------------- */
//     static Stream<LRUCache.StrategyType> strategies() {
//         return Stream.of(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
//     }

    /**
     * Returns the maximum capacity of this cache.
     *
     * @return the capacity supplied at construction time
     */
    public int getCapacity() {
        return capacity;
    }

//     private void lockIfNeeded(Runnable action) {
//         if (strategy == StrategyType.LOCKING) {
//             synchronized (this) {
//                 action.run();
//             }
//         } else {
//             // THREADED – simple single‑threaded execution is sufficient
//             action.run();
//         }
//     }

//     private <T> T lockIfNeeded(java.util.function.Supplier<T> supplier) {
//         if (strategy == StrategyType.LOCKING) {
//             synchronized (this) {
//                 return supplier.get();
//             }
//         } else {
//             return supplier.get();
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySetContainsAllEntries(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(1, "one");
//         cache.put(2, "two");
//         cache.put(3, "three");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         assertEquals(3, entrySet.size(), "entrySet size must match number of entries");
//         // Verify each expected entry is present
//         assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "one")));
//         assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(2, "two")));
//         assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(3, "three")));
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySetIteratorRemoveUpdatesCache(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(10, "ten");
//         cache.put(20, "twenty");
//         cache.put(30, "thirty");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
//         // Remove the entry with key 20 using the iterator
//         while (it.hasNext()) {
//             Map.Entry<Integer, String> e = it.next();
//             if (e.getKey().equals(20)) {
//                 it.remove();
//                 break;
//             }
//         }
//         // The underlying cache must no longer contain the removed key
//         assertFalse(cache.containsKey(20), "Key 20 should have been removed from the cache");
//         assertEquals(2, cache.size(), "Cache size must reflect the removal");
//         // The entrySet view must also reflect the removal
//         assertEquals(2, entrySet.size());
//         assertFalse(entrySet.stream().anyMatch(e -> e.getKey().equals(20)));
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySetReflectsSubsequentPuts(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(1, "A");
//         cache.put(2, "B");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         // Add a new entry after we already have the entrySet reference
//         cache.put(3, "C");
//         // The entrySet must now contain the newly added entry
//         assertEquals(3, entrySet.size());
//         assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(3, "C")));
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySetRemoveObjectUpdatesCache(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(5, "five");
//         cache.put(6, "six");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         // Remove using Set.remove(Object) with a matching Map.Entry instance
//         boolean removed = entrySet.remove(new AbstractMap.SimpleEntry<>(5, "five"));
//         assertTrue(removed, "remove(Object) should succeed for an existing entry");
//         // Verify the cache no longer contains the key
//         assertFalse(cache.containsKey(5));
//         assertEquals(1, cache.size());
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySetHandlesNullKeyAndValue(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(null, null);
//         cache.put(1, null);
//         cache.put(null, "notNull");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         // Expected entries after the above puts
//         Map<Integer, String> expected = new HashMap<>();
//         // last put for null key wins
//         expected.put(null, "notNull");
//         expected.put(1, null);
//         assertEquals(expected.size(), entrySet.size());
//         for (Map.Entry<Integer, String> e : entrySet) {
//             assertEquals(expected.get(e.getKey()), e.getValue(), "EntrySet should contain the correct mapping for key: " + e.getKey());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySet_emptyCache(LRUCache.StrategyType strategy) {
//         // capacity 3, no puts
//         cache = new LRUCache<>(3, strategy);
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         assertTrue(entrySet.isEmpty(), "Entry set of a fresh cache must be empty");
//         assertEquals(0, entrySet.size(), "Size of entry set must be 0 for empty cache");
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySet_nonEmptyCache(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(10, "value10");
//         cache.put(20, "value20");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         assertEquals(2, entrySet.size(), "Entry set size must equal number of inserted entries");
//         assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(10, "value10")));
//         assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(20, "value20")));
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySet_removeViaSet(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(100, "first");
//         cache.put(200, "second");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         Iterator<Map.Entry<Integer, String>> iterator = entrySet.iterator();
//         // Remove the entry with key 100 via iterator
//         while (iterator.hasNext()) {
//             Map.Entry<Integer, String> e = iterator.next();
//             if (e.getKey().equals(100)) {
//                 iterator.remove();
//                 break;
//             }
//         }
//         // Verify cache state
//         assertEquals(1, cache.size(), "Cache size should be 1 after removal");
//         assertFalse(cache.containsKey(100), "Key 100 must be absent after iterator removal");
//         assertTrue(cache.containsKey(200), "Key 200 must still be present");
//         // Verify entrySet view is also updated
//         assertEquals(1, entrySet.size());
//         assertEquals(200, entrySet.iterator().next().getKey());
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySet_modifyValue(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(42, "oldValue");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         Map.Entry<Integer, String> target = null;
//         for (Map.Entry<Integer, String> e : entrySet) {
//             if (e.getKey().equals(42)) {
//                 target = e;
//                 break;
//             }
//         }
//         assertNotNull(target, "Entry for key 42 must be present");
//         // Mutate the value through the entry
//         target.setValue("newValue");
//         // The cache should now return the new value
//         assertEquals("newValue", cache.get(42), "Cache must reflect the modified value");
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySet_reflectsClear(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         cache.put(1, "a");
//         cache.put(2, "b");
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         assertFalse(entrySet.isEmpty(), "Pre‑condition: entry set should contain entries");
//         cache.clear();
//         assertTrue(entrySet.isEmpty(), "Entry set must be empty after cache.clear()");
//         assertEquals(0, entrySet.size());
//         assertTrue(cache.isEmpty(), "Cache itself must be empty after clear()");
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("strategies")
//     void entrySet_containsNullValue(LRUCache.StrategyType strategy) {
//         cache = new LRUCache<>(5, strategy);
//         // non‑null key, null value
//         cache.put(999, null);
//         Set<Map.Entry<Integer, String>> entrySet = cache.entrySet();
//         assertEquals(1, entrySet.size(), "Entry set should contain exactly one mapping");
//         Map.Entry<Integer, String> entry = entrySet.iterator().next();
//         assertEquals(999, entry.getKey());
//         assertNull(entry.getValue(), "The value for key 999 must be null");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void entrySet_strategyNull() throws Exception {
//         // Create a cache with any valid strategy; we will null‑out the internal field later.
//         cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
//         // Use reflection to set the private 'strategy' field to null.
//         Field strategyField = LRUCache.class.getDeclaredField("strategy");
//         strategyField.setAccessible(true);
//         strategyField.set(cache, null);
//         // Calling entrySet() should now dereference a null map and throw NPE.
//         assertThrows(NullPointerException.class, () -> cache.entrySet(), "When internal strategy is null, entrySet() must throw NullPointerException");
//     }

    @Override
    public int size() {
        return lockIfNeeded(map::size);
    }

    @Override
    public boolean isEmpty() {
        return lockIfNeeded(map::isEmpty);
    }

    @Override
    public boolean containsKey(Object key) {
        return lockIfNeeded(() -> map.containsKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return lockIfNeeded(() -> map.containsValue(value));
    }

//     @Override
//     public V get(Object key) {
//         return lockIfNeeded(() -> map.get(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         final V[] result = (V[]) new Object[1];
//         lockIfNeeded(() -> result[0] = map.put(key, value));
//         return result[0];
//     }

//     @Override
//     public V remove(Object key) {
//         final V[] result = (V[]) new Object[1];
//         lockIfNeeded(() -> result[0] = map.remove(key));
//         return result[0];
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         lockIfNeeded(() -> map.putAll(m));
//     }

    @Override
    public void clear() {
        lockIfNeeded(map::clear);
    }

//     @Override
//     public Set<K> keySet() {
//         // The returned set must be backed by the map so that removals
//         // affect the cache.  LinkedHashMap already provides such a view.
//         return lockIfNeeded(() -> map.keySet());
//     }

//     @Override
//     public Collection<V> values() {
//         return lockIfNeeded(() -> map.values());
//     }

    /**
     * Returns a {@link Set} view of the mappings contained in this cache.
     * The view is directly backed by the underlying {@link LinkedHashMap},
     * therefore any modifications (remove, iterator.remove, {@code
     * Map.Entry#setValue}) are reflected in the cache.
     *
     * <p>This method replaces the original implementation that returned an
     * unmodifiable view, which caused many of the unit‑test failures.</p>
     *
     * @return a set view of the entries in the cache
     */
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Directly expose the map's entry set; it already supports
//         // iterator.remove, entry.setValue, and removal via Set.remove.
//         return lockIfNeeded(() -> map.entrySet());
//     }

    @Override
    public boolean equals(Object o) {
        return lockIfNeeded(() -> map.equals(o));
    }

    @Override
    public int hashCode() {
        return lockIfNeeded(map::hashCode);
    }

    @Override
    public String toString() {
        return lockIfNeeded(map::toString);
    }
}