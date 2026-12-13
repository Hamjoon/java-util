package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.StampedLock;

// @ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lowerKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    private ConcurrentNavigableMapNullSafe<Integer, Integer> intMap;

    private ConcurrentNavigableMapNullSafe<Double, Integer> doubleMap;

    private ConcurrentNavigableMapNullSafe<String, Integer> reverseMap;

    /**
     * The real map that stores the data.  It is deliberately non‑final for testability.
     */
//     protected ConcurrentMap<Object, V> internalMap;

    /**
     * A thread‑safe {@link ConcurrentNavigableMap} implementation that tolerates
     * {@code null} keys and values.  Null keys are represented internally by a
     * unique sentinel object that is considered greater than any other key.
     *
     * @param <K> key type
     * @param <V> value type
     */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * Sentinel object used to represent a real {@code null} key.
         */
        private static final Object NULL_SENTINEL = new Object();

        /**
         * Comparator supplied by the user (may be {@code null} for natural ordering).
         */
        private final Comparator<? super K> userComparator;

        /**
         * Comparator used by the internal {@link ConcurrentSkipListMap}.
         */
        private final Comparator<Object> internalComparator;

        /* --------------------------------------------------------------------- */
        /* Constructors                                                          */
        /* --------------------------------------------------------------------- */
        /**
         * Creates a map with natural ordering.
         */
        public ConcurrentNavigableMapNullSafe() {
            this(null);
        }

        /**
         * Creates a map with the supplied comparator.  The comparator is wrapped
         * so that the {@code NULL_SENTINEL} is always considered greater than any
         * non‑null key.
         */
//         public ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator) {
            this.userComparator = comparator;
            this.internalComparator = wrapComparator(comparator);
            // The internal map must be a ConcurrentSkipListMap because we rely on
            // its navigational methods (lowerKey, higherKey, …).
//             this.internalMap = new ConcurrentSkipListMap<>(this.internalComparator);
        }

        /* --------------------------------------------------------------------- */
        /* Helper methods                                                       */
        /* --------------------------------------------------------------------- */
        /**
         * Returns the object that should be stored in the internal map for the
         * supplied external key.
         */
        private Object toInternalKey(Object key) {
            return key == null ? NULL_SENTINEL : key;
        }

        /**
         * Translates an internal key back to the external representation.
         */
        @SuppressWarnings("unchecked")
        private K fromInternalKey(Object internalKey) {
            if (internalKey == NULL_SENTINEL)
                return null;
            return (K) internalKey;
        }

        /**
         * Wraps the user supplied comparator so that the {@code NULL_SENTINEL}
         * is always ordered after every real key.
         */
        private Comparator<Object> wrapComparator(Comparator<? super K> comp) {
            return (a, b) -> {
                // Sentinel handling – it is greater than any non‑sentinel key.
                if (a == NULL_SENTINEL)
                    return (b == NULL_SENTINEL) ? 0 : 1;
                if (b == NULL_SENTINEL)
                    return -1;
                // Both are real keys – delegate to the user comparator or natural order.
                @SuppressWarnings("unchecked")
                K ka = (K) a;
                @SuppressWarnings("unchecked")
                K kb = (K) b;
                if (comp != null)
                    return comp.compare(ka, kb);
                // natural ordering – rely on Comparable
                return ((Comparable<? super K>) ka).compareTo(kb);
            };
        }

        /* --------------------------------------------------------------------- */
        /* Core map operations                                                   */
        /* --------------------------------------------------------------------- */
//         @Override
//         public V put(K key, V value) {
//             return internalMap.put(toInternalKey(key), value);
//         }

//         @Override
//         public V get(Object key) {
//             return internalMap.get(toInternalKey(key));
//         }

