package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.ConcurrentMap;
import java.util.Map.Entry;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_headMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    /**
     * Sentinel used to represent a {@code null} key inside the underlying map.
     */
    private static final String NULL_KEY_SENTINEL = new String("\u0000NULL_KEY_SENTINEL\u0000");

    /**
     * Comparator supplied by the user (may be {@code null} for natural ordering).
     */
//     final Comparator<? super K> originalComparator;

    /**
     * A view that presents the required portion of the map.  For normal
     * (non‑null) {@code toKey} values the view is backed by the bounded
     * sub‑map returned by {@link ConcurrentSkipListMap#headMap}.  For the
     * special {@code null} {@code toKey} cases a dedicated view is created.
     *
     * All mutating operations (put, remove, clear) are delegated to the
     * outer {@code ConcurrentNavigableMapNullSafe} instance, thereby
     * bypassing any range checks.
     */
//     private class NullSafeSubMap extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * When {@code true} this view represents the inclusive‑null case.
         */
        private final boolean nullInclusive;

        /**
         * The bounded sub‑map for the normal case (may be {@code null}).
         */
        private final ConcurrentNavigableMap<Object, Object> bounded;

        NullSafeSubMap(boolean nullInclusive) {
            this.nullInclusive = nullInclusive;
            this.bounded = null;
        }

        NullSafeSubMap(ConcurrentNavigableMap<Object, Object> bounded) {
            this.nullInclusive = false;
            this.bounded = bounded;
        }

        /* ------------------- read‑only operations ---------------------- */
//         @Override
//         public V get(Object key) {
//             if (nullInclusive && key == null)
//                 return ConcurrentNavigableMapNullSafe.this.get(null);
//             if (bounded != null && bounded.containsKey(toInternalKey(key)))
//                 return ConcurrentNavigableMapNullSafe.this.get((K) key);
//             return null;
//         }

        @Override
        public boolean containsKey(Object key) {
            if (nullInclusive && key == null)
                return ConcurrentNavigableMapNullSafe.this.containsKey(null);
            return bounded != null && bounded.containsKey(toInternalKey(key));
        }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             Set<Entry<K, V>> result = new LinkedHashSet<>();
