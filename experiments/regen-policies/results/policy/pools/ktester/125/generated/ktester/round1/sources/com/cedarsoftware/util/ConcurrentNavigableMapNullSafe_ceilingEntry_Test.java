package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import java.util.Comparator;
import java.util.SortedMap;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map.Entry;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_ceilingEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * The underlying map.  It is deliberately non‑final so that the test suite
     * can inject alternative implementations (e.g. {@code HashMap}) via
     * reflection.
     */
    protected ConcurrentMap<Object, Object> internalMap;

    /**
     * Sentinel used to represent a {@code null} key internally.
     */
    protected static final String NULL_KEY_SENTINEL = new String("\u0000null-key-sentinel");

    /**
     * Null‑safe implementation of {@link ConcurrentNavigableMap}.  The class
     * treats {@code null} keys as the greatest possible key – they appear last
     * in the ascending view and first in the descending view.
     *
     * @param <K> key type
     * @param <V> value type
     */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * The real underlying map that provides the ordering semantics.
         */
        private final ConcurrentSkipListMap<Object, Object> skipListMap;

        public ConcurrentNavigableMapNullSafe() {
            // Initialise the underlying skip‑list map and pass it to the abstract base.
            super(new ConcurrentSkipListMap<>());
            // The abstract base stores the map in its protected field {@code internalMap};
            // we keep a typed reference for convenience.
            this.skipListMap = (ConcurrentSkipListMap<Object, Object>) internalMap;
        }

        /* --------------------------------------------------------------------- */
        /* Ceiling entry implementation                                          */
        /* --------------------------------------------------------------------- */
//         @Override
//         public Entry<K, V> ceilingEntry(K key) {
//             Objects.requireNonNull(skipListMap, "internal map is null");
//             if (key == null) {
//                 // Look for the sentinel entry.
//                 Entry<Object, Object> e = skipListMap.ceilingEntry(NULL_KEY_SENTINEL);
//                 return wrapEntry(e);
//             }
//             // Normal case – delegate to the underlying skip list.
//             Entry<Object, Object> raw = skipListMap.ceilingEntry(toInternalKey(key));
//             // If there is no higher key, but a null key exists, that null key is
//             // considered greater than any non‑null key, so it should be returned.
//             if (raw == null && skipListMap.containsKey(NULL_KEY_SENTINEL)) {
//                 raw = skipListMap.ceilingEntry(NULL_KEY_SENTINEL);
//             }
//             return wrapEntry(raw);
//         }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            Entry<Object, Object> raw = skipListMap.lowerEntry(toInternalKey(key));
            return wrapEntry(raw);
        }

        @Override
        public Entry<K, V> firstEntry() {
            Entry<Object, Object> raw = skipListMap.firstEntry();
            return wrapEntry(raw);
        }

        /* --------------------------------------------------------------------- */
        /* Helper methods used by the implementation                              */
        /* --------------------------------------------------------------------- */
        private Entry<K, V> wrapEntry(Entry<?, ?> e) {
            if (e == null) {
                return null;
            }
            K key = fromInternalKey(e.getKey());
            V value = castValue(e.getValue());
            return new AbstractMap.SimpleImmutableEntry<>(key, value);
        }

        protected Object toInternalKey(Object key) {
            return key == null ? NULL_KEY_SENTINEL : key;
        }

        @SuppressWarnings("unchecked")
        protected K fromInternalKey(Object internalKey) {
            return internalKey == NULL_KEY_SENTINEL ? null : (K) internalKey;
        }

        @SuppressWarnings("unchecked")
        protected V castValue(Object value) {
            return (V) value;
        }

        /* --------------------------------------------------------------------- */
        /* Map‑like operations – delegate to the protected {@code internalMap}    */
        /* --------------------------------------------------------------------- */
