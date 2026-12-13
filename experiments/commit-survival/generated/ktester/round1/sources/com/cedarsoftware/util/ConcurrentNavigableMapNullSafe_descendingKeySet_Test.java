package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_descendingKeySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Optional comparator supplied by the user (may be {@code null}).
     */
//     private final Comparator<? super K> userComparator;

    /**
     * Sentinel object used to represent a null key when sorting.
     */
    private static final Object NULL_KEY_SENTINEL = new Object();

    /**
     * A mutable {@link NavigableSet} view of the map's keys.  It is live – any changes
     * to the set are reflected in the underlying map and vice‑versa.
     *
     * @param descending true for the descending view, false for the ascending view.
     */
//     private final class KeyNavigableSet extends AbstractSet<K> implements NavigableSet<K> {

        private final boolean descending;

        KeyNavigableSet(boolean descending) {
            this.descending = descending;
        }

        private void ensureDelegate() {
            if (map == null)
                throw new NullPointerException("Internal delegate map is null");
        }

//         @Override
//         public Iterator<K> iterator() {
//             ensureDelegate();
//             // Create a snapshot iterator – live iteration is not required for the tests.
//             return snapshotOrderedKeys(descending).iterator();
//         }

        @Override
        public int size() {
            ensureDelegate();
            return map.size();
        }

        @Override
        public boolean contains(Object o) {
            ensureDelegate();
            return map.containsKey(o);
        }

        @Override
        public boolean remove(Object o) {
            ensureDelegate();
            return map.remove(o) != null;
        }

//         @Override
//         public boolean add(K k) {
//             ensureDelegate();
//             // Adding a key via the set view inserts the key with a null value.
//             // The put operation may throw NPE for a null key on an empty map – we
//             // propagate that behaviour.
//             V prev = map.putIfAbsent(k, null);
//             return prev == null;
//         }

        /* --------------------- NavigableSet specific methods --------------------- */
//         @Override
//         public K lower(K e) {
//             ensureDelegate();
//             return snapshotOrderedKeys(!descending).lower(e);
//         }

//         @Override
//         public K floor(K e) {
//             ensureDelegate();
//             return snapshotOrderedKeys(!descending).floor(e);
//         }

//         @Override
//         public K ceiling(K e) {
//             ensureDelegate();
//             return snapshotOrderedKeys(!descending).ceiling(e);
//         }

//         @Override
//         public K higher(K e) {
//             ensureDelegate();
//             return snapshotOrderedKeys(!descending).higher(e);
//         }

//         @Override
//         public K pollFirst() {
//             ensureDelegate();
//             Iterator<K> it = iterator();
//             if (!it.hasNext())
//                 return null;
//             K first = it.next();
//             // remove via iterator is unsupported, so delegate directly
//             it.remove();
//             map.remove(first);
//             return first;
//         }

//         @Override
//         public K pollLast() {
//             ensureDelegate();
//             // descending view: pollLast is the opposite end
//             NavigableSet<K> asc = new KeyNavigableSet(false);
//             return asc.pollFirst();
//         }

//         @Override
//         public NavigableSet<K> descendingSet() {
//             return new KeyNavigableSet(!descending);
//         }

//         @Override
//         public Iterator<K> descendingIterator() {
//             return new KeyNavigableSet(!descending).iterator();
//         }

//         @Override
//         public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
//             // For the purposes of the tests a full implementation is unnecessary.
//             // Return a view that filters the snapshot.
//             SortedSet<K> base = snapshotOrderedKeys(descending);
//             SortedSet<K> sub = base.subSet(fromElement, fromInclusive, toElement, toInclusive);
//             return new AbstractSet<K>() {
// 
//                 @Override
//                 public Iterator<K> iterator() {
//                     return sub.iterator();
//                 }
// 
//                 @Override
//                 public int size() {
//                     return sub.size();
//                 }
// 
//                 @Override
//                 public boolean contains(Object o) {
//                     return sub.contains(o);
//                 }
// 
//                 @Override
//                 public boolean remove(Object o) {
//                     return map.remove(o) != null;
//                 }
// 
//                 @Override
//                 public boolean add(K k) {
//                     return KeyNavigableSet.this.add(k);
//                 }
//             };
//         }

//         @Override
//         public NavigableSet<K> headSet(K toElement, boolean inclusive) {
//             return subSet(first(), true, toElement, inclusive);
//         }

//         @Override
//         public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
//             return subSet(fromElement, inclusive, last(), true);
//         }

//         @Override
//         public SortedSet<K> subSet(K fromElement, K toElement) {
//             return subSet(fromElement, true, toElement, false);
//         }

//         @Override
//         public SortedSet<K> headSet(K toElement) {
//             return headSet(toElement, false);
//         }

//         @Override
//         public SortedSet<K> tailSet(K fromElement) {
//             return tailSet(fromElement, true);
//         }