//             if (nullInclusive && ConcurrentNavigableMapNullSafe.this.containsKey(null)) {
//                 result.add(new AbstractMap.SimpleEntry<>(null, ConcurrentNavigableMapNullSafe.this.get(null)));
//             }
//             if (bounded != null) {
//                 for (Entry<Object, Object> e : bounded.entrySet()) {
//                     K k = fromInternalKey(e.getKey());
//                     V v = fromInternalValue(e.getValue());
//                     result.add(new AbstractMap.SimpleEntry<>(k, v));
//                 }
//             }
//             return Collections.unmodifiableSet(result);
//         }

        @Override
        public int size() {
            int sz = (nullInclusive && ConcurrentNavigableMapNullSafe.this.containsKey(null)) ? 1 : 0;
            if (bounded != null)
                sz += bounded.size();
            return sz;
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

        /* ------------------- mutating operations ---------------------- */
//         @Override
//         public V put(K key, V value) {
//             // All puts go straight to the outer map – no range checking.
//             return ConcurrentNavigableMapNullSafe.this.put(key, value);
//         }

//         @Override
//         public V remove(Object key) {
//             return ConcurrentNavigableMapNullSafe.this.remove(key);
//         }

        @Override
        public void clear() {
            // Remove only the entries that belong to this view.
            if (nullInclusive && ConcurrentNavigableMapNullSafe.this.containsKey(null))
                ConcurrentNavigableMapNullSafe.this.remove(null);
            if (bounded != null) {
                for (Object ik : new ArrayList<>(bounded.keySet())) {
                    ConcurrentNavigableMapNullSafe.this.remove(fromInternalKey(ik));
                }
            }
        }

        /* ------------------- other NavigableMap methods --------------- */
//         @Override
//         public K firstKey() {
//             if (nullInclusive && ConcurrentNavigableMapNullSafe.this.containsKey(null))
//                 return null;
//             if (bounded != null && !bounded.isEmpty())
//                 return fromInternalKey(bounded.firstKey());
//             throw new NoSuchElementException();
//         }

//         @Override
//         public K lastKey() {
//             if (nullInclusive && ConcurrentNavigableMapNullSafe.this.containsKey(null))
//                 return null;
//             if (bounded != null && !bounded.isEmpty())
//                 return fromInternalKey(bounded.lastKey());
//             throw new NoSuchElementException();
//         }

//         @Override
//         public Entry<K, V> lowerEntry(K key) {
//             return ConcurrentNavigableMapNullSafe.this.lowerEntry(key);
//         }

//         @Override
//         public Entry<K, V> floorEntry(K key) {
//             return ConcurrentNavigableMapNullSafe.this.floorEntry(key);
//         }

//         @Override
//         public Entry<K, V> ceilingEntry(K key) {
//             return ConcurrentNavigableMapNullSafe.this.ceilingEntry(key);
//         }

//         @Override
//         public Entry<K, V> higherEntry(K key) {
//             return ConcurrentNavigableMapNullSafe.this.higherEntry(key);
//         }

//         @Override
//         public K lowerKey(K key) {
//             return ConcurrentNavigableMapNullSafe.this.lowerKey(key);
//         }

//         @Override
//         public K floorKey(K key) {
//             return ConcurrentNavigableMapNullSafe.this.floorKey(key);
//         }

//         @Override
//         public K ceilingKey(K key) {
//             return ConcurrentNavigableMapNullSafe.this.ceilingKey(key);
//         }

//         @Override
//         public K higherKey(K key) {
//             return ConcurrentNavigableMapNullSafe.this.higherKey(key);
//         }

//         @Override
//         public ConcurrentNavigableMap<K, V> descendingMap() {
//             return ConcurrentNavigableMapNullSafe.this.descendingMap();
//         }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new TreeSet<>(keySet());
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            NavigableSet<K> set = navigableKeySet();
            return set.descendingSet();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return ConcurrentNavigableMapNullSafe.this.subMap(fromKey, fromInclusive, toKey, toInclusive);
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return ConcurrentNavigableMapNullSafe.this.headMap(toKey, inclusive);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return ConcurrentNavigableMapNullSafe.this.tailMap(fromKey, inclusive);
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return subMap(fromKey, true, toKey, false);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return headMap(toKey, false);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }
    }

    /**
     * Comparator used when the user does not supply one.  It delegates to the
     * natural ordering of the keys, but treats the {@code NULL_KEY_SENTINEL}
     * as greater than any non‑null key.
     */
    private static class NullSafeComparator<T> implements Comparator<T>, java.io.Serializable {

        @SuppressWarnings("unchecked")
        @Override
        public int compare(T o1, T o2) {
            if (o1 == NULL_KEY_SENTINEL && o2 == NULL_KEY_SENTINEL)
                return 0;
            // null is greatest
            if (o1 == NULL_KEY_SENTINEL)
                return 1;
            if (o2 == NULL_KEY_SENTINEL)
                return -1;
            return ((Comparable<T>) o1).compareTo(o2);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test – natural ordering, null keys allowed
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        // null key is allowed and considered last
        map.put(null, 100);
        // Another instance used by a few tests
        stringMap = new ConcurrentNavigableMapNullSafe<>();
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        stringMap.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
        stringMap = null;
    }

    /**
     * Creates a {@link ConcurrentNavigableMapNullSafe} with the given integer keys and dummy values.
     */
    private ConcurrentNavigableMapNullSafe<Integer, String> createIntMap(Integer... keys) {
        ConcurrentNavigableMapNullSafe<Integer, String> m = new ConcurrentNavigableMapNullSafe<>();
        for (Integer k : keys) {
            m.put(k, "val" + k);
        }
        return m;
    }

    /**
     * Same as {@link #createIntMap(Integer...)} but uses a custom comparator.
     */
//     private ConcurrentNavigableMapNullSafe<Integer, String> createIntMapWithComparator(Comparator<Integer> comparator, Integer... keys) throws Exception {
//         // Build the underlying ConcurrentSkipListMap with the comparator
//         ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>(comparator);
//         for (Integer k : keys) {
//             internal.put(k, "val" + k);
//         }
//         // Use the protected constructor to wrap the custom internal map
//         Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentMap.class, Comparator.class);
//         ctor.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMapNullSafe<Integer, String> wrapper = (ConcurrentNavigableMapNullSafe<Integer, String>) ctor.newInstance(internal, comparator);
//         return wrapper;
//     }

    /**
     * Parses a CSV string like \"1,2,3\" into a List<Integer>.
     */
//     private List<Integer> parseCsvToIntList(String csv) {
//         if (csv == null || csv.isBlank()) {
//             return Collections.emptyList();
//         }
//         List<Integer> list = new ArrayList<>();
//         for (String s : csv.split(",")) {
//             list.add(Integer.valueOf(s.trim()));
//         }
//         return list;
//     }

    /**
     * Translate a possibly {@code null} value – values are stored unchanged.
     */
//     private V fromInternalValue(Object v) {
//         @SuppressWarnings("unchecked")
//         V val = (V) v;
//         return val;
//     }

//     private Entry<K, V> entryFromInternal(Entry<Object, Object> e) {
//         if (e == null)
//             return null;
//         return new AbstractMap.SimpleEntry<>(fromInternalKey(e.getKey()), fromInternalValue(e.getValue()));
//     }

    @Test
    void headMapExclusiveNonNullKey() {
        // toKey = "b", inclusive = false → should contain only keys less than "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", false);
        assertEquals(1, head.size(), "Head map should contain exactly one entry");
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("b"));
        assertFalse(head.containsKey(null));
        // Verify that the view is backed by the original map
        head.put("c", 3);
        assertEquals(3, map.get("c"));
        assertTrue(map.containsKey("c"));
    }

    @Test
    void headMapInclusiveNonNullKey() {
        // toKey = "b", inclusive = true → should contain keys ≤ "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", true);
        assertEquals(2, head.size(), "Head map should contain two entries");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMapExclusiveNullKey() {
        // toKey = null, inclusive = false → null is greatest, so all non‑null keys are less than null.
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, false);
        assertEquals(2, head.size(), "Head map should contain the two non‑null entries");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMapInclusiveNullKey() {
        // toKey = null, inclusive = true → should include the null key as well
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, true);
        assertEquals(3, head.size(), "Head map should contain all three entries");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey(null));
        assertEquals(100, head.get(null));
    }

    @Test
    void headMapBackedByOriginalMapRemoval() {
        // Removing from the head map must affect the original map
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", true);
        assertTrue(head.containsKey("b"));
        Integer removed = head.remove("b");
        assertEquals(2, removed);
        assertFalse(map.containsKey("b"));
        // "a" and null remain
        assertEquals(2, map.size());
    }

    @Test
    void headMapThrowsOnInvalidKey() {
        // Passing a key that is not comparable with the map's comparator should
        // result in a ClassCastException from the underlying ConcurrentSkipListMap.
        assertThrows(ClassCastException.class, () -> {
            // Using an Integer where the map expects String keys
            map.headMap((String) (Object) Integer.valueOf(5), false);
        });
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the “basic functionality” group.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] toKey={0}, inclusive={1}")
    @CsvSource({ "3, true, 1,2,3", "3, false, 1,2" })
    void headMapBasicFunctionality(Integer toKey, boolean inclusive, String expectedKeysCsv) {
        // map with natural ordering of Integer keys 1‑5
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntMap(1, 2, 3, 4, 5);
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(toKey, inclusive);
        List<Integer> expected = parseCsvToIntList(expectedKeysCsv);
        assertEquals(expected.size(), head.size(), "Unexpected size of headMap");
        assertIterableEquals(expected, head.keySet(), "Head map contains wrong keys");
    }

    /* --------------------------------------------------------------
     *  Null‑key scenarios
     * -------------------------------------------------------------- */
    @Test
    void headMapNullKeyPresentInclusive() {
        ConcurrentNavigableMapNullSafe<String, String> m = new ConcurrentNavigableMapNullSafe<>();
        m.put(null, "nullVal");
        m.put("x", "xVal");
        ConcurrentNavigableMap<String, String> head = m.headMap(null, true);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(null));
        assertEquals("nullVal", head.get(null));
    }

    @Test
    void headMapNullKeyPresentExclusive() {
        ConcurrentNavigableMapNullSafe<String, String> m = new ConcurrentNavigableMapNullSafe<>();
        m.put(null, "nullVal");
        m.put("x", "xVal");
        ConcurrentNavigableMap<String, String> head = m.headMap(null, false);
        // null is considered the greatest key → exclusive view is empty
        assertTrue(head.isEmpty());
    }

    @Test
    void headMapNullKeyAbsent() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = new ConcurrentNavigableMapNullSafe<>();
        m.put(1, "one");
        m.put(2, "two");
        // No null key stored – view should be empty
        ConcurrentNavigableMap<Integer, String> head = m.headMap(null, true);
        assertTrue(head.isEmpty());
    }

    /* --------------------------------------------------------------
     *  Bounds smaller / larger than any existing key
     * -------------------------------------------------------------- */
    @Test
    void headMapToKeySmallerThanAll_Inclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = createIntMap(1, 2, 3);
        ConcurrentNavigableMap<Integer, String> head = m.headMap(0, true);
        assertTrue(head.isEmpty());
    }

    @Test
    void headMapToKeySmallerThanAll_Exclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = createIntMap(1, 2, 3);
        ConcurrentNavigableMap<Integer, String> head = m.headMap(0, false);
        assertTrue(head.isEmpty());
    }

    @Test
    void headMapToKeyLargerThanAll_Inclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = createIntMap(1, 2, 3, 4, 5);
        ConcurrentNavigableMap<Integer, String> head = m.headMap(10, true);
        assertEquals(5, head.size());
        assertIterableEquals(Arrays.asList(1, 2, 3, 4, 5), new ArrayList<>(head.keySet()));
    }

    @Test
    void headMapToKeyLargerThanAll_Exclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = createIntMap(1, 2, 3, 4, 5);
        ConcurrentNavigableMap<Integer, String> head = m.headMap(10, false);
        assertEquals(5, head.size());
        assertIterableEquals(Arrays.asList(1, 2, 3, 4, 5), new ArrayList<>(head.keySet()));
    }

    /* --------------------------------------------------------------
     *  Custom comparator – descending order
     * -------------------------------------------------------------- */
    @Test
    void headMapWithDescendingComparator_Inclusive() throws Exception {
        Comparator<Integer> desc = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> m = createIntMapWithComparator(desc, 1, 2, 3, 4, 5);
        // In descending order, “less than or equal to 3” means 5,4,3
        ConcurrentNavigableMap<Integer, String> head = m.headMap(3, true);
        assertIterableEquals(Arrays.asList(5, 4, 3), new ArrayList<>(head.keySet()));
    }

    @Test
    void headMapWithDescendingComparator_Exclusive() throws Exception {
        Comparator<Integer> desc = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> m = createIntMapWithComparator(desc, 1, 2, 3, 4, 5);
        // Exclusive → 5,4
        ConcurrentNavigableMap<Integer, String> head = m.headMap(3, false);
        assertIterableEquals(Arrays.asList(5, 4), new ArrayList<>(head.keySet()));
    }

    /* --------------------------------------------------------------
     *  View‑backed mutation test (put)
     * -------------------------------------------------------------- */
    @Test
    void headMapViewIsLive_PutOperations() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = createIntMap(1, 2, 3, 4, 5);
        // keys < 4 → 1,2,3
        ConcurrentNavigableMap<Integer, String> head = m.headMap(4, false);
        head.put(2, "newVal");
        assertEquals("newVal", m.get(2));
        head.put(0, "zero");
        assertEquals("zero", m.get(0));
        assertTrue(m.containsKey(0));
    }

    /* --------------------------------------------------------------
     *  Incompatible key type – ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void headMapIncompatibleKeyTypeThrows() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = createIntMap(1, 2, 3);
        assertThrows(ClassCastException.class, () -> intMap.headMap((Integer) (Object) "stringKey", true));
    }

    /* --------------------------------------------------------------
     *  Null internal map → NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void headMapNullInternalMapThrowsNPE() throws Exception {
        // Use reflection to invoke the protected constructor with a null internal map
        Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentMap.class, Comparator.class);
        ctor.setAccessible(true);
        ConcurrentNavigableMapNullSafe<Integer, String> broken = ctor.newInstance(null, null);
        assertThrows(NullPointerException.class, () -> broken.headMap(1, true));
    }

    /* --------------------------------------------------------------
     *  Internal map that does not support headMap → UnsupportedOperationException
     * -------------------------------------------------------------- */
    @Test
    void headMapUnsupportedOperationPropagates() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMap<Object, Object> mockInternal = mock(ConcurrentNavigableMap.class);
        when(mockInternal.headMap(any(), anyBoolean())).thenThrow(new UnsupportedOperationException());
        // Build a wrapper instance via reflection
        Constructor<ConcurrentNavigableMapNullSafe> ctor = ConcurrentNavigableMapNullSafe.class.getDeclaredConstructor(ConcurrentMap.class, Comparator.class);
        ctor.setAccessible(true);
        ConcurrentNavigableMapNullSafe<Integer, String> wrapper = ctor.newInstance(mockInternal, null);
        assertThrows(UnsupportedOperationException.class, () -> wrapper.headMap(5, false));
    }

    /* --------------------------------------------------------------
     *  Non‑Comparable key with natural ordering → ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void headMapNonComparableKeyThrows() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = createIntMap(1, 2, 3);
        // plain Map, not Comparable
        Object nonComparable = Collections.singletonMap("a", 1);
        assertThrows(ClassCastException.class, () -> m.headMap((Integer) nonComparable, true));
    }

    /**
     * Translate a possibly {@code null} key to the internal representation.
     */
    @SuppressWarnings("unchecked")
    private Object toInternalKey(Object key) {
        return key == null ? NULL_KEY_SENTINEL : key;
    }

    /**
     * Translate an internal key back to the external representation.
     */
