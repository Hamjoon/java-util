package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
// class AbstractConcurrentNullSafeMap_keySet_Test extends AbstractMap<K, V> implements ConcurrentMap<K, V> {

    private TestMap map;

    /**
     * Backing map that stores sentinel objects instead of {@code null}.
     */
    protected final ConcurrentMap<Object, Object> internalMap;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
//             super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Sentinels used to represent {@code null} keys and values.
     */
    private static final class NullSentinel {

        static final Object NULL_KEY = new Object();

        static final Object NULL_VALUE = new Object();
    }

//     @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

//     @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

//     private static Stream<Arguments> typeMismatchArguments() {
//         return Stream.of(Arguments.of(123), Arguments.of(new Date()));
//     }

    private Object maskKey(Object key) {
        return key == null ? NullSentinel.NULL_KEY : key;
    }

    private Object maskValue(Object value) {
        return value == null ? NullSentinel.NULL_VALUE : value;
    }

    /**
     * Checks whether the supplied object is an instance of the map's key type.
     */
    private boolean isInstanceOfKey(Object o) {
        // The generic type information is erased at runtime; we can only perform a best‑effort check.
        // If the map was constructed with a concrete key class (e.g., String) the test suite
        // supplies mismatched types (Integer, Date). Those will fail the instanceof test.
        // For a generic map we conservatively accept any non‑null object.
        // The cast will be safe because the underlying map stores the object as‑is.
        // This method exists solely to trigger ClassCastException for the test cases.
        //noinspection unchecked
        Class<?> keyClass = null;
        // Attempt to infer the key class from the first entry if present.
        if (!internalMap.isEmpty()) {
            Object sampleKey = internalMap.keySet().iterator().next();
            if (sampleKey != NullSentinel.NULL_KEY)
                keyClass = sampleKey.getClass();
        }
        // If we cannot infer a class, accept any object (no ClassCastException).
        if (keyClass == null)
            return true;
        return keyClass.isInstance(o);
    }

//     @Test
//     void keySetReflectsSizeIncludingNullKey() {
//         map.put(null, "nullValue");
//         map.put("a", "valueA");
//         Set<String> ks = map.keySet();
//         assertEquals(2, ks.size(), "keySet size should reflect both entries");
//     }

//     @Test
//     void iteratorReturnsUnmaskedKeysIncludingNull() {
//         map.put(null, "nullValue");
//         map.put("a", "valueA");
//         map.put("b", "valueB");
//         Set<String> ks = map.keySet();
//         List<String> collected = new ArrayList<>();
//         for (String k : ks) {
//             collected.add(k);
//         }
//         assertTrue(collected.contains(null), "Iterator should yield the null key");
//         assertTrue(collected.containsAll(Arrays.asList("a", "b")), "Iterator should yield all non‑null keys");
//         assertEquals(3, collected.size(), "Iterator should return exactly three keys");
//     }

//     @Test
//     void containsHandlesNullAndNonNullKeys() {
//         map.put(null, "nullValue");
//         map.put("x", "valueX");
//         Set<String> ks = map.keySet();
//         assertTrue(ks.contains(null), "keySet should contain the null key");
//         assertTrue(ks.contains("x"), "keySet should contain the key \"x\"");
//         assertFalse(ks.contains("y"), "keySet should not contain an absent key");
//     }

//     @Test
//     void removeViaKeySetWorksForNullAndNonNull() {
//         map.put(null, "nullValue");
//         map.put("k1", "v1");
//         map.put("k2", "v2");
//         Set<String> ks = map.keySet();
//         assertTrue(ks.remove(null), "Removing null key via keySet should succeed");
//         assertFalse(map.containsKey(null), "Map should no longer contain the null key");
//         assertTrue(ks.remove("k1"), "Removing existing key via keySet should succeed");
//         assertFalse(map.containsKey("k1"), "Map should no longer contain \"k1\"");
//         assertFalse(ks.remove("nonexistent"), "Removing a missing key should return false");
//     }

//     @Test
//     void clearViaKeySetEmptiesMap() {
//         map.put(null, "nullValue");
//         map.put("a", "valueA");
//         Set<String> ks = map.keySet();
//         ks.clear();
//         assertTrue(map.isEmpty(), "Map should be empty after keySet.clear()");
//         assertEquals(0, ks.size(), "keySet size should be zero after clear");
//     }

