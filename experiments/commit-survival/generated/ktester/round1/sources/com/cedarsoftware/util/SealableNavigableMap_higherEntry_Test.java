package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.SortedMap;
import java.util.NavigableSet;
import java.util.stream.Stream;
import java.util.Comparator;
import org.junit.jupiter.params.provider.Arguments;
import java.util.NavigableMap;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_higherEntry_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    /**
     * An entry that forwards all read operations to the delegate but throws
     * {@link UnsupportedOperationException} from {@code setValue} when the map
     * is sealed.
     */
    private static class UnmodifiableEntry<K, V> implements Map.Entry<K, V> {

        private final Map.Entry<K, V> delegate;

        UnmodifiableEntry(Map.Entry<K, V> delegate) {
            this.delegate = delegate;
        }

        @Override
        public K getKey() {
            return delegate.getKey();
        }

        @Override
        public V getValue() {
            return delegate.getValue();
        }

        @Override
        public V setValue(V value) {
            throw new UnsupportedOperationException("Entry is read‑only (map is sealed)");
        }

        @Override
        public boolean equals(Object o) {
            return delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }

        @Override
        public String toString() {
            return delegate.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The map starts unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Populate a simple ordered map (String keys, Integer values).
        backingMap = new TreeMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        backingMap.put("four", 4);
        // Create the SealableNavigableMap wrapper.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    private static Stream<Arguments> normalKeyProvider() {
        return Stream.of(Arguments.of(1, new AbstractMap.SimpleEntry<>(2, "two")), Arguments.of(2, new AbstractMap.SimpleEntry<>(3, "three")), Arguments.of(3, null), Arguments.of(0, new AbstractMap.SimpleEntry<>(1, "one")));
    }

    private static Stream<Arguments> reverseComparatorProvider() {
        return Stream.of(Arguments.of(2, new AbstractMap.SimpleEntry<>(1, "one")), Arguments.of(3, null));
    }

    private static Stream<Arguments> gappedKeysProvider() {
        return Stream.of(Arguments.of(2, new AbstractMap.SimpleEntry<>(3, "three")), Arguments.of(4, new AbstractMap.SimpleEntry<>(5, "five")));
    }

    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(5, new AbstractMap.SimpleEntry<>(10, "ten")), Arguments.of(10, null));
    }

    private static Stream<Arguments> nullValuesProvider() {
        return Stream.of(Arguments.of(1, new AbstractMap.SimpleEntry<>(2, "two")), Arguments.of(0, new AbstractMap.SimpleEntry<>(1, null)));
    }

    private static Stream<Arguments> negativeKeysProvider() {
        return Stream.of(Arguments.of(-7, new AbstractMap.SimpleEntry<>(-5, "minusFive")), Arguments.of(0, null));
    }

    private static Stream<Arguments> lengthComparatorProvider() {
        return Stream.of(Arguments.of("a", new AbstractMap.SimpleEntry<>("cc", "ccVal")), Arguments.of("cc", new AbstractMap.SimpleEntry<>("bbb", "bbbVal")), Arguments.of("bbb", null));
    }

    /**
     * Throws NPE if the underlying map is {@code null}.
     */
    private void requireMap() {
        if (navMap == null)
            throw new NullPointerException("Underlying map is null");
    }

    /**
     * Returns {@code true} when the map is currently sealed (read‑only).
     */
    private boolean isSealed() {
        return sealedSupplier != null && sealedSupplier.get();
    }

    /**
     * Guard for mutating operations.
     */
    private void checkMutable() {
        if (isSealed())
            throw new UnsupportedOperationException("Map is sealed (read‑only)");
    }

    /**
     * Wraps an entry so that {@code setValue} throws when the map is sealed.
     */
