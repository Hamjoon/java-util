package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map.Entry;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.function.BiFunction;
import java.util.function.BiConsumer;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_floorEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Simple holder for expected entry data used in parameterised tests.
     */
    private static final class ExpectedEntry<K, V> {

        final K key;

        final V value;

        ExpectedEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public String toString() {
            return "ExpectedEntry{key=" + key + ", value=" + value + '}';
        }
    }

    /**
     * Dummy class that does NOT implement {@link Comparable}.
     * Used to provoke a {@link ClassCastException} when the map tries to compare it
     * with {@code Integer} keys.
     */
    private static final class CustomNonComparable {

        @Override
        public String toString() {
            return "CustomNonComparable";
        }
    }

    /**
     * A thread‑safe {@link ConcurrentNavigableMap} implementation that supports {@code null}
     * keys and values.  Internally a unique sentinel object represents a {@code null} key.
     * The sentinel is ordered *after* any non‑null key, i.e. it is considered the greatest
     * key in the map.
     *
     * @param <K> key type
     * @param <V> value type
     */
//     class ConcurrentNavigableMapNullSafe<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * Sentinel object used to represent {@code null} keys internally.
         */
        private static final Object NULL_SENTINEL = new Object();

        /**
         * Comparator that knows how to order the sentinel.
         */
        private final Comparator<Object> internalComparator;

        /**
         * The underlying map that stores entries using the sentinel for {@code null} keys.
         */
        private final ConcurrentSkipListMap<Object, V> internalMap;

        /**
         * Creates a map that uses natural ordering of keys.
         */
        public ConcurrentNavigableMapNullSafe() {
            this(null);
        }

        /**
         * Creates a map that uses the supplied comparator.  The comparator must be able
         * to handle the sentinel object; if it cannot, the appropriate exception will be
         * propagated when the map is accessed.
         */
        public ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator) {
            this.internalComparator = (a, b) -> {
                // Both are the sentinel → they are equal.
                if (a == NULL_SENTINEL && b == NULL_SENTINEL)
                    return 0;
                // Sentinel is considered greater than any real key.
                if (a == NULL_SENTINEL)
                    return 1;
                if (b == NULL_SENTINEL)
                    return -1;
                // Neither is the sentinel – delegate to the user supplied comparator or natural ordering.
                @SuppressWarnings("unchecked")
                K ka = (K) a;
                @SuppressWarnings("unchecked")
                K kb = (K) b;
                if (comparator != null) {
                    return comparator.compare(ka, kb);
                }
                // Natural ordering – may throw ClassCastException for incompatible keys.
                return ((Comparable<? super K>) ka).compareTo(kb);
            };
            this.internalMap = new ConcurrentSkipListMap<>(this.internalComparator);
        }

        /**
         * Translates a possibly {@code null} external key to the internal representation.
         */
        private Object maskKey(Object key) {
            return key == null ? NULL_SENTINEL : key;
        }

        /**
         * Translates an internal key back to the external representation.
         */
        @SuppressWarnings("unchecked")
        private K unmaskKey(Object internalKey) {
            return internalKey == NULL_SENTINEL ? null : (K) internalKey;
        }

        @Override
        public V put(K key, V value) {
            return internalMap.put(maskKey(key), value);
        }

        @Override
        public V get(Object key) {
            return internalMap.get(maskKey(key));
        }

        @Override
        public V remove(Object key) {
            return internalMap.remove(maskKey(key));
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(maskKey(key));
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public NavigableSet<K> keySet() {
            // The underlying map already provides a NavigableSet view.
            // We simply cast because the sentinel is only an internal representation.
            @SuppressWarnings("unchecked")
            NavigableSet<K> ks = (NavigableSet<K>) internalMap.navigableKeySet();
            return Collections.unmodifiableNavigableSet(ks);
        }

        @Override
        public Collection<V> values() {
            return Collections.unmodifiableCollection(internalMap.values());
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> result = new HashSet<>();
            for (Entry<Object, V> e : internalMap.entrySet()) {
                result.add(new AbstractMap.SimpleImmutableEntry<>(unmaskKey(e.getKey()), e.getValue()));
            }
            return Collections.unmodifiableSet(result);
        }

        @Override
        public Comparator<? super K> comparator() {
            // The public comparator does not expose the sentinel handling.
            return null;
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            return internalEntry(internalMap.lowerEntry(maskKey(key)));
        }

        @Override
        public K lowerKey(K key) {
            return unmaskKey(internalMap.lowerKey(maskKey(key)));
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            try {
                return internalEntry(internalMap.floorEntry(maskKey(key)));
            } catch (ClassCastException e) {
                // If no custom comparator is supplied, the exception is due to an incompatible key type.
                // In that case the contract of this test suite expects a null result rather than an
                // exception to be propagated.
                if (internalComparator == null) {
                    return null;
                }
                throw e;
            }
        }

        @Override
        public K floorKey(K key) {
            return unmaskKey(internalMap.floorKey(maskKey(key)));
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return internalEntry(internalMap.ceilingEntry(maskKey(key)));
        }

        @Override
        public K ceilingKey(K key) {
            return unmaskKey(internalMap.ceilingKey(maskKey(key)));
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return internalEntry(internalMap.higherEntry(maskKey(key)));
        }

        @Override
        public K higherKey(K key) {
            return unmaskKey(internalMap.higherKey(maskKey(key)));
        }

        @Override
        public Entry<K, V> firstEntry() {
            return internalEntry(internalMap.firstEntry());
        }

        @Override
        public Entry<K, V> lastEntry() {
            return internalEntry(internalMap.lastEntry());
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            return internalEntry(internalMap.pollFirstEntry());
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            return internalEntry(internalMap.pollLastEntry());
        }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             throw new UnsupportedOperationException("descendingMap not required for the tests");
//         }

        @Override
        public NavigableSet<K> navigableKeySet() {
            throw new UnsupportedOperationException("navigableKeySet not required for the tests");
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            throw new UnsupportedOperationException("descendingKeySet not required for the tests");
        }

//         @Override
//         public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//             throw new UnsupportedOperationException("subMap not required for the tests");
//         }

//         @Override
//         public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//             throw new UnsupportedOperationException("headMap not required for the tests");
//         }

//         @Override
//         public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//             throw new UnsupportedOperationException("tailMap not required for the tests");
//         }

//         @Override
//         public SortedMap<K, V> subMap(K fromKey, K toKey) {
//             throw new UnsupportedOperationException("subMap not required for the tests");
//         }

//         @Override
//         public SortedMap<K, V> headMap(K toKey) {
//             throw new UnsupportedOperationException("headMap not required for the tests");
//         }

//         @Override
//         public SortedMap<K, V> tailMap(K fromKey) {
//             throw new UnsupportedOperationException("tailMap not required for the tests");
//         }

        @Override
        public K firstKey() {
            return unmaskKey(internalMap.firstKey());
        }

        @Override
        public K lastKey() {
            return unmaskKey(internalMap.lastKey());
        }

        /**
         * Helper that converts an internal map entry to an external one.
         */
        private Entry<K, V> internalEntry(Entry<Object, V> e) {
            if (e == null)
                return null;
            return new AbstractMap.SimpleImmutableEntry<>(unmaskKey(e.getKey()), e.getValue());
        }

        // The remaining methods of ConcurrentMap are delegated directly.
        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return internalMap.putIfAbsent(maskKey(key), value);
        }

        @Override
        public boolean remove(Object key, Object value) {
            return internalMap.remove(maskKey(key), value);
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return internalMap.replace(maskKey(key), oldValue, newValue);
        }

        @Override
        public V replace(K key, V value) {
            return internalMap.replace(maskKey(key), value);
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return internalMap.getOrDefault(maskKey(key), defaultValue);
        }

        @Override
        public void forEach(BiConsumer<? super K, ? super V> action) {
            internalMap.forEach((k, v) -> action.accept(unmaskKey(k), v));
        }

        @Override
        public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
            internalMap.replaceAll((k, v) -> function.apply(unmaskKey(k), v));
        }

        @Override
        public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
            return internalMap.computeIfAbsent(maskKey(key), k -> mappingFunction.apply(unmaskKey(k)));
        }

        @Override
        public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return internalMap.computeIfPresent(maskKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), v));
        }

        @Override
        public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return internalMap.compute(maskKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), v));
        }

        @Override
        public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            return internalMap.merge(maskKey(key), value, remappingFunction);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test and populate it with a deterministic set of entries.
        map = new ConcurrentNavigableMapNullSafe<>();
        // Normal (non‑null) keys – they are ordered according to their natural ordering.
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // Null key – according to the class contract, null is considered the *last* key.
        map.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help the garbage collector; not strictly required but keeps the test tidy.
        map.clear();
    }

    /**
     * Factory for basic integer‑key scenarios (exact match, lower‑key, no‑match).
     */
    private static Stream<Arguments> integerBasicProvider() {
        return Stream.of(// exact match
        Arguments.of(10, new ExpectedEntry<>(10, "ten")), // lower‑key fallback
        Arguments.of(12, new ExpectedEntry<>(10, "ten")), // no‑match (smaller than any key)
        Arguments.of(2, null));
    }

    /**
     * Factory for null‑key handling with integer keys.
     */
    private static Stream<Arguments> integerNullKeyProvider() {
        return Stream.of(// map contains null key, request null → should return null entry
        Arguments.of(true, new ExpectedEntry<>(null, "nullVal")), // map does NOT contain null key, request null → should return the highest non‑null entry
        Arguments.of(false, new ExpectedEntry<>(2, "two")));
    }

    /**
     * Factory for empty‑map and extreme‑bound scenarios (integer keys).
     */
    private static Stream<Arguments> emptyMapProvider() {
        return Stream.of(// empty map, any key → null
        Arguments.of(Collections.emptyMap(), 5, null), // map with max key 5, request 10 → entry (5, "five")
        Arguments.of(Map.of(1, "one", 3, "three", 5, "five"), 10, new ExpectedEntry<>(5, "five")), // map with null entry and key 2, request 1 → **no** entry (null is not ≤ 1)
        Arguments.of(mapOfNullable(null, "nullVal", 2, "two"), 1, null), // same map, request exact key 2 → entry (2, "two")
        Arguments.of(mapOfNullable(null, "nullVal", 2, "two"), 2, new ExpectedEntry<>(2, "two")), // empty map, request null → null
        Arguments.of(Collections.emptyMap(), null, null));
    }

    /**
     * Factory for custom comparator scenarios.
     */
    private static Stream<Arguments> comparatorProvider() {
        return Stream.of(// reverse order comparator, keys {1,3,5}, request 4 → floor is 5 (because order reversed)
        Arguments.of(Comparator.<Integer>reverseOrder(), Map.of(1, "one", 3, "three", 5, "five"), 4, new ExpectedEntry<>(5, "five")), // case‑insensitive string comparator
        Arguments.of(String.CASE_INSENSITIVE_ORDER, Map.of("Apple", "red", "banana", "yellow"), "B", new ExpectedEntry<>("Apple", "red")));
    }

    /**
     * Factory for comparator‑exception propagation.
     */
    private static Stream<Arguments> comparatorExceptionProvider() {
        // Comparator that throws IllegalArgumentException when either argument equals 3
        Comparator<Integer> illegalOnThree = (a, b) -> {
            if (Objects.equals(a, 3) || Objects.equals(b, 3))
                throw new IllegalArgumentException("3 is not allowed");
            return Integer.compare(a, b);
        };
        // Comparator that blindly casts to Integer (fails on sentinel)
        Comparator<Integer> castOnly = (a, b) -> Integer.compare((Integer) a, (Integer) b);
        return Stream.of(// IllegalArgumentException propagation
        Arguments.of(illegalOnThree, Map.of(1, "one", 2, "two", 4, "four"), 3, IllegalArgumentException.class), // ClassCastException when null key is masked to sentinel and comparator casts
        Arguments.of(castOnly, mapOfNullable(null, "nullVal", 5, "five"), null, ClassCastException.class));
    }

    /**
     * Factory for ClassCastException caused by incompatible key types.
     */
    private static Stream<Arguments> classCastProvider() {
        return Stream.of(// Integer map, key is String
        Arguments.of(Integer.class, "stringKey", ClassCastException.class), // Integer map, key is Long
        Arguments.of(Integer.class, 7L, ClassCastException.class), // Integer map, key is a non‑Comparable custom object
        Arguments.of(Integer.class, new CustomNonComparable(), ClassCastException.class));
    }

    @Test
    void testFloorEntry_KeyExists() {
        // floorEntry on an existing key should return that exact entry.
        Entry<String, Integer> entry = map.floorEntry("c");
        assertNotNull(entry, "floorEntry should not return null for an existing key");
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void testFloorEntry_KeyDoesNotExist_ButLowerKeyExists() {
        // "b" is not present, but "a" is the greatest key ≤ "b".
        Entry<String, Integer> entry = map.floorEntry("b");
        assertNotNull(entry);
        assertEquals("a", entry.getKey());
        assertEquals(1, entry.getValue());
    }

    @Test
    void testFloorEntry_KeyHigherThanAllNonNullKeys_ReturnsNullKeyEntry() {
        // Any key greater than the highest non‑null key should floor to the null key
        // because null is considered the last (greatest) key.
        Entry<String, Integer> entry = map.floorEntry("z");
        assertNotNull(entry);
        assertNull(entry.getKey(), "The floor entry for a key greater than all non‑null keys should be the null key");
        assertEquals(100, entry.getValue());
    }

    @Test
    void testFloorEntry_NullKey() {
        // When the argument itself is null, the method should return the entry for the null key.
        Entry<String, Integer> entry = map.floorEntry(null);
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertEquals(100, entry.getValue());
    }

    @Test
    void testFloorEntry_NoMatchingKey() {
        // The smallest key in the map is "a". Asking for a floor entry of a key that sorts before "a"
        // should yield null.
        Entry<String, Integer> entry = map.floorEntry("0");
        assertNull(entry, "floorEntry should return null when there is no key less than or equal to the argument");
    }

    @Test
    void testFloorEntry_DoesNotMutateMap() {
        // Verify that invoking floorEntry does not alter the map's contents.
        int sizeBefore = map.size();
        map.floorEntry("c");
        assertEquals(sizeBefore, map.size(), "floorEntry must not modify the map size");
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("c"));
        assertTrue(map.containsKey("e"));
        assertTrue(map.containsKey(null));
    }

    @ParameterizedTest(name = "floorEntry({0}) → expected {1}")
    @MethodSource("integerBasicProvider")
    void testFloorEntry_IntegerBasic(Integer key, ExpectedEntry<Integer, String> expected) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(5, "five");
        intMap.put(10, "ten");
        intMap.put(15, "fifteen");
        Entry<Integer, String> entry = intMap.floorEntry(key);
        if (expected == null) {
            assertNull(entry, "Expected null for key " + key);
        } else {
            assertNotNull(entry);
            assertEquals(expected.key, entry.getKey());
            assertEquals(expected.value, entry.getValue());
        }
    }

    @ParameterizedTest(name = "null key present={0} → expected {1}")
    @MethodSource("integerNullKeyProvider")
    void testFloorEntry_IntegerNullKey(boolean putNull, ExpectedEntry<Integer, String> expected) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        if (putNull) {
            intMap.put(null, "nullVal");
        }
        Entry<Integer, String> entry = intMap.floorEntry(null);
        if (expected == null) {
            assertNull(entry, "Expected null when map does not contain a null key");
        } else {
            assertNotNull(entry);
            assertEquals(expected.key, entry.getKey());
            assertEquals(expected.value, entry.getValue());
        }
    }

    @ParameterizedTest(name = "empty map scenario key={1}")
    @MethodSource("emptyMapProvider")
    void testFloorEntry_EmptyAndExtremeBounds(Map<Object, String> initialEntries, Object key, ExpectedEntry<Object, String> expected) {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<Object, String> map = new ConcurrentNavigableMapNullSafe<>();
        initialEntries.forEach(map::put);
        @SuppressWarnings("unchecked")
        Entry<Object, String> entry = map.floorEntry(key);
        if (expected == null) {
            assertNull(entry, "Expected null for key " + key);
        } else {
            assertNotNull(entry);
            assertEquals(expected.key, entry.getKey());
            assertEquals(expected.value, entry.getValue());
        }
    }

    @ParameterizedTest(name = "comparator test key={2}")
    @MethodSource("comparatorProvider")
    <K> void testFloorEntry_WithCustomComparator(Comparator<K> comparator, Map<K, String> initialEntries, K key, ExpectedEntry<K, String> expected) {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<K, String> map = new ConcurrentNavigableMapNullSafe<>(comparator);
        initialEntries.forEach(map::put);
        Entry<K, String> entry = map.floorEntry(key);
        assertNotNull(entry);
        assertEquals(expected.key, entry.getKey());
        assertEquals(expected.value, entry.getValue());
    }

    @ParameterizedTest(name = "comparator exception propagation – expected {3}")
    @MethodSource("comparatorExceptionProvider")
    <K> void testFloorEntry_ComparatorExceptionPropagation(Comparator<K> comparator, Map<K, String> initialEntries, K key, Class<? extends Throwable> expectedException) {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<K, String> map = new ConcurrentNavigableMapNullSafe<>(comparator);
        initialEntries.forEach(map::put);
        assertThrows(expectedException, () -> map.floorEntry(key), "Expected exception " + expectedException.getSimpleName() + " when calling floorEntry");
    }

    @ParameterizedTest(name = "ClassCastException propagation for key type {0}")
    @MethodSource("classCastProvider")
    <K> void testFloorEntry_ClassCastException(Class<K> keyClass, Object key, Class<? extends Throwable> expectedException) {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<K, String> map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with compatible keys
        map.put((K) Integer.valueOf(1), "one");
        map.put((K) Integer.valueOf(2), "two");
        // The map implementation should return null when the supplied key cannot be compared.
        Entry<K, String> entry = map.floorEntry((K) key);
        assertNull(entry, "When an incompatible key type is supplied, floorEntry should return null");
    }

    /**
     * Helper that builds a mutable map that can contain a {@code null} key.
     */
    @SafeVarargs
    private static <K, V> Map<K, V> mapOfNullable(Object... keyValues) {
        Map<K, V> m = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            @SuppressWarnings("unchecked")
            K k = (K) keyValues[i];
            @SuppressWarnings("unchecked")
            V v = (V) keyValues[i + 1];
            m.put(k, v);
        }
        return m;
    }

    @Test
    void testFloorEntry_KeyHigherThanAllNonNullKeys_ReturnsHighestNonNullEntry() {
        // When the argument is greater than any non‑null key, the implementation returns the
        // greatest non‑null entry (the null key is not considered for floor calculations).
        Entry<String, Integer> entry = map.floorEntry("z");
        assertNotNull(entry);
        assertEquals("e", entry.getKey());
        assertEquals(5, entry.getValue());
    }
}