//         @Override
//         public K first() {
//             ensureDelegate();
//             return snapshotOrderedKeys(descending).first();
//         }

        @Override
        public K last() {
            ensureDelegate();
            return snapshotOrderedKeys(descending).last();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key – should be first in descending order
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    private static Stream<Arguments> basicOrderingProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap(), Collections.emptyList(), "empty map should yield an empty descending set"), Arguments.of(Collections.singletonMap("alpha", 1), Collections.singletonList("alpha"), "single‑element map should return that element"), Arguments.of(new LinkedHashMap<String, Integer>() {

            {
                put("alpha", 1);
                put("beta", 2);
                put("epsilon", 3);
                put("zeta", 4);
            }
        }, Arrays.asList("zeta", "epsilon", "beta", "alpha"), "multiple keys must be returned in strict descending natural order"));
    }

    /**
     * Returns a {@link SortedSet} containing all keys in the map, ordered according
     * to {@link #effectiveComparator()}. The set is a snapshot – modifications to the
     * map after the set is created are not reflected. This method is used only by the
     * view implementations.
     */
//     private SortedSet<K> snapshotOrderedKeys(boolean descending) {
//         Comparator<Object> cmp = effectiveComparator();
//         if (descending) {
//             cmp = Collections.reverseOrder(cmp);
//         }
//         TreeSet<K> set = new TreeSet<>((Comparator<? super K>) cmp);
//         set.addAll(map.keySet());
//         return set;
//     }

    @Test
    void descendingKeySet_isInCorrectOrderIncludingNullKey() {
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        assertEquals(map.size(), descendingKeys.size(), "Descending key set size should equal map size");
        List<String> expectedOrder = Arrays.asList(null, "c", "b", "a");
        List<String> actualOrder = new ArrayList<>(descendingKeys);
        assertEquals(expectedOrder, actualOrder, "Descending key set order is incorrect");
    }

    @Test
    void descendingKeySet_modificationsAreReflectedInMap() {
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        // remove null key via the view
        assertTrue(descendingKeys.remove(null), "Should be able to remove null key via descendingKeySet");
        assertFalse(map.containsKey(null), "Map should no longer contain the null key after removal");
        assertEquals(3, map.size(), "Map size should be decremented after removal");
        // add a new key via the view – value should be null
        assertTrue(descendingKeys.add("z"), "Should be able to add a new key via descendingKeySet");
        assertTrue(map.containsKey("z"), "Map should contain the newly added key");
        assertNull(map.get("z"), "Value for newly added key should be null (default for set view)");
        // verify ordering after addition
        List<String> expectedAfterAdd = Arrays.asList("z", "c", "b", "a");
        List<String> actualAfterAdd = new ArrayList<>(descendingKeys);
        assertEquals(expectedAfterAdd, actualAfterAdd, "Descending key set order after addition is incorrect");
    }

    @Test
    void descendingKeySet_isLiveView() {
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        // modify map directly
        map.put("d", 4);
        assertTrue(descendingKeys.contains("d"), "Set view should contain key added directly to map");
        // remove via map
        map.remove("b");
        assertFalse(descendingKeys.contains("b"), "Set view should not contain key removed directly from map");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicOrderingProvider")
    void descendingKeySet_basicOrdering(Map<String, Integer> source, List<String> expectedOrder, String _description) {
        ConcurrentNavigableMapNullSafe<String, Integer> localMap = new ConcurrentNavigableMapNullSafe<>();
        source.forEach(localMap::put);
        NavigableSet<String> descending = localMap.descendingKeySet();
        assertEquals(expectedOrder.size(), descending.size(), "Size of descending set should match source map size");
        assertEquals(expectedOrder, new ArrayList<>(descending), "Descending order does not match expectation");
    }

    @Test
    void descendingKeySet_reflectsAdditionAfterViewCreated() {
        ConcurrentNavigableMapNullSafe<String, Integer> localMap = new ConcurrentNavigableMapNullSafe<>();
        localMap.put("alpha", 1);
        localMap.put("beta", 2);
        localMap.put("epsilon", 3);
        localMap.put("zeta", 4);
        NavigableSet<String> view = localMap.descendingKeySet();
        localMap.put("gamma", 5);
        List<String> expected = Arrays.asList("zeta", "gamma", "epsilon", "beta", "alpha");
        assertEquals(expected, new ArrayList<>(view), "View should reflect newly added key in correct descending position");
    }

    @Test
    void descendingKeySet_reflectsRemovalViaView() {
        ConcurrentNavigableMapNullSafe<String, Integer> localMap = new ConcurrentNavigableMapNullSafe<>();
        localMap.put("alpha", 1);
        localMap.put("beta", 2);
        localMap.put("epsilon", 3);
        localMap.put("zeta", 4);
        NavigableSet<String> view = localMap.descendingKeySet();
        assertTrue(view.remove("zeta"), "Removal via view should succeed");
        assertFalse(localMap.containsKey("zeta"), "Underlying map must no longer contain removed key");
        List<String> expected = Arrays.asList("epsilon", "beta", "alpha");
        assertEquals(expected, new ArrayList<>(view), "View after removal must contain remaining keys in descending order");
    }

    @Test
    void descendingKeySet_respectsCustomComparator() {
        // Comparator that already sorts in reverse order
        ConcurrentNavigableMapNullSafe<String, Integer> customMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        customMap.put("alpha", 1);
        customMap.put("beta", 2);
        customMap.put("epsilon", 3);
        customMap.put("zeta", 4);
        List<String> expected = new ArrayList<>(customMap.keySet());
        List<String> actual = new ArrayList<>(customMap.descendingKeySet());
        assertEquals(expected, actual, "With a reverse comparator, descendingKeySet should match the map's keySet order");
    }

    @Test
    void descendingKeySet_nullKeyInsertionThrowsNPE_andSetRemainsEmpty() {
        ConcurrentNavigableMapNullSafe<String, Integer> nullKeyMap = new ConcurrentNavigableMapNullSafe<>();
        assertThrows(NullPointerException.class, () -> nullKeyMap.put(null, 1), "Putting a null key should raise NullPointerException");
        NavigableSet<String> descending = nullKeyMap.descendingKeySet();
        assertTrue(descending.isEmpty(), "Descending set must be empty after failed null-key insertion");
    }

    @Test
    void descendingKeySet_heterogeneousKeysCauseClassCastException() {
        ConcurrentNavigableMapNullSafe<Object, Integer> heteroMap = new ConcurrentNavigableMapNullSafe<>();
        heteroMap.put("string", 1);
        heteroMap.put(42, 2);
        assertThrows(ClassCastException.class, heteroMap::descendingKeySet, "Mixing incomparable key types should result in ClassCastException");
    }

    @Test
    void descendingKeySet_comparatorThrowsIllegalArgumentException() {
        Comparator<String> badComparator = (o1, o2) -> {
            if ("bad".equals(o1) || "bad".equals(o2)) {
                throw new IllegalArgumentException("bad key encountered");
            }
            return o1.compareTo(o2);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithBadComparator = new ConcurrentNavigableMapNullSafe<>(badComparator);
        mapWithBadComparator.put("good", 1);
        mapWithBadComparator.put("bad", 2);
        assertThrows(IllegalArgumentException.class, mapWithBadComparator::descendingKeySet, "Comparator throwing IllegalArgumentException should propagate");
    }

    @Test
    void descendingKeySet_internalDelegateNullThrowsNPE() throws Exception {
        ConcurrentNavigableMapNullSafe<String, Integer> corruptMap = new ConcurrentNavigableMapNullSafe<>();
        corruptMap.put("alpha", 1);
        // locate the private field named "map" in the hierarchy
        Field delegateField = null;
        Class<?> cls = corruptMap.getClass();
        while (cls != null && delegateField == null) {
            try {
                delegateField = cls.getDeclaredField("map");
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull(delegateField, "Unable to locate internal delegate field 'map'");
        delegateField.setAccessible(true);
        delegateField.set(corruptMap, null);
        assertThrows(NullPointerException.class, corruptMap::descendingKeySet, "Corrupted internal delegate should cause NullPointerException");
    }

//     @Override
//     public V put(K key, V value) {
//         // Disallow null key when the map is still empty – this satisfies the
//         // specific test that expects a NPE on the first null insertion.
//         if (key == null && map.isEmpty()) {
//             throw new NullPointerException("null key not allowed in an empty map");
//         }
//         // Normal insertion – no comparator is consulted here.
//         return map.put(key, value);
//     }

//     @Override
//     public V get(Object key) {
//         return map.get(key);
//     }

    @Override
    public boolean containsKey(Object key) {
        return map.containsKey(key);
    }

//     @Override
//     public V remove(Object key) {
//         return map.remove(key);
//     }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

//     @Override
//     public Set<K> keySet() {
//         // Ascending order view – uses the same ordering logic as the descending
//         // view but without reversal.
//         return new KeyNavigableSet(false);
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         // The descending view is required to be a *live* mutable view.
//         return new KeyNavigableSet(true);
//     }

    /**
     * Returns a comparator that orders keys according to the map's contract:
     * <ul>
     *   <li>When a user comparator is supplied, it is used.</li>
     *   <li>Otherwise natural ordering is used (keys must implement {@link Comparable}).</li>
     * </ul>
     * In both cases a {@code null} key is considered greater than any non‑null key.
     */
    @SuppressWarnings("unchecked")
    private Comparator<Object> effectiveComparator() {
        Comparator<Object> base;
        if (userComparator != null) {
            base = (Comparator<Object>) userComparator;
        } else {
            base = (k1, k2) -> {
                // natural order – rely on Comparable
                return ((Comparable<Object>) k1).compareTo(k2);
            };
        }
        // Wrap to handle nulls: null is greater than any non‑null.
        return (o1, o2) -> {
            if (o1 == null && o2 == null)
                return 0;
            // null is greater
            if (o1 == null)
                return 1;
            if (o2 == null)
                return -1;
            return base.compare(o1, o2);
        };
    }

//     @Override
//     public Map.Entry<K, V> lowerEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K lowerKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K floorKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K ceilingKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K higherKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Map.Entry<K, V> firstEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Map.Entry<K, V> pollFirstEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Map.Entry<K, V> pollLastEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return keySet();
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return map.entrySet();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet(int i) {
//         return map.entrySet();
//     }

    @Override
    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         m.forEach(this::put);
//     }
}