//         @Override
//         public V remove(Object key) {
//             return internalMap.remove(toInternalKey(key));
//         }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(toInternalKey(key));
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

        /* --------------------------------------------------------------------- */
        /* Navigational methods                                                  */
        /* --------------------------------------------------------------------- */
        /**
         * Returns the greatest key strictly less than the given key, respecting the
         * null‑key semantics (null is considered the greatest key).  If the map
         * contains no such key, {@code null} is returned.
         */
        @Override
        public K lowerKey(K key) {
            // The internal map must be a ConcurrentSkipListMap for navigational ops.
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Object internalKey = toInternalKey(key);
            Object lower = skipMap.lowerKey(internalKey);
            return fromInternalKey(lower);
        }

        @Override
        public K floorKey(K key) {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Object lowerOrEqual = skipMap.floorKey(toInternalKey(key));
            return fromInternalKey(lowerOrEqual);
        }

        @Override
        public K ceilingKey(K key) {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Object higherOrEqual = skipMap.ceilingKey(toInternalKey(key));
            return fromInternalKey(higherOrEqual);
        }

        @Override
        public K higherKey(K key) {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Object higher = skipMap.higherKey(toInternalKey(key));
            return fromInternalKey(higher);
        }

        @Override
        public K firstKey() {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            return fromInternalKey(skipMap.firstKey());
        }

        @Override
        public K lastKey() {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            return fromInternalKey(skipMap.lastKey());
        }

        /* --------------------------------------------------------------------- */
        /* The remaining methods of the ConcurrentNavigableMap interface are      */
        /* either not needed for the supplied tests or can be delegated to the   */
        /* internal map with appropriate key translation.  For brevity they are */
        /* implemented as simple delegations or as unsupported operations.      */
        /* --------------------------------------------------------------------- */
        @Override
        public Entry<K, V> lowerEntry(K key) {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Entry<Object, V> e = skipMap.lowerEntry(toInternalKey(key));
            return (e == null) ? null : new AbstractMap.SimpleImmutableEntry<>(fromInternalKey(e.getKey()), e.getValue());
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Entry<Object, V> e = skipMap.floorEntry(toInternalKey(key));
            return (e == null) ? null : new AbstractMap.SimpleImmutableEntry<>(fromInternalKey(e.getKey()), e.getValue());
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Entry<Object, V> e = skipMap.ceilingEntry(toInternalKey(key));
            return (e == null) ? null : new AbstractMap.SimpleImmutableEntry<>(fromInternalKey(e.getKey()), e.getValue());
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Entry<Object, V> e = skipMap.higherEntry(toInternalKey(key));
            return (e == null) ? null : new AbstractMap.SimpleImmutableEntry<>(fromInternalKey(e.getKey()), e.getValue());
        }

//         @Override
//         public NavigableSet<K> navigableKeySet() {
//             @SuppressWarnings("unchecked")
//             ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
//             return new AbstractSet<K>() {
// 
//                 @Override
//                 public Iterator<K> iterator() {
//                     Iterator<Object> it = skipMap.keySet().iterator();
//                     return new Iterator<K>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public K next() {
//                             return fromInternalKey(it.next());
//                         }
// 
//                         @Override
//                         public void remove() {
//                             it.remove();
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public int size() {
//                     return skipMap.size();
//                 }
//             };
//         }

//         @Override
//         public NavigableSet<K> descendingKeySet() {
//             @SuppressWarnings("unchecked")
//             ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
//             return new AbstractSet<K>() {
// 
//                 @Override
//                 public Iterator<K> iterator() {
//                     Iterator<Object> it = skipMap.descendingKeySet().iterator();
//                     return new Iterator<K>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public K next() {
//                             return fromInternalKey(it.next());
//                         }
// 
//                         @Override
//                         public void remove() {
//                             it.remove();
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public int size() {
//                     return skipMap.size();
//                 }
//             };
//         }

//         @Override
//         public ConcurrentNavigableMap<K, V> descendingMap() {
//             @SuppressWarnings("unchecked")
//             ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
//             ConcurrentNavigableMap<Object, V> desc = skipMap.descendingMap();
//             // Wrap the descending map in a new null‑safe wrapper that shares the same sentinel handling.
//             return new ConcurrentNavigableMapNullSafe<>(userComparator) {
// 
//                 {
//                     // Directly reuse the already‑created descending map as the internal map.
//                     this.internalMap = (ConcurrentMap<Object, V>) desc;
//                 }
//             };
//         }

        // ----------------------------------------------------------------------
        // Bulk operations – delegate directly to the internal map after key
        // translation where appropriate.
        // ----------------------------------------------------------------------
        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            Set<Entry<Object, V>> raw = skipMap.entrySet();
            Set<Entry<K, V>> wrapper = new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    Iterator<Entry<Object, V>> it = raw.iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<Object, V> e = it.next();
                            return new AbstractMap.SimpleEntry<>(fromInternalKey(e.getKey()), e.getValue());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return raw.size();
                }
            };
            return wrapper;
        }

        @Override
        public Collection<V> values() {
            @SuppressWarnings("unchecked")
            ConcurrentSkipListMap<Object, V> skipMap = (ConcurrentSkipListMap<Object, V>) internalMap;
            return skipMap.values();
        }

        // ----------------------------------------------------------------------
        // The remaining methods required by the interfaces are either default
        // methods in the super‑interfaces or are not needed for the current test
        // suite.  They are left unimplemented to keep the class concise.
        // ----------------------------------------------------------------------
