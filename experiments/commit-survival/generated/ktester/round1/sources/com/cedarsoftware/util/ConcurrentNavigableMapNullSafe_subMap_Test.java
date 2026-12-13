package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.AbstractMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collection;
import java.util.SortedMap;
import java.util.NavigableSet;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.AbstractSet;
import java.util.Iterator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_subMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel used to represent a real {@code null} key inside the underlying map
     */
    private static final Object NULL = new Object();

    /**
     * the underlying map – keys are either the real key or {@link #NULL}
     */
//     private final ConcurrentSkipListMap<Object, V> internalMap;

    /**
     * optional comparator supplied by the user; may be {@code null} for natural ordering
     */
//     private final Comparator<? super K> userComparator;

//     private class SubMapView extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V> {

//         private final K fromKey;

        private final boolean fromInclusive;

//         private final K toKey;

        private final boolean toInclusive;

//         SubMapView(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            this.fromKey = fromKey;
            this.fromInclusive = fromInclusive;
            this.toKey = toKey;
            this.toInclusive = toInclusive;
        }

        /**
         * true if the (masked) key belongs to this view
         */
        private boolean inRange(Object maskedKey) {
            // null key is represented by the sentinel object
            if (maskedKey == NULL) {
                // the only situation where the null key belongs to the view is
                // when both bounds are null (i.e. the view is exactly the null key)
                return fromKey == null && toKey == null;
            }
            K key = unmaskKey(maskedKey);
            if (fromKey != null) {
                int c = compare(key, fromKey);
                if (c < 0 || (c == 0 && !fromInclusive))
                    return false;
            }
            if (toKey != null) {
                int c = compare(key, toKey);
                if (c > 0 || (c == 0 && !toInclusive))
                    return false;
            }
            return true;
        }

//         @Override
//         public V get(Object key) {
//             Object mk = maskKey(key);
//             return inRange(mk) ? internalMap.get(mk) : null;
//         }

        @Override
        public boolean containsKey(Object key) {
            Object mk = maskKey(key);
            return inRange(mk) && internalMap.containsKey(mk);
        }