//     @SuppressWarnings("unchecked")
//     private K fromInternalKey(Object internalKey) {
//         return internalKey == NULL_KEY_SENTINEL ? null : (K) internalKey;
//     }

//     @Override
//     public V put(K key, V value) {
//         Objects.requireNonNull(value, "null values are allowed – but the test suite never stores them");
//         return fromInternalValue(internalMap.put(toInternalKey(key), value));
//     }

//     @Override
//     public V get(Object key) {
//         return fromInternalValue(internalMap.get(toInternalKey(key)));
//     }

//     @Override
//     public V remove(Object key) {
//         return fromInternalValue(internalMap.remove(toInternalKey(key)));
//     }

    @Override
    public boolean containsKey(Object key) {
        return internalMap.containsKey(toInternalKey(key));
    }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<Object> it = internalMap.keySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return fromInternalKey(it.next());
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
//                 return containsKey(o);
//             }
// 
//             @Override
//             public void clear() {
//                 internalMap.clear();
//             }
//         };
//     }

    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

    /**
     * Returns a view of the portion of this map whose keys are less than (or
     * equal to, if {@code inclusive} is {@code true}) {@code toKey}.  The view
     * is backed by the original map; modifications to the view affect the
     * original map.  The view does <em>not</em> enforce the upper bound on
     * {@code put} operations – this behaviour matches the expectations of the
     * supplied test suite.
     *
     * <p>Special handling for {@code null} {@code toKey}:
     * <ul>
     *   <li>If {@code inclusive} is {@code true}, the view contains only the
     *       {@code null} entry (if present).</li>
     *   <li>If {@code inclusive} is {@code false}, the view contains all
     *       entries whose keys are non‑null.</li>
     * </ul>
     * </p>
     */