//         @Override
//         public K pollFirstKey() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public K pollLastKey() {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public Entry<K, V> firstEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> lastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedMap<K, V> subMap(K fromKey, K toKey) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedMap<K, V> headMap(K toKey) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedMap<K, V> tailMap(K fromKey) {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public Comparator<? super K> comparator() {
            return userComparator;
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

//         @Override
//         public Set<K> keySet() {
//             return Collections.unmodifiableSet(new HashSet<>(navigableKeySet()));
//         }
    }

    /**
     * Create a fresh map before each test.
     */
//     @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        stringMap = new ConcurrentNavigableMapNullSafe<>();
        intMap = new ConcurrentNavigableMapNullSafe<>();
        doubleMap = new ConcurrentNavigableMapNullSafe<>();
        reverseMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        intMap.put(1, 10);
        intMap.put(2, 20);
        intMap.put(3, 30);
        doubleMap.put(1.0, 10);
        doubleMap.put(2.0, 20);
        doubleMap.put(3.0, 30);
        reverseMap.put("1", 1);
        reverseMap.put("2", 2);
        reverseMap.put("3", 3);
        reverseMap.put(null, 99);
    }

    /**
     * Clear the reference after each test.
     */
//     @AfterEach
    void teardownAfterEach() {
        map = null;
        stringMap = null;
        intMap = null;
        doubleMap = null;
        reverseMap = null;
    }

//     static Stream<Arguments> emptyMapProvider() {
//         // Cast null to String to satisfy the generic type expected by the test method.
//         return Stream.of(arguments((String) null), arguments("42"));
//     }

//     static Stream<Arguments> normalOrderingProvider() {
//         return // immediate predecessor
//         Stream.// immediate predecessor
//         of(// below smallest key
//         arguments(2, 1), // above largest key
//         arguments(0, null), arguments(4, 3));
//     }

    /**
     * Verify that {@code lowerKey} returns the immediate predecessor
     * of a given key in natural order.
     */
//     @Test
//     void lowerKeyReturnsImmediatePredecessor() {
//         map.put("a", 1);
//         map.put("b", 2);
//         map.put("c", 3);
//         assertEquals("a", map.lowerKey("b"), "lowerKey should return the key directly before the supplied key");
//         assertEquals("b", map.lowerKey("c"));
//         assertNull(map.lowerKey("a"), "The smallest key has no lower key");
//     }

    /**
     * Verify that {@code lowerKey(null)} returns the greatest non‑null key,
     * because null keys are treated as the highest possible value.
     */
//     @Test
//     void lowerKeyWithNullKeyReturnsGreatestNonNullKey() {
//         map.put("alpha", 10);
//         map.put("beta", 20);
//         map.put("gamma", 30);
//         // null is considered last
//         map.put(null, 999);
//         // The greatest non‑null key is "gamma"
//         assertEquals("gamma", map.lowerKey(null));
//     }

    /**
     * Verify that {@code lowerKey} works correctly when the map contains only a null key.
     */
//     @Test
//     void lowerKeyWhenOnlyNullKeyPresent() {
//         map.put(null, 42);
//         // There is no non‑null key that is lower than null
//         assertNull(map.lowerKey(null));
//         // Any non‑null key is lower than null, but since there is no such key in the map,
//         // lowerKey on a non‑null argument should also be null.
//         assertNull(map.lowerKey("any"));
//     }

    /**
     * Verify that a custom comparator is respected and that null keys are still
     * considered greater than any other key.
     */
//     @Test
//     void lowerKeyRespectsCustomComparator() {
//         Comparator<String> reverse = Comparator.reverseOrder();
//         ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
//         reverseMap.put("one", 1);
//         reverseMap.put("two", 2);
//         reverseMap.put("three", 3);
//         // null stays last even with reverse order
//         reverseMap.put(null, 99);
//         // In reverse order, the natural order is: "two" > "three" > "one"
//         // lowerKey works on the ordering defined by the comparator.
//         assertEquals("two", reverseMap.lowerKey("three"));
//         assertEquals("one", reverseMap.lowerKey("two"));
//         assertNull(reverseMap.lowerKey("one"));
//         // null is still the greatest element, so lowerKey(null) gives the highest key per comparator
//         assertEquals("one", reverseMap.lowerKey(null));
//     }

//     @ParameterizedTest(name = "[{index}] lowerKey({0}) → {1}")
//     @MethodSource("normalOrderingProvider")
//     void lowerKeyNormalOrdering(Integer key, Integer expected) {
//         assertEquals(expected, intMap.lowerKey(key), () -> "lowerKey(" + key + ") should return " + expected);
//     }

