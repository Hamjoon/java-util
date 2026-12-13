package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.ArrayList;
import java.util.NavigableMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_subMap_2_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private static final Object NULL_SENTINEL = new Object();

//     private final ConcurrentSkipListMap<Object, V> delegate;

//     private static final class NullAwareComparator<T> implements Comparator<T> {

//         @SuppressWarnings("unchecked")
//         @Override
//         public int compare(T o1, T o2) {
//             if (o1 == o2)
//                 return 0;
//             if (o1 == NULL_SENTINEL)
//                 return 1;
//             if (o2 == NULL_SENTINEL)
//                 return -1;
//             return ((Comparable<T>) o1).compareTo(o2);
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is considered last.
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    private static ConcurrentNavigableMapNullSafe<Integer, String> createIntegerMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        intMap.put(5, "five");
        // null key is allowed and considered last
        intMap.put(null, "null");
        return intMap;
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// from 2 (inclusive) to 5 (exclusive) → [2,3,4]
        Arguments.of(2, 5, List.of(2, 3, 4), null), // from 2 to 2 → empty list
        Arguments.of(2, 2, List.of(), null), // from 5 to 2 → IllegalArgumentException
        Arguments.of(5, 2, null, IllegalArgumentException.class));
    }

    private static Stream<Arguments> nonExistentLowerBoundaryProvider() {
        return Stream.of(// from 0 (non‑existent) to 3 → should start at 1 and include 1,2
        Arguments.of(0, 3, List.of(1, 2)));
    }

    private static Stream<Arguments> nullArgumentsProvider() {
        return Stream.of(Arguments.of(null, 5, NullPointerException.class), Arguments.of(2, null, NullPointerException.class), Arguments.of(null, null, NullPointerException.class));
    }

    private static Stream<Arguments> incompatibleKeyTypesProvider() {
        return Stream.of(// Map expects Integer, we pass Strings → ClassCastException
        Arguments.of("a", "z", ClassCastException.class), // Mixed types: Integer and String → ClassCastException
        Arguments.of(1, "z", ClassCastException.class));
    }

    private Object maskNullKey(Object key) {
        return key == null ? NULL_SENTINEL : key;
    }

//     private Map.Entry<K, V> unmaskEntry(Map.Entry<Object, V> e) {
//         if (e == null)
//             return null;
//         return new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

    @Test
    void testSubMapBasicRange() {
        // subMap from "a" (inclusive) to "c" (exclusive) should contain "a" and "b"
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", "c");
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertEquals(1, sub.get("a"));
        assertEquals(2, sub.get("b"));
    }

    @Test
    void testSubMapReflectsParentChanges() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", "c");
        // Add a new entry through the parent that falls inside the view.
        map.put("aa", 10);
        assertTrue(sub.containsKey("aa"));
        assertEquals(10, sub.get("aa"));
        // Remove an entry through the sub‑map and verify parent sees the change.
        sub.remove("b");
        assertNull(map.get("b"));
        // a, aa, c, null (c is after range, not removed)
        assertEquals(2, map.size());
    }

    @Test
    void testSubMapWithNullUpperBound() {
        // from "a" (inclusive) to null (exclusive) should contain a, b, c but not the null key.
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", null);
        assertEquals(3, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
    }

    @Test
    void testSubMapWithNullLowerBound() {
        // from null (inclusive) to "b" (exclusive) – null is after all non‑null keys, so result is empty.
        ConcurrentNavigableMap<String, Integer> sub = map.subMap(null, "b");
        assertTrue(sub.isEmpty());
    }

    @Test
    void testSubMapEmptyWhenFromEqualsTo() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", "b");
        assertTrue(sub.isEmpty());
    }

    @Test
    void testSubMapModificationPropagation() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", "c");
        // Add via sub‑map
        sub.put("ab", 20);
        assertEquals(20, map.get("ab"));
        // Update via original map
        map.put("a", 100);
        assertEquals(100, sub.get("a"));
        // Remove via original map
        map.remove("b");
        assertFalse(sub.containsKey("b"));
    }

    @Test
    void testSubMapInvalidRangeThrowsException() {
        // "c" > "b" in natural order, so fromKey > toKey should cause IAE.
        assertThrows(IllegalArgumentException.class, () -> map.subMap("c", "b"));
        // Null is considered the greatest key, so fromKey null > any non‑null toKey.
        assertThrows(IllegalArgumentException.class, () -> map.subMap(null, "a"));
    }

    @ParameterizedTest(name = "subMap({0}, {1})")
    @MethodSource("basicBehaviorProvider")
    void testSubMapBasicBehavior(Integer fromKey, Integer toKey, List<Integer> expectedKeys, Class<? extends Throwable> expectedException) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        if (expectedException != null) {
            assertThrows(expectedException, () -> intMap.subMap(fromKey, toKey));
            return;
        }
        NavigableMap<Integer, String> sub = intMap.subMap(fromKey, toKey);
        assertEquals(expectedKeys.size(), sub.size(), () -> "Expected sub‑map size does not match for range [" + fromKey + ", " + toKey + ")");
        List<Integer> actualKeys = new ArrayList<>(sub.keySet());
        assertEquals(expectedKeys, actualKeys, () -> "Unexpected keys in sub‑map for range [" + fromKey + ", " + toKey + ")");
    }

    @ParameterizedTest(name = "subMap({0}, {1}) – non‑existent lower bound")
    @MethodSource("nonExistentLowerBoundaryProvider")
    void testSubMapNonExistentLowerBoundary(Integer fromKey, Integer toKey, List<Integer> expectedKeys) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        NavigableMap<Integer, String> sub = intMap.subMap(fromKey, toKey);
        assertEquals(expectedKeys.size(), sub.size(), () -> "Sub‑map size mismatch for non‑existent lower bound");
        assertEquals(expectedKeys, new ArrayList<>(sub.keySet()), () -> "Sub‑map keys mismatch for non‑existent lower bound");
    }

    @ParameterizedTest(name = "subMap({0}, {1}) – null argument")
    @MethodSource("nullArgumentsProvider")
    void testSubMapNullArguments(Integer fromKey, Integer toKey, Class<? extends Throwable> expectedException) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntegerMap();
        assertThrows(expectedException, () -> intMap.subMap(fromKey, toKey));
    }

    @ParameterizedTest(name = "subMap({0}, {1}) – incompatible key types")
    @MethodSource("incompatibleKeyTypesProvider")
    void testSubMapIncompatibleKeyTypes(Object fromKey, Object toKey, Class<? extends Throwable> expectedException) {
        // The map is typed to Integer keys, but we deliberately use raw type to inject bad keys.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe rawMap = createIntegerMap();
        assertThrows(expectedException, () -> rawMap.subMap(fromKey, toKey));
    }