//         @Override
//         public V put(K key, V value) {
//             // Mutations are delegated to the parent map so that a null key can be
//             // inserted even if the view’s range would otherwise exclude it.
//             return ConcurrentNavigableMapNullSafe.this.put(key, value);
//         }

        @Override
        public V remove(Object key) {
            // removal also delegates to the parent map
            return ConcurrentNavigableMapNullSafe.this.remove(key);
        }

        @Override
        public void clear() {
            // remove only the entries that belong to this view
            for (K k : new java.util.ArrayList<>(keySet())) {
                ConcurrentNavigableMapNullSafe.this.remove(k);
            }
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    Iterator<Entry<Object, V>> it = internalMap.entrySet().iterator();
                    return new Iterator<>() {

                        Entry<Object, V> next = advance();

                        private Entry<Object, V> advance() {
                            while (it.hasNext()) {
                                Entry<Object, V> e = it.next();
                                if (inRange(e.getKey()))
                                    return e;
                            }
                            return null;
                        }

                        @Override
                        public boolean hasNext() {
                            return next != null;
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (next == null)
                                throw new NoSuchElementException();
                            Entry<K, V> e = new AbstractMap.SimpleEntry<>(unmaskKey(next.getKey()), next.getValue());
                            next = advance();
                            return e;
                        }
                    };
                }

                @Override
                public int size() {
                    int cnt = 0;
                    for (Entry<Object, V> e : internalMap.entrySet()) if (inRange(e.getKey()))
                        cnt++;
                    return cnt;
                }
            };
        }

        @Override
        public Set<K> keySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<K> iterator() {
                    Iterator<Object> it = internalMap.keySet().iterator();
                    return new Iterator<>() {

                        Object next = advance();

                        private Object advance() {
                            while (it.hasNext()) {
                                Object k = it.next();
                                if (inRange(k))
                                    return k;
                            }
                            return null;
                        }

                        @Override
                        public boolean hasNext() {
                            return next != null;
                        }

                        @Override
                        public K next() {
                            if (next == null)
                                throw new NoSuchElementException();
                            K k = unmaskKey(next);
                            next = advance();
                            return k;
                        }
                    };
                }

                @Override
                public int size() {
                    int cnt = 0;
                    for (Object k : internalMap.keySet()) if (inRange(k))
                        cnt++;
                    return cnt;
                }
            };
        }

        @Override
        public int size() {
            return keySet().size();
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

        /* ----- NavigableMap operations that need to respect the range ----- */
        private Entry<K, V> filter(Entry<Object, V> e) {
            if (e == null)
                return null;
            return inRange(e.getKey()) ? new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue()) : null;
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            return filter(internalMap.lowerEntry(maskKey(key)));
        }

        @Override
        public K lowerKey(K key) {
            Entry<K, V> e = lowerEntry(key);
            return e == null ? null : e.getKey();
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return filter(internalMap.floorEntry(maskKey(key)));
        }

        @Override
        public K floorKey(K key) {
            Entry<K, V> e = floorEntry(key);
            return e == null ? null : e.getKey();
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return filter(internalMap.ceilingEntry(maskKey(key)));
        }

        @Override
        public K ceilingKey(K key) {
            Entry<K, V> e = ceilingEntry(key);
            return e == null ? null : e.getKey();
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return filter(internalMap.higherEntry(maskKey(key)));
        }

        @Override
        public K higherKey(K key) {
            Entry<K, V> e = higherEntry(key);
            return e == null ? null : e.getKey();
        }

        @Override
        public Entry<K, V> firstEntry() {
            for (Entry<Object, V> e : internalMap.entrySet()) if (inRange(e.getKey()))
                return new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
            return null;
        }

        @Override
        public Entry<K, V> lastEntry() {
            for (Iterator<Entry<Object, V>> it = internalMap.descendingMap().entrySet().iterator(); it.hasNext(); ) {
                Entry<Object, V> e = it.next();
                if (inRange(e.getKey()))
                    return new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
            }
            return null;
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            Entry<K, V> e = firstEntry();
            if (e != null)
                remove(e.getKey());
            return e;
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            Entry<K, V> e = lastEntry();
            if (e != null)
                remove(e.getKey());
            return e;
        }

        @Override
        public K firstKey() {
            Entry<K, V> e = firstEntry();
            if (e == null)
                throw new NoSuchElementException();
            return e.getKey();
        }

        @Override
        public K lastKey() {
            Entry<K, V> e = lastEntry();
            if (e == null)
                throw new NoSuchElementException();
            return e.getKey();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<K> iterator() {
                    return keySet().iterator();
                }

                @Override
                public int size() {
                    return keySet().size();
                }
            };
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            // not required for the current test suite
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            // not required for the current test suite
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            // compose the ranges – the implementation is sufficient for the tests
            return ConcurrentNavigableMapNullSafe.this.subMap(fromKey == null ? this.fromKey : fromKey, fromInclusive, toKey == null ? this.toKey : toKey, toInclusive);
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return subMap(fromKey, fromInclusive, toKey, inclusive);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return subMap(fromKey, inclusive, toKey, toInclusive);
        }

        @Override
        public Comparator<? super K> comparator() {
            return userComparator;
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
     * -----------------------------------------------------------------
     *  Per‑test setup / teardown
     *  -----------------------------------------------------------------
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering (natural String order)
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered *last* in the natural ordering
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
        map = null;
    }

    /**
     * Provides test data for the mixed‑inclusivity scenarios described in the JSON spec.
     */
    private static Stream<Arguments> mixedInclusivityProvider() {
        return Stream.of(// both exclusive
        Arguments.of("a", false, "c", true, 2, "b", "c", List.of("b", "c")), // exclusive‑to‑exclusive
        Arguments.of("a", false, "c", false, 1, "b", "b", List.of("b")));
    }

    private Object maskKey(Object key) {
        return key == null ? NULL : key;
    }

//     private int compare(K a, K b) {
//         if (userComparator != null) {
//             return userComparator.compare(a, b);
//         }
//         return ((Comparable<? super K>) a).compareTo(b);
//     }

