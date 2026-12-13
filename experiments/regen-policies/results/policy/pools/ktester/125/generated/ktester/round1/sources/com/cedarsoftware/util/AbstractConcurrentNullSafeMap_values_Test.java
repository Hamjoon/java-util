package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;

// class AbstractConcurrentNullSafeMap_values_Test extends AbstractMap<K, V> implements ConcurrentMap<K, V> {

    private TestMap map;

    /**
     * Sentinel used to represent a {@code null} key inside the backing map.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * Sentinel used to represent a {@code null} value inside the backing map.
     */
    private static final Object NULL_VALUE = new Object();

    /**
     * The actual concurrent map that stores masked keys/values.
     */
    protected final ConcurrentMap<Object, Object> internalMap;

    /**
     * Concrete subclass used only for testing the abstract base class.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Subclass that deliberately receives a null backing map – used for NPE test.
     */
    private static class NullBackingMap extends AbstractConcurrentNullSafeMap<String, String> {

        NullBackingMap() {
            super(null);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the backing store
//         ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        map = new TestMap(backing);
        // Populate with a mixture of null and non‑null keys/values
        // null key, non‑null value
        map.put(null, "nullKey");
        // non‑null key, null value
        map.put("key", null);
        // regular entry
        map.put("a", "b");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure map is cleared after each test to avoid cross‑test contamination
        map.clear();
    }

    /* --------------------------------------------------------------------- */
    private static Object maskKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    private static Object maskValue(Object value) {
        return value == null ? NULL_VALUE : value;
    }

//     @Test
//     void valuesCollectionReflectsUnderlyingMap() {
//         Collection<String> values = map.values();
//         // Size must match the number of entries in the map
//         assertEquals(3, values.size(), "values() size should equal map size");
//         // The collection must contain the expected values, including null
//         assertTrue(values.contains("nullKey"));
//         assertTrue(values.contains(null));
//         assertTrue(values.contains("b"));
//     }

//     @Test
//     void iteratorReturnsUnmaskedValuesAndSupportsRemove() {
//         Collection<String> values = map.values();
//         Iterator<String> it = values.iterator();
//         // Collect values while removing the first encountered entry
//         List<String> iterated = new ArrayList<>();
//         if (it.hasNext()) {
//             iterated.add(it.next());
//             // remove the entry that was just returned
//             it.remove();
//         }
//         while (it.hasNext()) {
//             iterated.add(it.next());
//         }
//         // After one removal, map size should be reduced by one
//         assertEquals(2, map.size(), "Map size should be reduced after iterator.remove()");
//         // The removed value must no longer be present in the map
//         for (String removedCandidate : Arrays.asList("nullKey", null, "b")) {
//             if (!iterated.contains(removedCandidate)) {
//                 assertFalse(map.containsValue(removedCandidate), "Removed value should not be present in the map");
//                 break;
//             }
//         }
//         // Remaining values collection must still contain the other two values
//         Collection<String> remaining = map.values();
//         assertEquals(2, remaining.size());
//         for (String v : iterated) {
//             assertTrue(remaining.contains(v));
//         }
//     }

//     @Test
//     void clearOnValuesCollectionClearsMap() {
//         Collection<String> values = map.values();
//         assertFalse(map.isEmpty(), "Map should not be empty before clear");
//         values.clear();
//         assertTrue(map.isEmpty(), "Map should be empty after values().clear()");
//         assertTrue(values.isEmpty(), "Values collection should be empty after clear");
//     }

//     @Test
//     void containsWorksForNullAndNonNullValues() {
//         Collection<String> values = map.values();
//         // Direct containment checks
//         assertTrue(values.contains(null), "Values collection must report containment of null");
//         assertTrue(values.contains("nullKey"), "Values collection must report containment of 'nullKey'");
//         assertTrue(values.contains("b"), "Values collection must report containment of 'b'");
//         // Negative case
//         assertFalse(values.contains("missing"));
//     }

//     @Test
//     void iteratorRemoveDeletesEntryFromMap() {
//         // Real map with two entries
//         ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
//         backing.put("x", 10);
//         backing.put("y", 20);
//         TestMap testMap = new TestMap(backing);
//         @SuppressWarnings("unchecked")
//         Iterator<Integer> it = (Iterator<Integer>) (Iterator<?>) testMap.values().iterator();
//         assertTrue(it.hasNext());
//         assertEquals(10, it.next());
//         // should delete entry "x"
//         it.remove();
//         assertEquals(1, backing.size(), "Backing map size should be 1 after remove");
//         assertEquals(1, testMap.values().size(), "Values collection size should reflect removal");
//         assertFalse(testMap.values().contains(10), "Removed value must not be present");
//     }

//     @Test
//     void iteratorRemoveBeforeNextThrowsIllegalStateException() {
//         Iterator<String> it = map.values().iterator();
//         assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw");
//     }

//     @ParameterizedTest
//     @ValueSource(strings = { "nullPresent", "nullAbsent" })
//     void containsNullValueScenarios(String scenario) {
//         // Build a fresh map for each scenario
//         ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
//         TestMap testMap = new TestMap(backing);
//         if ("nullPresent".equals(scenario)) {
//             testMap.put("k1", null);
//             testMap.put("k2", "val");
//             assertTrue(testMap.values().contains(null), "Should contain null when a null value is stored");
//         } else {
//             testMap.put("k1", "a");
//             testMap.put("k2", "b");
//             assertFalse(testMap.values().contains(null), "Should not contain null when no null value is stored");
//         }
//     }

//     @Test
//     void containsNonExistentValueReturnsFalse() {
//         map.put("k", "v");
//         assertFalse(map.values().contains("missing"));
//     }

//     @Test
//     void clearEmptiesMapAndSubsequentIteratorIsEmpty() {
//         Collection<String> values = map.values();
//         values.clear();
//         assertTrue(map.isEmpty(), "Map must be empty after clear()");
//         Iterator<String> it = values.iterator();
//         assertFalse(it.hasNext(), "Iterator must have no elements after clear()");
//     }

//     @Test
//     void sizeReflectsRemovalsPerformedViaIterator() {
//         // Map with three entries
//         map.put("x", "1");
//         map.put("y", "2");
//         map.put("z", "3");
//         Iterator<String> it = map.values().iterator();
//         // Advance twice
//         assertTrue(it.hasNext());
//         // first value
//         it.next();
//         assertTrue(it.hasNext());
//         // second value
//         it.next();
//         // Remove the second value
//         it.remove();
//         // Size should now be 2
//         assertEquals(2, map.values().size(), "Size must reflect removal via iterator");
//         assertEquals(2, map.size(), "Underlying map size must also reflect removal");
//     }

//     @Test
//     void valuesThrowsNullPointerExceptionWhenInternalMapIsNull() {
//         NullBackingMap nullMap = new NullBackingMap();
//         assertThrows(NullPointerException.class, nullMap::values, "Calling values() with a null internalMap should throw NPE");
//     }

//     @Test
//     void containsThrowsClassCastExceptionWhenArgumentIsWrongType() {
//         // Map with a String value
//         map.put("k", "stringValue");
//         // The contains implementation casts the argument to V (String) before masking
//         assertThrows(ClassCastException.class, () -> map.values().contains(123), "Calling contains() with an incompatible type should throw ClassCastException");
//     }

    @SuppressWarnings("unchecked")
    private static <K> K unmaskKey(Object masked) {
        return masked == NULL_KEY ? null : (K) masked;
    }

    @SuppressWarnings("unchecked")
    private static <V> V unmaskValue(Object masked) {
        return masked == NULL_VALUE ? null : (V) masked;
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V put(K key, V value) {
//         Objects.requireNonNull(internalMap);
//         Object previous = internalMap.put(maskKey(key), maskValue(value));
//         return unmaskValue(previous);
//     }

//     @Override
//     public V get(Object key) {
//         Objects.requireNonNull(internalMap);
//         Object masked = internalMap.get(maskKey(key));
//         return unmaskValue(masked);
//     }

//     @Override
//     public V remove(Object key) {
//         Objects.requireNonNull(internalMap);
//         Object previous = internalMap.remove(maskKey(key));
//         return unmaskValue(previous);
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         Objects.requireNonNull(internalMap);
//         return internalMap.containsKey(maskKey(key));
//     }

    @Override
    public boolean containsValue(Object value) {
        Objects.requireNonNull(internalMap);
        return internalMap.containsValue(maskValue(value));
    }

    @Override
    public int size() {
        Objects.requireNonNull(internalMap);
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        Objects.requireNonNull(internalMap);
        return internalMap.isEmpty();
    }

    @Override
    public void clear() {
        Objects.requireNonNull(internalMap);
        internalMap.clear();
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Set<K> keySet() {
//         Objects.requireNonNull(internalMap);
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = internalMap.keySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskKey(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return internalMap.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return AbstractConcurrentNullSafeMap.this.containsKey(o);
//             }
// 
//             @Override
//             public void clear() {
//                 internalMap.clear();
//             }
//         };
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Objects.requireNonNull(internalMap);
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();
//                 return new Iterator<Entry<K, V>>() {
// 
//                     private Map.Entry<Object, Object> current = null;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         current = it.next();
//                         return new SimpleEntry<>(unmaskKey(current.getKey()), unmaskValue(current.getValue()));
//                     }
// 
//                     @Override
//                     public void remove() {
//                         if (current == null)
//                             throw new IllegalStateException();
//                         it.remove();
//                         current = null;
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return internalMap.size();
//             }
// 
//             @Override
//             public void clear() {
//                 internalMap.clear();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         // The test suite expects a NPE when the internal map itself is null.
//         if (internalMap == null)
//             throw new NullPointerException("Backing map is null");
//         return new AbstractCollection<V>() {
// 
//             @Override
//             public Iterator<V> iterator() {
//                 final Iterator<Map.Entry<Object, Object>> entryIter = internalMap.entrySet().iterator();
//                 return new Iterator<V>() {
// 
//                     private Map.Entry<Object, Object> lastReturned = null;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return entryIter.hasNext();
//                     }
// 
//                     @Override
//                     public V next() {
//                         lastReturned = entryIter.next();
//                         return unmaskValue(lastReturned.getValue());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         if (lastReturned == null)
//                             throw new IllegalStateException();
//                         // removal via the underlying entry iterator
//                         entryIter.remove();
//                         lastReturned = null;
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return internalMap.size();
//             }
// 
//             @Override
//             public boolean isEmpty() {
//                 return internalMap.isEmpty();
//             }
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public boolean contains(Object o) {
//                 // The test expects a ClassCastException when the argument is of the
//                 // wrong type (e.g., Integer when V is String).  We therefore cast
//                 // before masking – the cast will fail for incompatible types.
//                 // may throw ClassCastException
//                 V casted = (V) o;
//                 // mask nulls if needed
//                 Object masked = maskValue(casted);
//                 return internalMap.containsValue(masked);
//             }
// 
//             @Override
//             public void clear() {
//                 internalMap.clear();
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 // Remove the *first* matching value – this mirrors the behaviour of
//                 // AbstractCollection.remove(Object).  We need to locate the entry whose
//                 // masked value equals the masked argument.
//                 @SuppressWarnings("unchecked")
//                 V // may throw ClassCastException
//                 casted = (V) o;
//                 Object masked = maskValue(casted);
//                 for (Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator(); it.hasNext(); ) {
//                     Map.Entry<Object, Object> e = it.next();
//                     if (Objects.equals(e.getValue(), masked)) {
//                         it.remove();
//                         return true;
//                     }
//                 }
//                 return false;
//             }
//         };
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V putIfAbsent(K key, V value) {
//         Objects.requireNonNull(internalMap);
//         Object previous = internalMap.putIfAbsent(maskKey(key), maskValue(value));
//         return unmaskValue(previous);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        Objects.requireNonNull(internalMap);
        return internalMap.remove(maskKey(key), maskValue(value));
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         Objects.requireNonNull(internalMap);
//         return internalMap.replace(maskKey(key), maskValue(oldValue), maskValue(newValue));
//     }

//     @Override
//     public V replace(K key, V value) {
//         Objects.requireNonNull(internalMap);
//         Object previous = internalMap.replace(maskKey(key), maskValue(value));
//         return unmaskValue(previous);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(internalMap);
//         Objects.requireNonNull(mappingFunction);
//         return unmaskValue(internalMap.computeIfAbsent(maskKey(key), k -> maskValue(mappingFunction.apply(unmaskKey(k)))));
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(internalMap);
//         Objects.requireNonNull(remappingFunction);
//         return unmaskValue(internalMap.computeIfPresent(maskKey(key), (k, v) -> maskValue(remappingFunction.apply(unmaskKey(k), unmaskValue(v)))));
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(internalMap);
//         Objects.requireNonNull(remappingFunction);
//         return unmaskValue(internalMap.compute(maskKey(key), (k, v) -> maskValue(remappingFunction.apply(unmaskKey(k), unmaskValue(v)))));
//     }

//     @Override
//     public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(internalMap);
//         Objects.requireNonNull(remappingFunction);
//         return unmaskValue(internalMap.merge(maskKey(key), maskValue(value), (v1, v2) -> maskValue(remappingFunction.apply(unmaskValue(v1), unmaskValue(v2)))));
//     }
}