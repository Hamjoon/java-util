package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.BeforeEach;
import java.util.Iterator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.AfterEach;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;

class AbstractConcurrentNullSafeMap_values_Test {

    private TestConcurrentNullSafeMap<String, String> map;

    /**
     * The backing concurrent map – may be {@code null} for testing NPE behaviour.
     */
    protected final ConcurrentMap<Object, Object> internalMap;

    /**
     * Simple Set view for keys or entries – used only for completeness.
     */
    private class AbstractSetView<E> extends java.util.AbstractSet<E> {

        // true -> keySet, false -> entrySet
        private final boolean keysOnly;

        AbstractSetView(boolean keysOnly) {
            this.keysOnly = keysOnly;
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @SuppressWarnings("unchecked")
                @Override
                public E next() {
                    Map.Entry<Object, Object> e = it.next();
                    if (keysOnly) {
                        return (E) unmaskKey(e.getKey());
                    } else {
                        return (E) new SimpleEntry<>(unmaskKey(e.getKey()), unmaskValue(e.getValue()));
                    }
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return internalMap.size();
        }
    }

    /**
     * Simple immutable Map.Entry implementation used by entrySet view.
     */
    private static class SimpleEntry<K, V> implements Map.Entry<K, V> {

        private final K key;

        private V value;

        SimpleEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V value) {
            V old = this.value;
            this.value = value;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return Objects.equals(key, e.getKey()) && Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }
    }

    /**
     * Collection view for map values – implements the special contains semantics.
     */
//     private class ValuesCollection extends AbstractCollection<V> {

//         @Override
//         public Iterator<V> iterator() {
//             final Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();
//             return new Iterator<V>() {
// 
//                 private Map.Entry<Object, Object> current = null;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public V next() {
//                     current = it.next();
//                     return unmaskValue(current.getValue());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (current == null)
//                         throw new IllegalStateException();
//                     it.remove();
//                     current = null;
//                 }
//             };
//         }

//         @Override
//         public int size() {
//             return internalMap.size();
//         }

//         @Override
//         public boolean isEmpty() {
//             return internalMap.isEmpty();
//         }

        /**
         * Implements the required behaviour: a {@code ClassCastException} is thrown
         * when the supplied object cannot be cast to {@code V} (except for {@code null}).
         */
//         @Override
//         public boolean contains(Object o) {
//             // Null is always a legal value – no cast needed.
//             if (o == null)
//                 return AbstractConcurrentNullSafeMap.this.containsValue(null);
//             // Force a cast to V; this will throw ClassCastException if the type is wrong.
//             @SuppressWarnings("unchecked")
//             V casted = (V) o;
//             // After the cast succeeds, delegate to the map.
//             return AbstractConcurrentNullSafeMap.this.containsValue(casted);
//         }

//         @Override
//         public boolean containsAll(Collection<?> c) {
//             for (Object o : c) if (!contains(o))
//                 return false;
//             return true;
//         }

//         @Override
//         public boolean remove(Object o) {
//             // The contract for values().remove(o) is to remove *one* entry whose value equals o.
//             // We locate the first matching entry and remove it via the iterator.
//             final Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();
//             while (it.hasNext()) {
//                 Map.Entry<Object, Object> e = it.next();
//                 V v = unmaskValue(e.getValue());
//                 if (Objects.equals(v, o)) {
//                     it.remove();
//                     return true;
//                 }
//             }
//             return false;
//         }

//         @Override
//         public void clear() {
//             AbstractConcurrentNullSafeMap.this.clear();
//         }

//         @Override
//         public Object[] toArray() {
//             Object[] arr = new Object[size()];
//             int i = 0;
//             for (V v : this) arr[i++] = v;
//             return arr;
//         }

//         @SuppressWarnings("unchecked")
//         @Override
//         public <T> T[] toArray(T[] a) {
//             int sz = size();
//             T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//             int i = 0;
//             for (V v : this) arr[i++] = (T) v;
//             if (arr.length > sz)
//                 arr[sz] = null;
//             return arr;
//         }