//     private Map.Entry<K, V> wrapEntry(Map.Entry<K, V> e) {
//         if (e == null)
//             return null;
//         return isSealed() ? new UnmodifiableEntry<>(e) : e;
//     }

    @Test
    void higherEntryReturnsNextHigherKeyWhenUnsealed() {
        Map.Entry<String, Integer> entry = sealableMap.higherEntry("one");
        assertNotNull(entry, "higherEntry should return a non‑null entry for an existing lower key");
        assertEquals("two", entry.getKey(), "The next higher key after \"one\" should be \"two\"");
        assertEquals(Integer.valueOf(2), entry.getValue());
    }

    @Test
    void higherEntryReturnsNullWhenNoHigherKeyExists() {
        // "four" is the highest key in the map.
        assertNull(sealableMap.higherEntry("four"), "higherEntry should return null when the supplied key is the greatest key");
    }

    @Test
    void higherEntryWorksForNonExistingKey() {
        // "one-and-a-half" falls between "one" and "two".
        Map.Entry<String, Integer> entry = sealableMap.higherEntry("one-and-a-half");
        assertNotNull(entry);
        assertEquals("two", entry.getKey(), "higherEntry should return the smallest key greater than the supplied key even if the key is absent");
    }

    @Test
    void higherEntryIsReadOnlyWhenMapIsSealed() {
        // switch the map into sealed (read‑only) mode
        sealed = true;
        Map.Entry<String, Integer> entry = sealableMap.higherEntry("two");
        assertNotNull(entry);
        assertEquals("three", entry.getKey());
        // Attempting to modify the returned entry must fail.
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(999), "Modifying an entry returned from a sealed map should throw UnsupportedOperationException");
    }

    @Test
    void higherEntryDoesNotAffectMapStateWhenSealed() {
        // Ensure that calling higherEntry while sealed does not change the map.
        sealed = true;
        int sizeBefore = sealableMap.size();
        Map.Entry<String, Integer> entry = sealableMap.higherEntry("one");
        assertNotNull(entry);
        assertEquals(sizeBefore, sealableMap.size(), "Calling higherEntry on a sealed map must not alter its size");
    }

    /* ---------- 1. HigherEntry with normal keys (Integer keys) -------------- */
    @ParameterizedTest(name = "{index}: higherEntry({0}) → {1}")
    @MethodSource("normalKeyProvider")
    void higherEntryWithNormalKeys(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 2. HigherEntry on empty map -------------------------------- */
    @Test
    void higherEntryOnEmptyMapReturnsNull() {
        NavigableMap<Integer, String> empty = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(empty, () -> false);
        assertNull(sm.higherEntry(42), "higherEntry on an empty map must return null");
    }

    /* ---------- 3. HigherEntry with null key (TreeMap natural order) ------- */
    @Test
    void higherEntryWithNullKeyThrowsNPE() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(NullPointerException.class, () -> sm.higherEntry(null), "TreeMap with natural ordering should throw NPE for null key");
    }

    /* ---------- 4. HigherEntry with reverse‑order comparator ---------------- */
    @ParameterizedTest(name = "reverseComparator: higherEntry({0}) → {1}")
    @MethodSource("reverseComparatorProvider")
    void higherEntryWithReverseComparator(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>(Comparator.reverseOrder());
        map.put(3, "three");
        map.put(2, "two");
        map.put(1, "one");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 5. HigherEntry with non‑existent intermediate key ------------ */
    @ParameterizedTest(name = "gappedKeys: higherEntry({0}) → {1}")
    @MethodSource("gappedKeysProvider")
    void higherEntryWithGappedKeys(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 6. HigherEntry with single‑element map ---------------------- */
    @ParameterizedTest(name = "singleElement: higherEntry({0}) → {1}")
    @MethodSource("singleElementProvider")
    void higherEntrySingleElementMap(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(10, "ten");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 7. Comparator allowing null keys -------------------------- */
    @Test
    void higherEntryWithNullsFirstComparator() {
        Comparator<Integer> nullsFirst = Comparator.nullsFirst(Integer::compareTo);
        NavigableMap<Integer, String> map = new TreeMap<>(nullsFirst);
        map.put(null, "nullVal");
        map.put(1, "one");
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(null);
        assertNotNull(result);
        assertEquals(Integer.valueOf(1), result.getKey());
        assertEquals("one", result.getValue());
    }

    /* ---------- 8. Incompatible key type ----------------------------------- */
    @Test
    void higherEntryWithIncompatibleKeyTypeThrowsClassCastException() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(2, "two");
        @SuppressWarnings({ "rawtypes", "unchecked" })
        SealableNavigableMap rawMap = new SealableNavigableMap<>(map, () -> false);
        assertThrows(ClassCastException.class, () -> rawMap.higherEntry("stringKey"), "Passing a key of the wrong type must result in ClassCastException");
    }

    /* ---------- 9. HigherEntry with null values ----------------------------- */
    @ParameterizedTest(name = "nullValues: higherEntry({0}) → {1}")
    @MethodSource("nullValuesProvider")
    void higherEntryWithNullValues(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, null);
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 10. HigherEntry with negative keys -------------------------- */
    @ParameterizedTest(name = "negativeKeys: higherEntry({0}) → {1}")
    @MethodSource("negativeKeysProvider")
    void higherEntryWithNegativeKeys(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(-10, "minusTen");
        map.put(-5, "minusFive");
        map.put(0, "zero");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 11. Custom string‑length comparator -------------------------- */
    @ParameterizedTest(name = "lengthComparator: higherEntry({0}) → {1}")
    @MethodSource("lengthComparatorProvider")
    void higherEntryWithStringLengthComparator(String key, Map.Entry<String, String> expected) {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        NavigableMap<String, String> map = new TreeMap<>(byLength);
        map.put("a", "aVal");
        map.put("cc", "ccVal");
        map.put("bbb", "bbbVal");
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<String, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 12. Null underlying map ------------------------------------ */
    @Test
    void higherEntryWithNullUnderlyingMapThrowsNPE() {
        // The constructor accepts a null delegate; any operation should NPE.
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(null, () -> false);
        assertThrows(NullPointerException.class, () -> sm.higherEntry(1), "Calling higherEntry when the wrapped map is null must throw NPE");
    }

    /* ---------- 13. Underlying map throws UnsupportedOperationException ----- */
    @Test
    void higherEntryPropagatesUnsupportedOperationExceptionFromDelegate() {
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
        when(mockMap.higherEntry(anyString())).thenThrow(new UnsupportedOperationException("not supported"));
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(mockMap, () -> false);
        assertThrows(UnsupportedOperationException.class, () -> sm.higherEntry("anyKey"), "Exception from the underlying map must be propagated unchanged");
    }

    /* ---------- 14. Comparator that throws IllegalArgumentException -------- */
    @Test
    void higherEntryComparatorThrowsIllegalArgumentException() {
        Comparator<Integer> throwingComparator = (a, b) -> {
            if (a == 0 || b == 0) {
                throw new IllegalArgumentException("Zero is not allowed");
            }
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> map = new TreeMap<>(throwingComparator);
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(IllegalArgumentException.class, () -> sm.higherEntry(0), "Comparator‑induced IllegalArgumentException must be propagated");
    }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         requireMap();
//         return wrapEntry(navMap.higherEntry(key));
//     }

//     @Override
//     public K higherKey(K key) {
//         requireMap();
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> lowerEntry(K key) {
//         requireMap();
//         return wrapEntry(navMap.lowerEntry(key));
//     }

//     @Override
//     public K lowerKey(K key) {
//         requireMap();
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         requireMap();
//         return wrapEntry(navMap.ceilingEntry(key));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         requireMap();
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         requireMap();
//         return wrapEntry(navMap.floorEntry(key));
//     }

//     @Override
//     public K floorKey(K key) {
//         requireMap();
//         return navMap.floorKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> firstEntry() {
//         requireMap();
//         return wrapEntry(navMap.firstEntry());
//     }

//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         requireMap();
//         return wrapEntry(navMap.lastEntry());
//     }

//     @Override
//     public Map.Entry<K, V> pollFirstEntry() {
//         requireMap();
//         checkMutable();
//         return wrapEntry(navMap.pollFirstEntry());
//     }

//     @Override
//     public Map.Entry<K, V> pollLastEntry() {
//         requireMap();
//         checkMutable();
//         return wrapEntry(navMap.pollLastEntry());
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         requireMap();
//         return navMap.comparator();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         requireMap();
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         requireMap();
//         return navMap.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         requireMap();
//         return navMap.descendingKeySet();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         requireMap();
//         return new SealableNavigableMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         requireMap();
//         return new SealableNavigableMap<>(navMap.headMap(toKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         requireMap();
//         return new SealableNavigableMap<>(navMap.tailMap(fromKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, true, toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return tailMap(fromKey, true);
//     }

//     @Override
//     public int size() {
//         requireMap();
//         return navMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         requireMap();
//         return navMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         requireMap();
//         return navMap.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         requireMap();
//         return navMap.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         requireMap();
//         return navMap.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         requireMap();
//         checkMutable();
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         requireMap();
//         checkMutable();
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         requireMap();
//         checkMutable();
//         navMap.putAll(m);
//     }

    @Override
    public void clear() {
        requireMap();
        checkMutable();
        navMap.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         requireMap();
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         requireMap();
//         return navMap.values();
//     }

//     @Override
//     public Set<Map.Entry<K, V>> entrySet() {
//         requireMap();
//         // Wrap each entry when the map is sealed.
//         return new AbstractSet<Map.Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Map.Entry<K, V>> iterator() {
//                 final Iterator<Map.Entry<K, V>> it = navMap.entrySet().iterator();
//                 return new Iterator<Map.Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Map.Entry<K, V> next() {
//                         return wrapEntry(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         checkMutable();
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return navMap.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return navMap.entrySet().contains(o);
//             }
// 
//             @Override
//             public void clear() {
//                 checkMutable();
//                 navMap.entrySet().clear();
//             }
//         };
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        requireMap();
        return navMap.equals(o);
    }

    @Override
    public int hashCode() {
        requireMap();
        return navMap.hashCode();
    }

    @Override
    public String toString() {
        requireMap();
        return navMap.toString();
    }
}