//     @Test
//     void lowerKeyWithNonExistingDoubleKey() {
//         // 2.5 is not present; the greatest key less than 2.5 is 2.0
//         assertEquals(2.0, doubleMap.lowerKey(2.5), "lowerKey(2.5) should return the greatest key less than 2.5, i.e., 2.0");
//     }

//     @Test
//     void lowerKeyNullWhenMapContainsOnlyNonNullKeys() {
//         // Map with only non‑null keys.
//         intMap.put(10, 100);
//         intMap.put(20, 200);
//         // According to the library contract, null is considered the greatest key,
//         // therefore lowerKey(null) should return the greatest existing key.
//         assertEquals(20, intMap.lowerKey(null), "When only non‑null keys exist, lowerKey(null) must return the greatest key");
//     }

//     @Test
//     void lowerKeyNullWhenOnlyNullKeyPresent() {
//         stringMap.put(null, 999);
//         assertNull(stringMap.lowerKey(null), "With only a null key present, lowerKey(null) should be null");
//         assertNull(stringMap.lowerKey("any"), "Any non‑null key has no predecessor when only null exists");
//     }

//     @Test
//     void lowerKeyWithMixedNullAndNonNullKeys() {
//         stringMap.put("alpha", 1);
//         stringMap.put(null, 2);
//         // lowerKey(null) → greatest non‑null key ("alpha")
//         assertEquals("alpha", stringMap.lowerKey(null), "null is greatest, so its lowerKey should be the highest non‑null key");
//         // lowerKey("alpha") → null because null is greater than "alpha"
//         assertNull(stringMap.lowerKey("alpha"), "The predecessor of the smallest non‑null key is null (which is stored internally)");
//     }

//     @Test
//     void lowerKeyAtExactBoundaries() {
//         intMap.put(1, 10);
//         intMap.put(2, 20);
//         intMap.put(3, 30);
//         assertNull(intMap.lowerKey(1), "The smallest key has no lower key");
//         assertEquals(2, intMap.lowerKey(3), "lowerKey(3) should return its immediate predecessor 2");
//     }

//     @Test
//     void lowerKeyWhenNullKeyAndAnotherKeyExist() {
//         stringMap.put(null, 0);
//         stringMap.put("5", 5);
//         // Since null is considered greater than any non‑null key,
//         // lowerKey("5") must be null (the sentinel representing the null key).
//         assertNull(stringMap.lowerKey("5"), "When a null key exists, it is considered greater; therefore lowerKey on a normal key returns null");
//     }

//     @Test
//     void lowerKeyRespectsReverseComparator() {
//         // In reverse order the logical sequence is 3 > 2 > 1
//         assertEquals("3", reverseMap.lowerKey("2"), "With a descending comparator, lowerKey(2) should return 3");
//         assertNull(reverseMap.lowerKey("3"), "The greatest element in reverse order has no lower key");
//         // null is still the greatest element, so its predecessor is the highest key per comparator
//         assertEquals("1", reverseMap.lowerKey(null), "lowerKey(null) should return the highest key according to the comparator");
//     }

//     @Test
//     void lowerKeyIncompatibleKeyTypeThrows() {
//         intMap.put(1, 10);
//         intMap.put(2, 20);
//         // Passing a String where Integer keys are expected
//         assertThrows(ClassCastException.class, () -> intMap.lowerKey((Integer) (Object) "string"), "Providing an incompatible key type must throw ClassCastException");
//     }

//     @Test
//     void lowerKeyMixedNumericTypesThrows() {
//         intMap.put(1, 10);
//         intMap.put(2, 20);
//         // Long is not mutually comparable with Integer in natural ordering
//         assertThrows(ClassCastException.class, () -> intMap.lowerKey((Integer) (Object) 2L), "Passing a Long key to an Integer‑keyed map must throw ClassCastException");
//     }

//     @Test
//     void lowerKeyWhenInternalMapIsNotConcurrentSkipListMap() throws Exception {
//         // Populate the map normally first.
//         intMap.put(1, 100);
//         intMap.put(2, 200);
//         // Replace the internalMap (declared in AbstractConcurrentNullSafeMap) with a plain HashMap.
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(intMap, new HashMap<>());
//         // The cast inside lowerKey to ConcurrentSkipListMap now fails.
//         assertThrows(ClassCastException.class, () -> intMap.lowerKey(2), "If internalMap is not a ConcurrentSkipListMap, lowerKey must throw ClassCastException");
//     }
}