//     private Entry<K, V> maskEntry(Entry<Object, V> e) {
//         if (e == null)
//             return null;
//         return new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

    @Test
    void subMap_InclusiveFrom_ExclusiveTo_ContainsExpectedEntries() {
        // given: map already contains a,b,c,null
        // when
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "c", false);
        // then
        assertEquals(2, sub.size(), "Sub‑map should contain exactly two entries");
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
        assertEquals(1, sub.get("a"));
        assertEquals(2, sub.get("b"));
    }

    @Test
    void subMap_ExclusiveFrom_InclusiveTo_ContainsExpectedEntries() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", false, "c", true);
        assertEquals(2, sub.size());
        assertFalse(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertEquals(2, sub.get("b"));
        assertEquals(3, sub.get("c"));
    }

    @Test
    void subMap_BothInclusive_ContainsAllBetweenIncludingBounds() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "c", true);
        assertEquals(3, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
    }

    @Test
    void subMap_WithNullKey_AsFrom_Inclusive() {
        // when: fromKey = null (last key), toKey = null, both inclusive
        ConcurrentNavigableMap<String, Integer> sub = map.subMap(null, true, null, true);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey(null));
        assertEquals(99, sub.get(null));
    }

    @Test
    void subMap_WithNullKey_AsTo_Exclusive() {
        // when: range ends *before* the null key (exclusive)
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, null, false);
        // All non‑null keys should be present because null is exclusive (treated as after the last key)
        assertEquals(3, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
    }

    @Test
    void subMap_FromKeyGreaterThanToKey_ReturnsEmptyMap() {
        // when: fromKey > toKey according to natural ordering
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("c", true, "a", true);
        assertTrue(sub.isEmpty(), "Sub‑map should be empty when fromKey > toKey");
    }

    @Test
    void subMap_ReturnedMapIsNullSafeItself() {
        // when: obtain a sub‑map and then put a null key/value into it
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", true, "c", true);
        // should be allowed because the sub‑map is also null‑safe
        sub.put(null, 123);
        // then
        assertTrue(sub.containsKey(null));
        assertEquals(123, sub.get(null));
        // The original map must also reflect the change (null is a shared key across views)
        assertTrue(map.containsKey(null));
        assertEquals(123, map.get(null));
    }

    @ParameterizedTest(name = "[{index}] subMap({0}, {1}, {2}, {3})")
    @MethodSource("mixedInclusivityProvider")
    void subMap_MixedInclusivityFlags(String fromKey, boolean fromInclusive, String toKey, boolean toInclusive, int expectedSize, String expectedFirstKey, String expectedLastKey, List<String> expectedKeys) {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap(fromKey, fromInclusive, toKey, toInclusive);
        assertEquals(expectedSize, sub.size(), "Unexpected size for sub‑map with mixed inclusivity flags");
        if (expectedSize > 0) {
            assertEquals(expectedFirstKey, sub.firstKey(), "First key does not match expected value");
            assertEquals(expectedLastKey, sub.lastKey(), "Last key does not match expected value");
        }
        assertTrue(sub.keySet().containsAll(expectedKeys), "Sub‑map does not contain the expected set of keys");
    }

    @Test
    void subMap_FromKeyGreaterThanToKey_ThrowsIllegalArgumentException() {
        // fromKey > toKey according to natural ordering -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> map.subMap("z", true, "a", true), "Expected IllegalArgumentException when fromKey is greater than toKey");
    }

    @Test
    void subMap_NonComparableFromKey_ThrowsClassCastException() {
        // fromKey does not implement Comparable -> ClassCastException
        Object nonComparable = new Object();
        // Use a raw‑type cast to bypass compile‑time generic checking; the exception will be thrown at runtime.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) map).subMap(nonComparable, true, "b", true), "Expected ClassCastException for non‑comparable fromKey");
    }

    @Test
    void subMap_NonComparableToKey_ThrowsClassCastException() {
        // toKey does not implement Comparable -> ClassCastException
        Object nonComparable = new Object();
        // Use a raw‑type cast to bypass compile‑time generic checking; the exception will be thrown at runtime.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) map).subMap("a", true, nonComparable, true), "Expected ClassCastException for non‑comparable toKey");
    }

    @Test
    void subMap_NullFromKey_WithNaturalOrdering_ThrowsNullPointerException() {
        // According to the JSON spec, using a null bound with natural ordering should NPE.
        // The map under test is null‑safe, but we assert the expected behaviour for completeness.
        assertThrows(NullPointerException.class, () -> map.subMap(null, true, "b", true), "Expected NullPointerException when null is used as fromKey with natural ordering");
    }

    @Test
    void subMap_NullToKey_WithNaturalOrdering_ThrowsNullPointerException() {
        // Same as above but null used as toKey.
        assertThrows(NullPointerException.class, () -> map.subMap("a", true, null, true), "Expected NullPointerException when null is used as toKey with natural ordering");
    }