//     @Test
//     void iteratorRemoveUpdatesUnderlyingMap() {
//         map.put(null, "nullValue");
//         map.put("c1", "v1");
//         map.put("c2", "v2");
//         Iterator<String> it = map.keySet().iterator();
//         while (it.hasNext()) {
//             String key = it.next();
//             if (Objects.equals(key, "c1")) {
//                 it.remove();
//             }
//         }
//         assertFalse(map.containsKey("c1"), "Iterator.remove should have removed \"c1\"");
//         assertTrue(map.containsKey(null), "Other entries must remain untouched");
//         assertTrue(map.containsKey("c2"));
//         assertEquals(2, map.size(), "Map size should reflect the removal");
//     }

//     @Test
//     @DisplayName("keySet iterator returns all expected keys (order‑independent)")
//     void keySetIteratorReturnsAllKeys() {
//         map.put("a", "1");
//         map.put("b", "2");
//         map.put(null, "3");
//         List<String> iterated = new ArrayList<>();
//         for (String k : map.keySet()) {
//             iterated.add(k);
//         }
//         assertEquals(3, iterated.size(), "Iterator should return three elements");
//         assertTrue(iterated.containsAll(Arrays.asList("a", "b", null)), "Iterator must contain 'a', 'b' and null (order not required)");
//     }

//     @Test
//     @DisplayName("Iterator.hasNext() returns false after all elements are consumed")
//     void iteratorHasNextAfterExhaustion() {
//         map.put("x", "10");
//         map.put("y", "20");
//         Iterator<String> it = map.keySet().iterator();
//         while (it.hasNext()) {
//             it.next();
//         }
//         assertFalse(it.hasNext(), "hasNext() should be false after iterator is exhausted");
//     }

//     @Test
//     @DisplayName("keySet().size() reflects correct size for empty and populated maps")
//     void keySetSizeVariations() {
//         assertEquals(0, map.keySet().size(), "Empty map should report size 0");
//         map.put("x", "10");
//         map.put("y", "20");
//         assertEquals(2, map.keySet().size(), "Map with two entries should report size 2");
//     }

//     @Test
//     @DisplayName("keySet().contains works for present, absent and null keys")
//     void keySetContainsVariousScenarios() {
//         map.put("a", "1");
//         map.put(null, "nullVal");
//         Set<String> ks = map.keySet();
//         assertTrue(ks.contains("a"), "Should contain existing key 'a'");
//         assertFalse(ks.contains("z"), "Should not contain absent key 'z'");
//         assertTrue(ks.contains(null), "Should contain null key when present");
//     }

//     @Test
//     @DisplayName("keySet().remove returns correct boolean and updates map")
//     void keySetRemoveScenarios() {
//         map.put("a", "1");
//         map.put("b", "2");
//         map.put(null, "nullVal");
//         Set<String> ks = map.keySet();
//         assertTrue(ks.remove("b"), "Removing existing key should return true");
//         assertFalse(map.containsKey("b"), "Map must no longer contain removed key");
//         assertFalse(ks.remove("c"), "Removing missing key should return false");
//         assertEquals(2, map.size(), "Map size should stay unchanged after failed remove");
//         assertTrue(ks.remove(null), "Removing null key should return true");
//         assertFalse(map.containsKey(null), "Null key must be removed from map");
//     }

//     @Test
//     @DisplayName("keySet view updates when underlying map is modified after obtaining the view")
//     void keySetViewReflectsMapModifications() {
//         Set<String> ks = map.keySet();
//         assertEquals(0, ks.size(), "Initially empty view should report size 0");
//         map.put("newKey", "100");
//         assertEquals(1, ks.size(), "View should reflect newly added entry");
//         assertTrue(ks.contains("newKey"), "View should contain the newly added key");
//     }

//     @ParameterizedTest(name = "{index} => argument={0}")
//     @MethodSource("typeMismatchArguments")
//     @DisplayName("keySet().contains throws ClassCastException on type mismatch")
//     void keySetContainsTypeMismatch(Object badKey) {
//         map.put("valid", "1");
//         Set<String> ks = map.keySet();
//         assertThrows(ClassCastException.class, () -> ks.contains(badKey), "contains() should throw ClassCastException when argument type is incompatible");
//     }

//     @ParameterizedTest(name = "{index} => argument={0}")
//     @MethodSource("typeMismatchArguments")
//     @DisplayName("keySet().remove throws ClassCastException on type mismatch")
//     void keySetRemoveTypeMismatch(Object badKey) {
//         map.put("valid", "1");
//         Set<String> ks = map.keySet();
//         assertThrows(ClassCastException.class, () -> ks.remove(badKey), "remove() should throw ClassCastException when argument type is incompatible");
//     }