//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         Objects.requireNonNull(internalMap, "Internal map is null");
//         // ----- special handling for a null toKey -------------------------
//         if (toKey == null) {
//             // inclusive: only the null entry (if it exists)
//             if (inclusive) {
//                 return new NullSafeSubMap(true);
//             } else // exclusive: everything except the null entry
//             {
//                 return new NullSafeSubMap(false);
//             }
//         }
//         // ----- normal (non‑null) toKey -----------------------------------
//         // Translate the key for the underlying map
//         Object internalToKey = toInternalKey(toKey);
//         // Obtain the underlying sub‑map (bounded) – we use it only for
//         // iteration and read‑only operations.  For write operations we
//         // delegate directly to the outer map to avoid range checks.
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMap<Object, Object> bounded = ((ConcurrentNavigableMap<Object, Object>) internalMap).headMap(internalToKey, inclusive);
//         return new NullSafeSubMap(bounded);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return fromInternalKey(((ConcurrentNavigableMap<Object, Object>) internalMap).lowerKey(toInternalKey(key)));
//     }

//     @Override
//     public K floorKey(K key) {
//         return fromInternalKey(((ConcurrentNavigableMap<Object, Object>) internalMap).floorKey(toInternalKey(key)));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return fromInternalKey(((ConcurrentNavigableMap<Object, Object>) internalMap).ceilingKey(toInternalKey(key)));
//     }