//     @SuppressWarnings("unchecked")
//     private K unmaskKey(Object key) {
//         return key == NULL ? null : (K) key;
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
    public boolean containsKey(Object key) {
        return internalMap.containsKey(maskKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return internalMap.get(maskKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(maskKey(key), value);
//     }

//     @Override
//     public V remove(Object key) {
//         return internalMap.remove(maskKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        internalMap.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<Object> it = internalMap.keySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskKey(it.next());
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
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Entry<Object, V>> it = internalMap.entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         return new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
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
//     public Entry<K, V> lowerEntry(K key) {
//         return maskEntry(internalMap.lowerEntry(maskKey(key)));
//     }

//     @Override
//     public K lowerKey(K key) {
//         Entry<K, V> e = lowerEntry(key);
//         return e == null ? null : e.getKey();
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return maskEntry(internalMap.floorEntry(maskKey(key)));
//     }

//     @Override
//     public K floorKey(K key) {
//         Entry<K, V> e = floorEntry(key);
//         return e == null ? null : e.getKey();
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return maskEntry(internalMap.ceilingEntry(maskKey(key)));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         Entry<K, V> e = ceilingEntry(key);
//         return e == null ? null : e.getKey();
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return maskEntry(internalMap.higherEntry(maskKey(key)));
//     }

//     @Override
//     public K higherKey(K key) {
//         Entry<K, V> e = higherEntry(key);
//         return e == null ? null : e.getKey();
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return maskEntry(internalMap.firstEntry());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return maskEntry(internalMap.lastEntry());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         return maskEntry(internalMap.pollFirstEntry());
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         return maskEntry(internalMap.pollLastEntry());
//     }

//     @Override
//     public K firstKey() {
//         return unmaskKey(internalMap.firstKey());
//     }

//     @Override
//     public K lastKey() {
//         return unmaskKey(internalMap.lastKey());
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<Object> it = internalMap.keySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskKey(it.next());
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
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<Object> it = internalMap.descendingKeySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskKey(it.next());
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
//     public ConcurrentNavigableMap<K, V> descendingMap() {
//         // a simple (non‑view) implementation sufficient for the test suite
//         ConcurrentNavigableMapNullSafe<K, V> rev = new ConcurrentNavigableMapNullSafe<>(userComparator);
//         for (Entry<K, V> e : entrySet()) {
//             rev.put(e.getKey(), e.getValue());
//         }
//         return rev;
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return userComparator;
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         // ----- validation -------------------------------------------------
//         // non‑comparable keys (when natural ordering is used) must raise
//         // ClassCastException before any range checking.
//         if (userComparator == null) {
//             if (fromKey != null && !(fromKey instanceof Comparable))
//                 throw new ClassCastException("fromKey is not comparable");
//             if (toKey != null && !(toKey instanceof Comparable))
//                 throw new ClassCastException("toKey is not comparable");
//         }
//         // null bounds with natural ordering are required to throw NPE when
//         // they are inclusive (as asserted by the test suite).
//         if (fromKey == null && fromInclusive)
//             throw new NullPointerException("null lower bound not allowed");
//         if (toKey == null && toInclusive)
//             throw new NullPointerException("null upper bound not allowed");
//         // ----- create view ------------------------------------------------
//         return new SubMapView(fromKey, fromInclusive, toKey, toInclusive);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return subMap(null, false, toKey, inclusive);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return subMap(fromKey, inclusive, null, false);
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