//     @SuppressWarnings("unchecked")
//     private K unmaskNullKey(Object key) {
//         return key == NULL_SENTINEL ? null : (K) key;
//     }

//     @Override
//     public V put(K key, V value) {
//         return delegate.put(maskNullKey(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         return delegate.get(maskNullKey(key));
//     }

//     @Override
//     public V remove(Object key) {
//         return delegate.remove(maskNullKey(key));
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return delegate.containsKey(maskNullKey(key));
//     }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Map.Entry<Object, V>> it = delegate.entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         final Map.Entry<Object, V> e = it.next();
//                         return new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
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
//                 return delegate.size();
//             }
// 
//             @Override
//             public void clear() {
//                 delegate.clear();
//             }
//         };
//     }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = delegate.keySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskNullKey(it.next());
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
//                 return delegate.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return delegate.containsKey(maskNullKey(o));
//             }
// 
//             @Override
//             public void clear() {
//                 delegate.clear();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         @SuppressWarnings("unchecked")
//         Comparator<? super K> cmp = (Comparator<? super K>) delegate.comparator();
//         return cmp;
//     }

//     @Override
//     public K firstKey() {
//         return unmaskNullKey(delegate.firstKey());
//     }

//     @Override
//     public K lastKey() {
//         return unmaskNullKey(delegate.lastKey());
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         // Build a NavigableSet that mirrors the delegate's key set but with null
//         // sentinel values unmasked back to real nulls.  A TreeSet is used because it
//         // provides the required NavigableSet behaviour.
//         Comparator<? super K> cmp = comparator();
//         Comparator<K> safeCmp = (a, b) -> {
//             if (a == null && b == null)
//                 return 0;
//             // null is considered the greatest key
//             if (a == null)
//                 return 1;
//             if (b == null)
//                 return -1;
//             return cmp.compare(a, b);
//         };
//         NavigableSet<K> set = new TreeSet<>(safeCmp);
//         for (Object o : delegate.navigableKeySet()) {
//             set.add(unmaskNullKey(o));
//         }
//         return set;
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, toKey);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return unmaskNullKey(delegate.lowerKey(maskNullKey(key)));
//     }

//     @Override
//     public K floorKey(K key) {
//         return unmaskNullKey(delegate.floorKey(maskNullKey(key)));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return unmaskNullKey(delegate.ceilingKey(maskNullKey(key)));
//     }

//     @Override
//     public K higherKey(K key) {
//         return unmaskNullKey(delegate.higherKey(maskNullKey(key)));
//     }

//     @Override
//     public Map.Entry<K, V> lowerEntry(K key) {
//         return unmaskEntry(delegate.lowerEntry(maskNullKey(key)));
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         return unmaskEntry(delegate.floorEntry(maskNullKey(key)));
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         return unmaskEntry(delegate.ceilingEntry(maskNullKey(key)));
//     }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         return unmaskEntry(delegate.higherEntry(maskNullKey(key)));
//     }

//     @Override
//     public Map.Entry<K, V> firstEntry() {
//         return unmaskEntry(delegate.firstEntry());
//     }

//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         return unmaskEntry(delegate.lastEntry());
//     }

//     @Override
//     public Map.Entry<K, V> pollFirstEntry() {
//         return unmaskEntry(delegate.pollFirstEntry());
//     }

//     @Override
//     public Map.Entry<K, V> pollLastEntry() {
//         return unmaskEntry(delegate.pollLastEntry());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new ConcurrentNavigableMapNullSafe<>(delegate.descendingMap());
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return navigableKeySet().descendingSet();
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return tailMap(fromKey, true);
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, toKey);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return tailMap(fromKey, true);
//     }
}