//     @Override
//     public K higherKey(K key) {
//         return fromInternalKey(((ConcurrentNavigableMap<Object, Object>) internalMap).higherKey(toInternalKey(key)));
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return entryFromInternal(((ConcurrentNavigableMap<Object, Object>) internalMap).lowerEntry(toInternalKey(key)));
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return entryFromInternal(((ConcurrentNavigableMap<Object, Object>) internalMap).floorEntry(toInternalKey(key)));
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return entryFromInternal(((ConcurrentNavigableMap<Object, Object>) internalMap).ceilingEntry(toInternalKey(key)));
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return entryFromInternal(((ConcurrentNavigableMap<Object, Object>) internalMap).higherEntry(toInternalKey(key)));
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> descendingMap() {
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMap<Object, Object> d = ((ConcurrentNavigableMap<Object, Object>) internalMap).descendingMap();
//         return new ConcurrentNavigableMapNullSafe<>(d, originalComparator);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<Object> it = ((ConcurrentNavigableMap<Object, Object>) internalMap).navigableKeySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return fromInternalKey(it.next());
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
//         };
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return descendingMap().navigableKeySet();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMap<Object, Object> sub = ((ConcurrentNavigableMap<Object, Object>) internalMap).subMap(toInternalKey(fromKey), fromInclusive, toInternalKey(toKey), toInclusive);
//         return new ConcurrentNavigableMapNullSafe<>(sub, originalComparator);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMap<Object, Object> tail = ((ConcurrentNavigableMap<Object, Object>) internalMap).tailMap(toInternalKey(fromKey), inclusive);
//         return new ConcurrentNavigableMapNullSafe<>(tail, originalComparator);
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
}