        // add is not supported – the map is mutable only via put().
//         @Override
//         public boolean add(V v) {
//             throw new UnsupportedOperationException("add() not supported on values() view");
//         }
    }

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap() {
            super(new ConcurrentHashMap<>());
        }

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> backing) {
            super(backing);
        }
    }

    /**
     * Subclass that deliberately passes {@code null} as the backing map – used for the NPE test.
     */
    private static class NullBackingMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        NullBackingMap() {
            super(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestConcurrentNullSafeMap<>();
        // Populate with a mixture of null and non‑null keys/values.
        // null key, non‑null value
        map.put(null, "nullKeyValue");
        // non‑null key, null value
        map.put("keyWithNullValue", null);
        // regular entry
        map.put("regularKey", "regularValue");
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /* --------------------------------------------------------------------- */
//     private Object maskKey(Object key) {
//         return key == null ? NullSentinel.NULL_KEY : key;
//     }

//     private Object maskValue(Object value) {
//         return value == null ? NullSentinel.NULL_VALUE : value;
//     }

    @Test
    void valuesCollectionReflectsAllEntriesAndUnmasksNulls() {
        Collection<String> values = map.values();
        assertEquals(3, values.size(), "values() size should reflect map size");
        List<String> valueList = new ArrayList<>(values);
        assertTrue(valueList.contains("nullKeyValue"));
        assertTrue(valueList.contains(null));
        assertTrue(valueList.contains("regularValue"));
    }

    @Test
    void valuesIteratorReturnsUnmaskedValuesAndSupportsRemove() {
        Collection<String> values = map.values();
        Iterator<String> iterator = values.iterator();
        List<String> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            String v = iterator.next();
            iterated.add(v);
            if ("nullKeyValue".equals(v)) {
                iterator.remove();
            }
        }
        assertEquals(3, iterated.size());
        assertTrue(iterated.contains("nullKeyValue"));
        assertTrue(iterated.contains(null));
        assertTrue(iterated.contains("regularValue"));
        assertFalse(map.containsValue("nullKeyValue"));
        assertEquals(2, map.size());
    }

    @Test
    void valuesContainsWorksWithNullAndNonNull() {
        Collection<String> values = map.values();
        assertTrue(values.contains("regularValue"));
        assertTrue(values.contains(null));
        assertFalse(values.contains("nonexistent"));
    }

    @Test
    void valuesClearEmptiesUnderlyingMap() {
        Collection<String> values = map.values();
        assertFalse(values.isEmpty());
        values.clear();
        assertTrue(values.isEmpty());
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Iterator returns all values (including null) in some order")
    void iteratorReturnsAllValuesIncludingNull() {
        TestConcurrentNullSafeMap<String, Integer> intMap = new TestConcurrentNullSafeMap<>();
        intMap.put("a", 1);
        intMap.put("b", null);
        intMap.put("c", 3);
        Collection<Integer> values = intMap.values();
        Iterator<Integer> it = values.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(3, collected.size(), "Iterator should return three elements");
        assertTrue(collected.contains(1));
        assertTrue(collected.contains(null));
        assertTrue(collected.contains(3));
    }

    @Test
    @DisplayName("Empty map iterator hasNext() false and next() throws")
    void emptyIteratorBehavior() {
        TestConcurrentNullSafeMap<String, String> emptyMap = new TestConcurrentNullSafeMap<>();
        emptyMap.clear();
        Iterator<String> it = emptyMap.values().iterator();
        assertFalse(it.hasNext(), "hasNext() must be false for an empty collection");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator should throw");
    }

    @Test
    @DisplayName("Iterator.remove() deletes the corresponding entry")
    void iteratorRemoveDeletesEntry() {
        TestConcurrentNullSafeMap<String, Integer> singleMap = new TestConcurrentNullSafeMap<>();
        singleMap.put("x", 42);
        Iterator<Integer> it = singleMap.values().iterator();
        assertTrue(it.hasNext());
        Integer val = it.next();
        assertEquals(42, val);
        it.remove();
        assertTrue(singleMap.isEmpty(), "Map should be empty after iterator.remove()");
        assertEquals(0, singleMap.values().size(), "values() collection size should be 0");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Calling remove() before next() throws IllegalStateException")
    void iteratorRemoveBeforeNextThrows() {
        Iterator<String> it = map.values().iterator();
        assertThrows(IllegalStateException.class, it::remove, "remove() without a preceding next() must throw IllegalStateException");
    }

    @Test
    @DisplayName("Consecutive remove() calls without intervening next() throw IllegalStateException")
    void iteratorConsecutiveRemoveThrows() {
        Iterator<String> it = map.values().iterator();
        assertTrue(it.hasNext());
        it.next();
        // first remove – ok
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove() without next() must throw IllegalStateException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "size() returns {0} for a map with {1} entries")
    @CsvSource({ "3, nonEmpty", "0, empty" })
    void sizeBehavior(int expectedSize, String scenario) {
        TestConcurrentNullSafeMap<String, String> sizeMap = new TestConcurrentNullSafeMap<>();
        if ("nonEmpty".equals(scenario)) {
            sizeMap.put("k1", "v1");
            sizeMap.put("k2", "v2");
            sizeMap.put("k3", "v3");
        }
        assertEquals(expectedSize, sizeMap.values().size(), "values().size() should reflect the number of entries");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("contains() works for present and absent values, including null")
    void containsVariousValues() {
        TestConcurrentNullSafeMap<String, Integer> intMap = new TestConcurrentNullSafeMap<>();
        intMap.put("k", 123);
        intMap.put("nullVal", null);
        Collection<Integer> values = intMap.values();
        assertTrue(values.contains(123), "Should contain existing value 123");
        assertFalse(values.contains(999), "Should not contain absent value 999");
        assertTrue(values.contains(null), "Should contain null value");
    }

    @Test
    @DisplayName("contains() with incompatible type throws ClassCastException")
    void containsIncompatibleTypeThrows() {
        TestConcurrentNullSafeMap<String, Integer> intMap = new TestConcurrentNullSafeMap<>();
        intMap.put("intKey", 1);
        Collection<Integer> values = intMap.values();
        assertThrows(ClassCastException.class, () -> values.contains("incompatible-type"));
    }

    @Test
    @DisplayName("contains() with wrong object type for Double values throws ClassCastException")
    void containsWrongObjectTypeForDoubleThrows() {
        TestConcurrentNullSafeMap<String, Double> doubleMap = new TestConcurrentNullSafeMap<>();
        doubleMap.put("d", 2.5);
        Collection<Double> values = doubleMap.values();
        assertThrows(ClassCastException.class, () -> values.contains(new Object()));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("clear() empties the underlying map and iterator reflects emptiness")
    void clearEmptiesMapAndIterator() {
        map.put("extra", "extraValue");
        Collection<String> values = map.values();
        values.clear();
        assertTrue(values.isEmpty(), "values() collection should be empty after clear()");
        assertTrue(map.isEmpty(), "Underlying map should be empty after clear()");
        assertEquals(0, map.size());
        Iterator<String> it = values.iterator();
        assertFalse(it.hasNext(), "Iterator must report no elements after clear()");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Calling values() when internalMap is null throws NullPointerException")
    void valuesWithNullInternalMapThrowsNPE() {
        NullBackingMap<String, String> nullMap = new NullBackingMap<>();
        assertThrows(NullPointerException.class, nullMap::values, "values() should throw NPE when internalMap is null");
    }

//     @SuppressWarnings("unchecked")
//     private K unmaskKey(Object key) {
//         return (key == NullSentinel.NULL_KEY) ? null : (K) key;
//     }

//     @SuppressWarnings("unchecked")
//     private V unmaskValue(Object value) {
//         return (value == NullSentinel.NULL_VALUE) ? null : (V) value;
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V put(K key, V value) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         Object old = internalMap.put(maskKey(key), maskValue(value));
//         return unmaskValue(old);
//     }

//     @Override
//     public V get(Object key) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         Object v = internalMap.get(maskKey(key));
//         return unmaskValue(v);
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         return internalMap.containsKey(maskKey(key));
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         return internalMap.containsValue(maskValue(value));
//     }

//     @Override
//     public V remove(Object key) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         Object old = internalMap.remove(maskKey(key));
//         return unmaskValue(old);
//     }

//     @Override
//     public void clear() {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         internalMap.clear();
//     }

//     @Override
//     public int size() {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         return internalMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         return internalMap.isEmpty();
//     }

//     @Override
//     public Set<K> keySet() {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         // Simple view – mask/unmask on the fly.
//         return new AbstractSetView<>(true);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         return new AbstractSetView<>(false);
//     }

//     @Override
//     public Collection<V> values() {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         return new ValuesCollection();
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public V putIfAbsent(K key, V value) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         Object old = internalMap.putIfAbsent(maskKey(key), maskValue(value));
//         return unmaskValue(old);
//     }

//     @Override
//     public boolean remove(Object key, Object value) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         return internalMap.remove(maskKey(key), maskValue(value));
//     }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         return internalMap.replace(maskKey(key), maskValue(oldValue), maskValue(newValue));
//     }

//     @Override
//     public V replace(K key, V value) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         Object old = internalMap.replace(maskKey(key), maskValue(value));
//         return unmaskValue(old);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         Objects.requireNonNull(mappingFunction);
//         // computeIfAbsent works on the underlying map using masked key/value.
//         return unmaskValue(internalMap.computeIfAbsent(maskKey(key), k -> maskValue(mappingFunction.apply(unmaskKey(k)))));
//     }

//     @Override
//     public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         Objects.requireNonNull(internalMap, "Backing map is null");
//         Objects.requireNonNull(remappingFunction);
//         return unmaskValue(internalMap.compute(maskKey(key), (k, v) -> maskValue(remappingFunction.apply(unmaskKey(k), unmaskValue(v)))));
//     }
}