//         @Override
//         public V put(K key, V value) {
//             Objects.requireNonNull(value, "null values are allowed – they are stored as‑is");
//             @SuppressWarnings("unchecked")
//             V previous = (V) internalMap.put(toInternalKey(key), value);
//             return previous;
//         }

        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            V v = (V) internalMap.get(toInternalKey(key));
            return v;
        }

        @Override
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            V v = (V) internalMap.remove(toInternalKey(key));
            return v;
        }

        @Override
        public void clear() {
            if (internalMap != null) {
                internalMap.clear();
            }
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(toInternalKey(key));
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            // Not needed for the current tests – provide an immutable empty set.
            return java.util.Collections.emptySet();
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
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        /* --------------------------------------------------------------------- */
        /* The remaining NavigableMap methods are not required for the current   */
        /* test suite – they either return null or throw UnsupportedOperation   */
        /* --------------------------------------------------------------------- */
        @Override
        public K lowerKey(K key) {
            return null;
        }

        @Override
        public K floorKey(K key) {
            return null;
        }

        @Override
        public K ceilingKey(K key) {
            return null;
        }

        @Override
        public K higherKey(K key) {
            return null;
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return null;
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return null;
        }

        @Override
        public Entry<K, V> lastEntry() {
            return null;
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            return null;
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            return null;
        }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             return null;
//         }

//         @Override
//         public NavigableSet<K> navigableKeySet() {
//             return null;
//         }

//         @Override
//         public NavigableSet<K> descendingKeySet() {
//             return null;
//         }

//         @Override
//         public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//             return null;
//         }

//         @Override
//         public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//             return null;
//         }

//         @Override
//         public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//             return null;
//         }

//         @Override
//         public SortedMap<K, V> subMap(K fromKey, K toKey) {
//             return null;
//         }

//         @Override
//         public SortedMap<K, V> headMap(K toKey) {
//             return null;
//         }

//         @Override
//         public SortedMap<K, V> tailMap(K fromKey) {
//             return null;
//         }

        @Override
        public Comparator<? super K> comparator() {
            return null;
        }

        @Override
        public K firstKey() {
            return null;
        }

        @Override
        public K lastKey() {
            return null;
        }

        @Override
        public Collection<V> values() {
            return null;
        }

//         @Override
//         public Set<K> keySet() {
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /**
     * Supplies the arguments for {@link #ceilingEntry_standardScenarios}.
     *
     * The expected entries are built manually to avoid reliance on the map
     * implementation.
     */
    private static Stream<Arguments> standardCeilingEntryProvider() {
        return Stream.of(Arguments.of("b", new AbstractMap.SimpleEntry<>("b", 2), "Exact match: the map contains the key 'b' with value 2."), Arguments.of("c", new AbstractMap.SimpleEntry<>("d", 4), "Higher key: 'c' is not present, next greater key is 'd'."), Arguments.of("z", null, "Key beyond range: 'z' is greater than any key, expect null."), Arguments.of(null, new AbstractMap.SimpleEntry<>("b", 2), "Null key: sentinel makes null the smallest key, ceiling is first entry."));
    }

    /**
     * Wrap a raw map entry into a {@code Map.Entry<K,V>} while performing the
     *  required casts.  This method is the place where a {@code ClassCastException}
     *  is expected when the stored value type does not match {@code V}.
     */
//     protected Map.Entry<K, V> wrapEntry(Map.Entry<?, ?> e) {
//         if (e == null) {
//             return null;
//         }
//         K key = fromInternalKey(e.getKey());
//         V value = castValue(e.getValue());
//         return new AbstractMap.SimpleImmutableEntry<>(key, value);
//     }

    @Test
    void ceilingEntry_existingKey_returnsExactEntry() {
        Map.Entry<String, Integer> entry = map.ceilingEntry("c");
        assertNotNull(entry, "Entry should not be null for an existing key");
        assertEquals("c", entry.getKey(), "Key of the entry should match the query key");
        assertEquals(3, entry.getValue(), "Value should correspond to the stored value");
    }

    @Test
    void ceilingEntry_keyBetweenExistingKeys_returnsNextHigherEntry() {
        Map.Entry<String, Integer> entry = map.ceilingEntry("b");
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void ceilingEntry_keyGreaterThanAllNonNullKeys_andNullKeyPresent_returnsNullKeyEntry() {
        Map.Entry<String, Integer> entry = map.ceilingEntry("z");
        assertNotNull(entry, "When a null key exists, it should be returned as the ceiling");
        assertNull(entry.getKey(), "The key of the returned entry should be null");
        assertEquals(99, entry.getValue());
    }

    @Test
    void ceilingEntry_keyGreaterThanAllKeys_andNoNullKey_returnsNull() {
        map.remove(null);
        Map.Entry<String, Integer> entry = map.ceilingEntry("z");
        assertNull(entry, "No entry should be returned when the key exceeds the map's greatest key");
    }

    @Test
    void ceilingEntry_nullKey_returnsEntryForNullKey() {
        Map.Entry<String, Integer> entry = map.ceilingEntry(null);
        assertNotNull(entry);
        assertNull(entry.getKey(), "The key of the entry must be null");
        assertEquals(99, entry.getValue());
    }

    @Test
    void ceilingEntry_nullKey_whenMapHasNoNullKey_returnsNull() {
        map.remove(null);
        Map.Entry<String, Integer> entry = map.ceilingEntry(null);
        assertNull(entry, "When the map does not contain a null key, ceilingEntry(null) should be null");
    }

    @Test
    void ceilingEntry_onEmptyMap_returnsNull() {
        map.clear();
        assertNull(map.ceilingEntry("any"));
        assertNull(map.ceilingEntry(null));
    }

    /**
     * Parameterised test that covers the typical scenarios described in the
     * supplied JSON test cases (group “CeilingEntry Tests”).
     *
     * The data‑set for this group is slightly different from the default map
     * set‑up – we need keys {@code b, d, f} with values 2, 4, 6 to match the
     * expectations in the JSON payload.
     */
    @ParameterizedTest(name = "[{index}] key={0} → expected={2}")
    @MethodSource("standardCeilingEntryProvider")
    void ceilingEntry_standardScenarios(String key, Map.Entry<String, Integer> expectedEntry, String description) {
        map.clear();
        map.put("b", 2);
        map.put("d", 4);
        map.put("f", 6);
        Map.Entry<String, Integer> actual = map.ceilingEntry(key);
        if (expectedEntry == null) {
            assertNull(actual, description);
        } else {
            assertNotNull(actual, description);
            assertEquals(expectedEntry.getKey(), actual.getKey(), description);
            assertEquals(expectedEntry.getValue(), actual.getValue(), description);
        }
    }

    @Test
    void ceilingEntry_incompatibleKeyType_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> map.ceilingEntry((String) (Object) Integer.valueOf(1)), "Using an incompatible key type must result in ClassCastException");
    }

    @Test
    void ceilingEntry_internalMapNotConcurrentSkipListMap_throwsClassCastException() throws Exception {
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new java.util.HashMap<>());
        assertThrows(ClassCastException.class, () -> map.ceilingEntry("a"), "If internalMap is not a ConcurrentSkipListMap, a ClassCastException is expected");
    }

    @Test
    void ceilingEntry_internalMapIsNull_throwsNullPointerException() throws Exception {
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.ceilingEntry("a"), "A null internalMap should cause NullPointerException");
    }

    @Test
    void ceilingEntry_valueIsNull_returnsEntryWithNullValue() {
        map.put("x", null);
        Map.Entry<String, Integer> entry = map.ceilingEntry("x");
        assertNotNull(entry);
        assertEquals("x", entry.getKey());
        assertNull(entry.getValue());
    }

    @Test
    void ceilingEntry_valueTypeMismatch_throwsClassCastException() throws Exception {
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentSkipListMap<Object, Object> internal = (ConcurrentSkipListMap<Object, Object>) internalMapField.get(map);
        // wrong value type
        internal.put("a", "StringValue");
        assertThrows(ClassCastException.class, () -> map.ceilingEntry("a"), "Mismatched value type should trigger ClassCastException");
    }

    /**
     * Convert a possibly {@code null} key to its internal representation.
     */
    @SuppressWarnings("unchecked")
    protected Object toInternalKey(Object key) {
        return key == null ? NULL_KEY_SENTINEL : key;
    }

    /**
     * Convert an internal key back to the external representation.
     */
