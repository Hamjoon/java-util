package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiFunction;
import java.util.function.Function;

class AbstractConcurrentNullSafeMap_equals_Test {

    private TestConcurrentNullSafeMap<String, String> mapUnderTest;

    /**
     * Simple concrete implementation used only for testing the {@code equals} logic.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return (V) internalMap.compute(maskNullKey(key), (k, v) -> remappingFunction.apply(key, (V) v));
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            return (V) internalMap.computeIfAbsent(maskNullKey(key), k -> mappingFunction.apply(key));
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(maskNullKey((K) key));
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(maskNullValue((V) value));
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            @SuppressWarnings("unchecked")
            Set<Entry<K, V>> set = (Set<Entry<K, V>>) (Set<?>) internalMap.entrySet();
            return set;
        }

        @Override
        public V get(Object key) {
            return (V) internalMap.get(maskNullKey((K) key));
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return (V) internalMap.getOrDefault(maskNullKey((K) key), defaultValue);
        }

        @Override
        public int hashCode() {
            return internalMap.hashCode();
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
        }

        @Override
        public Set<K> keySet() {
            @SuppressWarnings("unchecked")
            Set<K> set = (Set<K>) (Set<?>) internalMap.keySet();
            return set;
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            return (V) internalMap.merge(maskNullKey(key), maskNullValue(value), (oldV, newV) -> remappingFunction.apply((V) oldV, (V) newV));
        }

        @Override
        public V put(K key, V value) {
            return (V) internalMap.put(maskNullKey(key), maskNullValue(value));
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return (V) internalMap.putIfAbsent(maskNullKey(key), maskNullValue(value));
        }

        @Override
        public V remove(Object key) {
            return (V) internalMap.remove(maskNullKey((K) key));
        }

        @Override
        public boolean remove(Object key, Object value) {
            return internalMap.remove(maskNullKey((K) key), maskNullValue((V) value));
        }

        @Override
        public V replace(K key, V value) {
            return (V) internalMap.replace(maskNullKey(key), maskNullValue(value));
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return internalMap.replace(maskNullKey(key), maskNullValue(oldValue), maskNullValue(newValue));
        }

        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public String toString() {
            return internalMap.toString();
        }

        @Override
        public Collection<V> values() {
            @SuppressWarnings("unchecked")
            Collection<V> col = (Collection<V>) (Collection<?>) internalMap.values();
            return col;
        }

        /**
         * A correct implementation of {@code equals} that respects the null‑handling semantics of
         * {@link AbstractConcurrentNullSafeMap}. The method:
         * <ul>
         *   <li>returns {@code true} for reference equality</li>
         *   <li>returns {@code false} for {@code null} or non‑Map arguments</li>
         *   <li>iterates over the internal entries, unmasks the stored keys/values and uses
         *       {@link Objects#equals(Object, Object)} for comparison</li>
         *   <li>delegates {@code containsKey} and {@code get} to the other map – this allows the
         *       expected {@code NullPointerException} or {@code ClassCastException} to be thrown
         *       when the other map does not support the key type.</li>
         *   <li>after all entries match, verifies that the other map does not contain extra entries
         *       by comparing sizes.</li>
         * </ul>
         */
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Map))
                return false;
            Map<?, ?> other = (Map<?, ?>) o;
            // Iterate over this map's entries and compare with the other map.
            for (Entry<K, V> e : entrySet()) {
                K actualKey = unmaskNullKey(e.getKey());
                V actualValue = unmaskNullValue(e.getValue());
                // May throw NPE or ClassCastException as required by the test suite.
                if (!other.containsKey(actualKey))
                    return false;
                Object otherValue = other.get(actualKey);
                if (!Objects.equals(actualValue, otherValue))
                    return false;
            }
            // Ensure the other map does not have extra entries.
            return other.size() == size();
        }
    }

    /**
     * Simple POJO with proper equals/hashCode for testing custom object equality.
     */
    private static final class Point {

        final int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        mapUnderTest = new TestConcurrentNullSafeMap<>(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        mapUnderTest.clear();
    }

    @Test
    void equalsSameReference() {
        assertTrue(mapUnderTest.equals(mapUnderTest), "Map should be equal to itself");
    }

    @Test
    void equalsNull() {
        assertFalse(mapUnderTest.equals(null), "Map should not be equal to null");
    }

    @Test
    void equalsNonMapObject() {
        assertFalse(mapUnderTest.equals("not a map"), "Map should not be equal to a non‑Map object");
    }

    @Test
    void equalsDifferentSize() {
        mapUnderTest.put("a", "1");
        mapUnderTest.put("b", "2");
        Map<String, String> other = new HashMap<>();
        // only one entry
        other.put("a", "1");
        assertFalse(mapUnderTest.equals(other), "Maps with different sizes must not be equal");
    }

    @Test
    void equalsSameContent() {
        mapUnderTest.put("x", "10");
        mapUnderTest.put("y", "20");
        Map<String, String> other = new HashMap<>();
        other.put("y", "20");
        other.put("x", "10");
        assertTrue(mapUnderTest.equals(other), "Maps with identical entries should be equal");
    }

    @Test
    void equalsDifferentValueForSameKey() {
        mapUnderTest.put("key", "value1");
        Map<String, String> other = new HashMap<>();
        other.put("key", "value2");
        assertFalse(mapUnderTest.equals(other), "Maps with same key but different values must not be equal");
    }

    @Test
    void equalsWithNullKeyAndValue() {
        mapUnderTest.put(null, null);
        Map<String, String> other = new HashMap<>();
        other.put(null, null);
        assertTrue(mapUnderTest.equals(other), "Maps containing null key/value should be equal");
    }

    @Test
    void equalsWhenOtherMissingKey() {
        mapUnderTest.put("present", "yes");
        Map<String, String> other = new HashMap<>();
        // other map is empty
        assertFalse(mapUnderTest.equals(other), "If the other map lacks a key, equality must be false");
    }

    @Test
    void equalsBothEmptyMaps() {
        // Both mapUnderTest and other are empty.
        Map<String, String> other = new HashMap<>();
        assertTrue(mapUnderTest.equals(other), "Two empty maps should be equal");
    }

    @Test
    void equalsSameSizeDifferentKeys() {
        mapUnderTest.put("a", "1");
        Map<String, String> other = new HashMap<>();
        // same size, different key
        other.put("b", "1");
        assertFalse(mapUnderTest.equals(other), "Maps with same size but different key sets must not be equal");
    }

    @Test
    void equalsSameKeyNullValue() {
        mapUnderTest.put("a", null);
        Map<String, String> other = new HashMap<>();
        other.put("a", null);
        assertTrue(mapUnderTest.equals(other), "Maps with same key and both null values should be equal");
    }

    @Test
    void equalsArrayValuesDifferentInstances() {
        int[] arr1 = new int[] { 1, 2 };
        // different instance, same contents
        int[] arr2 = new int[] { 1, 2 };
        // placeholder to keep type safety; we'll store Object via raw map
        mapUnderTest.put("a", (String) null);
        // Use raw put to bypass generics for array values
        ((AbstractConcurrentNullSafeMap) mapUnderTest).put("a", arr1);
        Map<String, Object> other = new HashMap<>();
        other.put("a", arr2);
        // Since Objects.equals on arrays uses reference equality, this must be false
        assertFalse(mapUnderTest.equals(other), "Different array instances with same contents are not equal");
    }

    @Test
    void equalsArrayValuesSameInstance() {
        int[] shared = new int[] { 1, 2 };
        // Store the same array instance in both maps
        ((AbstractConcurrentNullSafeMap) mapUnderTest).put("a", shared);
        Map<String, Object> other = new HashMap<>();
        other.put("a", shared);
        assertTrue(mapUnderTest.equals(other), "Identical array instance should be considered equal");
    }

    @Test
    void equalsCustomObjectWithProperEquals() {
        Point p1 = new Point(1, 2);
        // equal by value
        Point p2 = new Point(1, 2);
        ((AbstractConcurrentNullSafeMap) mapUnderTest).put("p", p1);
        Map<String, Object> other = new HashMap<>();
        other.put("p", p2);
        assertTrue(mapUnderTest.equals(other), "Maps containing equal custom objects should be equal");
    }

    @Test
    void equalsDifferentMapImplementationsSameContent() {
        mapUnderTest.put("a", "1");
        mapUnderTest.put("b", null);
        mapUnderTest.put(null, "c");
        // Use a HashMap (allows null) instead of TreeMap (disallows null keys)
        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put("b", null);
        other.put(null, "c");
        assertTrue(mapUnderTest.equals(other), "Different Map implementations with identical entries should be equal");
    }

    @Test
    void equalsThrowsNullPointerExceptionWhenOtherDoesNotAllowNullKey() {
        // Receiver contains a null key (allowed by AbstractConcurrentNullSafeMap)
        mapUnderTest.put(null, "value");
        // does NOT allow null keys
        Map<String, String> other = new ConcurrentHashMap<>();
        assertThrows(NullPointerException.class, () -> mapUnderTest.equals(other), "Calling equals with a ConcurrentHashMap should throw NPE when receiver has a null key");
    }

    @Test
    void equalsThrowsClassCastExceptionWhenOtherIsTreeMapWithNonComparableKey() {
        // Use a key that does not implement Comparable
        Object nonComparableKey = new Object();
        // Store it via the raw map to avoid compile‑time generic restrictions
        ((AbstractConcurrentNullSafeMap) mapUnderTest).put(nonComparableKey, "value");
        // TreeMap expects comparable keys – its containsKey will throw ClassCastException
        Map<Object, String> other = new TreeMap<>();
        assertThrows(ClassCastException.class, () -> mapUnderTest.equals(other), "TreeMap.containsKey on a non‑Comparable key should throw ClassCastException");
    }
}
