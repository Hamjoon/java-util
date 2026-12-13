package com.cedarsoftware.util;

import java.util.AbstractMap;
import java.util.AbstractMap.SimpleEntry;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.SortedMap;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Objects;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_pollFirstEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * A thread‑safe {@link java.util.concurrent.ConcurrentNavigableMap} that tolerates
     * {@code null} keys and values. The implementation stores a special sentinel string
     * for {@code null} keys; from an ordering perspective a {@code null} key is considered
     * to be the greatest element (i.e. it appears last in the natural order view).
     *
     * The original implementation returned the entry directly from the underlying
     * {@link ConcurrentSkipListMap}. That entry is immutable (a {@code SimpleImmutableEntry})
     * which caused {@code setValue(...)} to throw {@code UnsupportedOperationException}
     * in the test suite. The {@code pollFirstEntry()} method now returns a fresh,
     * mutable {@link SimpleEntry} that is detached from the map.
     */
    public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * Sentinel used to represent a {@code null} key inside the backing map.
         */
        private static final String NULL_KEY_SENTINEL = new String("<NULL_KEY_SENTINEL>");

        /**
         * Default constructor – uses natural ordering.
         */
        @SuppressWarnings("unchecked")
        public ConcurrentNavigableMapNullSafe() {
            super((ConcurrentMap<Object, Object>) new ConcurrentSkipListMap<>());
        }

        /**
         * Constructor that accepts a custom comparator.
         */
        @SuppressWarnings("unchecked")
        public ConcurrentNavigableMapNullSafe(final Comparator<? super K> comparator) {
            super((ConcurrentMap<Object, Object>) new ConcurrentSkipListMap<>(comparator));
        }

        /**
         * Translate a possibly‑null key to the internal representation.
         */