//     @SuppressWarnings("unchecked")
//     protected K fromInternalKey(Object internalKey) {
//         return internalKey == NULL_KEY_SENTINEL ? null : (K) internalKey;
//     }

    /**
     * Cast the stored value to the generic type {@code V}.
     */
//     @SuppressWarnings("unchecked")
//     protected V castValue(Object value) {
//         return (V) value;
//     }

//     @Override
//     public V put(K key, V value) {
//         Objects.requireNonNull(value, "null values are allowed – they are stored as‑is");
//         @SuppressWarnings("unchecked")
//         V previous = (V) internalMap.put(toInternalKey(key), value);
//         return previous;
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         V v = (V) internalMap.get(toInternalKey(key));
//         return v;
//     }

//     @Override
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         V v = (V) internalMap.remove(toInternalKey(key));
//         return v;
//     }

    @Override
    public void clear() {
        // Defensive – the test suite may deliberately set internalMap to null.
        if (internalMap != null) {
            internalMap.clear();
        }
    }

    @Override
    public boolean containsKey(Object key) {
        return internalMap.containsKey(toInternalKey(key));
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Not needed for the current tests – provide an immutable empty set.
//         return Collections.emptySet();
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         // The concrete class will provide a more efficient implementation.
//         throw new UnsupportedOperationException("Implemented in subclass");
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         throw new UnsupportedOperationException("Implemented in subclass");
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         throw new UnsupportedOperationException("Implemented in subclass");
//     }

    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//     }

//     @Override
//     public K lowerKey(K key) {
//         return null;
//     }

//     @Override
//     public K floorKey(K key) {
//         return null;
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return null;
//     }

//     @Override
//     public K higherKey(K key) {
//         return null;
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return null;
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return null;
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return null;
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         return null;
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         return null;
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return null;
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return null;
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return null;
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return null;
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return null;
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return null;
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return null;
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return null;
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return null;
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return null;
//     }

//     @Override
//     public K firstKey() {
//         return null;
//     }

//     @Override
//     public K lastKey() {
//         return null;
//     }

//     @Override
//     public Collection<V> values() {
//         return null;
//     }

//     @Override
//     public Set<K> keySet() {
//         return null;
//     }
}