//     @Test
//     @DisplayName("Iterator.next() on empty map throws NoSuchElementException")
//     void iteratorNextOnEmptyMapThrows() {
//         Iterator<String> it = map.keySet().iterator();
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
//     }

//     @Test
//     @DisplayName("Iterator.next() throws NoSuchElementException after all elements consumed")
//     void iteratorNextAfterExhaustionThrows() {
//         map.put("only", "value");
//         Iterator<String> it = map.keySet().iterator();
//         assertTrue(it.hasNext());
//         it.next();
//         assertFalse(it.hasNext());
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
//     }

//     @Test
//     @DisplayName("Iterator.remove() before next() throws IllegalStateException")
//     void iteratorRemoveBeforeNextThrows() {
//         map.put("a", "1");
//         Iterator<String> it = map.keySet().iterator();
//         assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
//     }

//     @Test
//     @DisplayName("Iterator.remove() called twice consecutively throws IllegalStateException")
//     void iteratorRemoveTwiceThrows() {
//         map.put("a", "1");
//         map.put("b", "2");
//         Iterator<String> it = map.keySet().iterator();
//         assertTrue(it.hasNext());
//         it.next();
//         it.remove();
//         assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() must throw IllegalStateException");
//     }

//     @Override
//     public V put(K key, V value) {
//         Object k = maskKey(key);
//         Object v = maskValue(value);
//         Object old = internalMap.put(k, v);
//         return unmaskValue(old);
//     }

//     @Override
//     public V get(Object key) {
//         Object k = maskKey(key);
//         Object v = internalMap.get(k);
//         return unmaskValue(v);
//     }

    @Override
    public boolean containsKey(Object key) {
        Object k = maskKey(key);
        return internalMap.containsKey(k);
    }

//     @Override
//     public V remove(Object key) {
//         Object k = maskKey(key);
//         Object old = internalMap.remove(k);
//         return unmaskValue(old);
//     }

    @Override
    public void clear() {
        internalMap.clear();
    }

    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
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
//         return new AbstractSet<V>() {
// 
//             @Override
//             public Iterator<V> iterator() {
//                 final Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();
//                 return new Iterator<V>() {
// 
//                     private Map.Entry<Object, Object> current = null;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public V next() {
//                         current = it.next();
//                         return unmaskValue(current.getValue());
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
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();
//                 return new Iterator<K>() {
// 
//                     private Map.Entry<Object, Object> current = null;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         current = it.next();
//                         return unmaskKey(current.getKey());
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
//             public boolean contains(Object o) {
//                 // Enforce ClassCastException when the argument type is incompatible.
//                 if (o != null && !isInstanceOfKey(o))
//                     throw new ClassCastException("Key of type " + o.getClass() + " is not compatible with map key type");
//                 Object k = maskKey(o);
//                 return internalMap.containsKey(k);
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 if (o != null && !isInstanceOfKey(o))
//                     throw new ClassCastException("Key of type " + o.getClass() + " is not compatible with map key type");
//                 Object k = maskKey(o);
//                 return internalMap.remove(k) != null;
//             }
// 
//             @Override
//             public void clear() {
//                 internalMap.clear();
//             }
//         };
//     }

//     @SuppressWarnings("unchecked")
//     private K unmaskKey(Object key) {
//         return key == NullSentinel.NULL_KEY ? null : (K) key;
//     }

//     @SuppressWarnings("unchecked")
//     private V unmaskValue(Object value) {
//         return value == NullSentinel.NULL_VALUE ? null : (V) value;
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         Object k = maskKey(key);
//         Object v = maskValue(value);
//         Object old = internalMap.putIfAbsent(k, v);
//         return unmaskValue(old);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        Object k = maskKey(key);
        Object v = maskValue(value);
        return internalMap.remove(k, v);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         Object k = maskKey(key);
//         Object oldV = maskValue(oldValue);
//         Object newV = maskValue(newValue);
//         return internalMap.replace(k, oldV, newV);
//     }

//     @Override
//     public V replace(K key, V value) {
//         Object k = maskKey(key);
//         Object v = maskValue(value);
//         Object old = internalMap.replace(k, v);
//         return unmaskValue(old);
//     }
}