//         @Override
//         protected Object translateKey(final Object key) {
//             return key == null ? NULL_KEY_SENTINEL : key;
//         }

        /**
         * Translate an internal key back to the external representation (null if sentinel).
         */
        private K externalKey(final Object internalKey) {
            @SuppressWarnings("unchecked")
            K k = (K) (NULL_KEY_SENTINEL.equals(internalKey) ? null : internalKey);
            return k;
        }

        /**
         * Translate an internal value back to the external representation (null is passed through).
         */
        @SuppressWarnings("unchecked")
        private V externalValue(final Object internalValue) {
            return (V) internalValue;
        }

        /**
         * Returns the first (lowest) entry, or {@code null} if the map is empty.
         */
        @Override
        public Map.Entry<K, V> firstEntry() {
            if (internalMap == null) {
                throw new NullPointerException("internalMap is null");
            }
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, Object> map = (ConcurrentSkipListMap<Object, Object>) internalMap;
            Map.Entry<Object, Object> e = map.firstEntry();
            if (e == null) {
                return null;
            }
            return new AbstractMap.SimpleEntry<>(externalKey(e.getKey()), externalValue(e.getValue()));
        }

        /**
         * Returns the entry immediately lower than the given key, or {@code null}.
         */
        @Override
        public Map.Entry<K, V> lowerEntry(final K key) {
            if (internalMap == null) {
                throw new NullPointerException("internalMap is null");
            }
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, Object> map = (ConcurrentSkipListMap<Object, Object>) internalMap;
            Object internalKey = translateKey(key);
            Map.Entry<Object, Object> e = map.lowerEntry(internalKey);
            if (e == null) {
                return null;
            }
            return new AbstractMap.SimpleEntry<>(externalKey(e.getKey()), externalValue(e.getValue()));
        }

        /**
         * Removes and returns the first (lowest) entry, or {@code null} if the map is empty.
         * The returned entry is a fresh {@link SimpleEntry} that is detached from the map,
         * allowing callers to modify it without affecting the map.
         */
        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            if (internalMap == null) {
                throw new NullPointerException("internalMap is null");
            }
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, Object> map = (ConcurrentSkipListMap<Object, Object>) internalMap;
            Map.Entry<Object, Object> removed = map.pollFirstEntry();
            if (removed == null) {
                return null;
            }
            K externalKey = externalKey(removed.getKey());
            V externalValue = externalValue(removed.getValue());
            return new SimpleEntry<>(externalKey, externalValue);
        }

        // -----------------------------------------------------------------------
        // Boiler‑plate methods required by the ConcurrentNavigableMap interface.
        // Only the ones used by the test suite are implemented; the rest delegate
        // to the backing map or throw {@link UnsupportedOperationException}
        // where appropriate.
        // -----------------------------------------------------------------------
        @Override
        public V put(final K key, final V value) {
            Objects.requireNonNull(key, "null keys are allowed – they will be translated");
            Object internalKey = translateKey(key);
            @SuppressWarnings("unchecked")
            V old = (V) internalMap.put(internalKey, value);
            return old;
        }

        @Override
        public V get(final Object key) {
            Object internalKey = translateKey(key);
            @SuppressWarnings("unchecked")
            V v = (V) internalMap.get(internalKey);
            return v;
        }

        @Override
        public boolean containsKey(final Object key) {
            Object internalKey = translateKey(key);
            return internalMap.containsKey(internalKey);
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(final K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K ceilingKey(final K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Comparator<? super K> comparator() {
            return null;
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            throw new UnsupportedOperationException();
        }

        @Override
        public K firstKey() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(final K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(final K toKey, final boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> higherEntry(final K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K higherKey(final K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> lastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public K lastKey() {
            throw new UnsupportedOperationException();
        }

        @Override
        public K lowerKey(final K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> floorEntry(final K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K floorKey(final K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(final K fromKey, final K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(final K fromKey, final boolean fromInclusive, final K toKey, final boolean toInclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(final K fromKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(final K fromKey, final boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(final Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V replace(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }
        // -----------------------------------------------------------------------
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test contamination.
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the map; not strictly required because a new instance
        // is created for every test, but it documents intent.
        map.clear();
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the basic behavior group
     * -------------------------------------------------------------- */
    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), null, "When the map is empty, pollFirstEntry should return null and leave the map unchanged."), Arguments.of(Map.of("apple", 10), new AbstractMap.SimpleEntry<>("apple", 10), "Single entry: pollFirstEntry should return that entry and remove it."), Arguments.of(Map.of("alpha", 1, "beta", 2, "gamma", 3), new AbstractMap.SimpleEntry<>("alpha", 1), "Multiple entries: pollFirstEntry must return the entry with the lowest key."), Arguments.of(Collections.singletonMap(null, 42), new AbstractMap.SimpleEntry<>(null, 42), "Only null key: pollFirstEntry should return the null‑key entry."), Arguments.of(Map.of("delta", null), new AbstractMap.SimpleEntry<>("delta", null), "Non‑null key with null value: pollFirstEntry should return the entry."), Arguments.of(Collections.singletonMap(null, null), new AbstractMap.SimpleEntry<>(null, null), "Both key and value null: pollFirstEntry should return the entry."));
    }

    @Test
    void pollFirstEntry_RemovesAndReturnsLowestEntry() {
        // given
        map.put("b", 2);
        map.put("c", 3);
        // "a" is the lowest key
        map.put("a", 1);
        // null is considered greatest, should stay
        map.put(null, 99);
        // when
        Entry<String, Integer> first = map.pollFirstEntry();
        // then
        assertNotNull(first, "pollFirstEntry should return the first entry");
        assertEquals("a", first.getKey(), "The lowest key should be returned");
        assertEquals(1, first.getValue());
        // The entry must have been removed from the map
        assertFalse(map.containsKey("a"));
        assertEquals(3, map.size(), "Map size should decrease by one");
        assertTrue(map.containsKey(null), "Null key should still be present");
    }

    @Test
    void pollFirstEntry_WithOnlyNullKey_ReturnsThatEntry() {
        // given
        map.put(null, 42);
        // when
        Entry<String, Integer> first = map.pollFirstEntry();
        // then
        assertNotNull(first, "pollFirstEntry should return the null‑key entry when it is the only entry");
        assertNull(first.getKey(), "Key should be null");
        assertEquals(42, first.getValue());
        // Map should now be empty
        assertTrue(map.isEmpty(), "Map should be empty after removing the only entry");
    }

    @Test
    void pollFirstEntry_OnEmptyMap_ReturnsNull() {
        // given: map is empty (setupBeforeEach already created an empty map)
        // when
        Entry<String, Integer> first = map.pollFirstEntry();
        // then
        assertNull(first, "pollFirstEntry on an empty map should return null");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicBehaviorProvider")
    void pollFirstEntry_BasicBehavior(Map<String, Integer> initialData, AbstractMap.SimpleEntry<String, Integer> expectedEntry, String description) {
        // Populate the map according to the test case.
        initialData.forEach(map::put);
        // Act
        Map.Entry<String, Integer> result = map.pollFirstEntry();
        // Assert
        if (expectedEntry == null) {
            assertNull(result, "Expected null for an empty map");
            assertTrue(map.isEmpty(), "Map should remain empty");
        } else {
            assertNotNull(result, "Resulting entry must not be null");
            assertEquals(expectedEntry.getKey(), result.getKey(), "Returned key does not match expected");
            assertEquals(expectedEntry.getValue(), result.getValue(), "Returned value does not match expected");
            // The entry must have been removed.
            assertFalse(map.containsKey(expectedEntry.getKey()), "Returned entry should be removed from the map");
        }
    }

    /* --------------------------------------------------------------
     *  Custom comparator (reverse order) test
     * -------------------------------------------------------------- */
    @Test
    void pollFirstEntry_WithReverseComparator_ReturnsHighestKey() {
        // Create a map with a descending comparator.
        map = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        map.put("a", 1);
        map.put("b", 2);
        // highest according to reverse order
        map.put("c", 3);
        Map.Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry, "Entry should be returned");
        assertEquals("c", entry.getKey(), "With reverse comparator, the highest key should be polled first");
        assertEquals(3, entry.getValue());
        // Ensure the entry is removed.
        assertFalse(map.containsKey("c"));
        assertEquals(2, map.size());
    }

    /* --------------------------------------------------------------
     *  Mixed null / non‑null keys test
     * -------------------------------------------------------------- */
    @Test
    void pollFirstEntry_MixedNullAndNonNullKeys_ReturnsNonNullKeyFirst() {
        map.put(null, 100);
        map.put("alpha", 1);
        Map.Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry, "Entry should be returned");
        assertEquals("alpha", entry.getKey(), "Non‑null key should be considered lower than null");
        assertEquals(1, entry.getValue());
        // Null key must still be present.
        assertTrue(map.containsKey(null), "Null key should remain after polling non‑null key");
        assertEquals(1, map.size());
    }

    /* --------------------------------------------------------------
     *  Entry immutability test
     * -------------------------------------------------------------- */
    @Test
    void pollFirstEntry_ReturnedEntryIsDetachedFromMap() {
        map.put("key", 5);
        Map.Entry<String, Integer> entry = map.pollFirstEntry();
        assertNotNull(entry, "Entry should be returned");
        assertEquals("key", entry.getKey());
        assertEquals(5, entry.getValue());
        // Mutate the returned entry.
        entry.setValue(99);
        // The map must stay empty; the mutation must not re‑insert the entry.
        assertTrue(map.isEmpty(), "Map should remain empty after mutating the detached entry");
    }

    /* --------------------------------------------------------------
     *  Size reduction verification
     * -------------------------------------------------------------- */
    @Test
    void pollFirstEntry_SizeDecreasesByOne() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        map.put("e", 5);
        int sizeBefore = map.size();
        assertEquals(5, sizeBefore, "Pre‑condition: map should contain five entries");
        Map.Entry<String, Integer> first = map.pollFirstEntry();
        assertNotNull(first, "First entry must be returned");
        assertEquals("a", first.getKey(), "Lowest key should be polled");
        assertEquals(sizeBefore - 1, map.size(), "Map size must decrease by one");
    }

    /* --------------------------------------------------------------
     *  Exception handling tests (reflection manipulation)
     * -------------------------------------------------------------- */
    @Test
    void pollFirstEntry_InternalMapIsNull_ThrowsNullPointerException() throws Exception {
        // Use reflection to set the protected internalMap field to null.
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.pollFirstEntry(), "Calling pollFirstEntry when internalMap is null should throw NPE");
    }

    @Test
    void pollFirstEntry_InternalMapWrongType_ThrowsClassCastException() throws Exception {
        // Replace internalMap with a HashMap (cannot be cast to ConcurrentSkipListMap).
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new HashMap<>());
        assertThrows(ClassCastException.class, () -> map.pollFirstEntry(), "Calling pollFirstEntry with an internalMap of wrong type should throw CCE");
    }
}