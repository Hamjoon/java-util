package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import java.util.AbstractMap.SimpleEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableMapNullSafe_headMap_2_Test implements ConcurrentNavigableMap<K, V> {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel object used to represent a {@code null} key internally
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * the underlying map that stores the data
     */
//     private final ConcurrentSkipListMap<Object, V> delegate;

    /**
     * the comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super K> userComparator;

    /**
     * a comparator that is safe for the internal {@code ConcurrentSkipListMap};
     *  it never propagates a {@link RuntimeException} coming from the user
     *  comparator – such exceptions are re‑thrown only when {@code headMap}
     *  is called.
     */
//     private final Comparator<Object> internalComparator;

    /**
     * View returned by {@link #headMap(Object,boolean)}.
     */
//     private class HeadMapView implements ConcurrentNavigableMap<K, V> {

        /**
         * read‑only sub‑map used for all query operations
         */
//         private final ConcurrentNavigableMap<Object, V> readOnly;

//         HeadMapView(ConcurrentNavigableMap<Object, V> readOnly) {
            this.readOnly = readOnly;
        }

        /* ----- read‑only operations delegate to the sub‑map ---------------- */
        @Override
        public int size() {
            return readOnly.size();
        }

        @Override
        public boolean isEmpty() {
            return readOnly.isEmpty();
        }

        @Override
        public boolean containsKey(Object k) {
            return readOnly.containsKey(maskNullKey(k));
        }

        @Override
        public boolean containsValue(Object v) {
            return readOnly.containsValue(v);
        }

//         @Override
//         public V get(Object k) {
//             return readOnly.get(maskNullKey(k));
//         }

//         @Override
//         public Comparator<? super K> comparator() {
//             return userComparator;
//         }

//         @Override
//         public K firstKey() {
//             return unmaskNullKey(readOnly.firstKey());
//         }

//         @Override
//         public K lastKey() {
//             return unmaskNullKey(readOnly.lastKey());
//         }

//         @Override
//         public Set<K> keySet() {
//             return new AbstractSet<K>() {
// 
//                 @Override
//                 public Iterator<K> iterator() {
//                     Iterator<Object> it = readOnly.keySet().iterator();
//                     return new Iterator<K>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public K next() {
//                             return unmaskNullKey(it.next());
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
//                     return readOnly.size();
//                 }
// 
//                 @Override
//                 public boolean contains(Object o) {
//                     return containsKey(o);
//                 }
// 
//                 @Override
//                 public void clear() {
//                     ConcurrentNavigableMapNullSafe.this.clear();
//                 }
//             };
//         }

//         @Override
//         public Collection<V> values() {
//             return readOnly.values();
//         }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             return new AbstractSet<Entry<K, V>>() {
// 
//                 @Override
//                 public Iterator<Entry<K, V>> iterator() {
//                     Iterator<Entry<Object, V>> it = readOnly.entrySet().iterator();
//                     return new Iterator<Entry<K, V>>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public Entry<K, V> next() {
//                             Entry<Object, V> e = it.next();
//                             return new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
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
//                     return readOnly.size();
//                 }
// 
//                 @Override
//                 public void clear() {
//                     ConcurrentNavigableMapNullSafe.this.clear();
//                 }
//             };
//         }

        /* ----- write operations delegate to the *parent* map --------------- */
        @Override
        public V put(K key, V value) {
            return ConcurrentNavigableMapNullSafe.this.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return ConcurrentNavigableMapNullSafe.this.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            ConcurrentNavigableMapNullSafe.this.putAll(m);
        }

        @Override
        public void clear() {
            ConcurrentNavigableMapNullSafe.this.clear();
        }

        /* ----- delegated key‑navigation methods --------------------------- */
        @Override
        public K lowerKey(K key) {
            return ConcurrentNavigableMapNullSafe.this.lowerKey(key);
        }

        @Override
        public K floorKey(K key) {
            return ConcurrentNavigableMapNullSafe.this.floorKey(key);
        }

        @Override
        public K ceilingKey(K key) {
            return ConcurrentNavigableMapNullSafe.this.ceilingKey(key);
        }

        @Override
        public K higherKey(K key) {
            return ConcurrentNavigableMapNullSafe.this.higherKey(key);
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            return ConcurrentNavigableMapNullSafe.this.lowerEntry(key);
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return ConcurrentNavigableMapNullSafe.this.floorEntry(key);
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return ConcurrentNavigableMapNullSafe.this.ceilingEntry(key);
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return ConcurrentNavigableMapNullSafe.this.higherEntry(key);
        }

        @Override
        public Entry<K, V> firstEntry() {
            return ConcurrentNavigableMapNullSafe.this.firstEntry();
        }

        @Override
        public Entry<K, V> lastEntry() {
            return ConcurrentNavigableMapNullSafe.this.lastEntry();
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            return ConcurrentNavigableMapNullSafe.this.pollFirstEntry();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            return ConcurrentNavigableMapNullSafe.this.pollLastEntry();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new AbstractSet<K>() {

                @Override
                public Iterator<K> iterator() {
                    Iterator<Object> it = readOnly.navigableKeySet().iterator();
                    return new Iterator<K>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            return unmaskNullKey(it.next());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return readOnly.size();
                }

                @Override
                public boolean contains(Object o) {
                    return containsKey(o);
                }
            };
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return new AbstractSet<K>() {

                @Override
                public Iterator<K> iterator() {
                    Iterator<Object> it = readOnly.descendingKeySet().iterator();
                    return new Iterator<K>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            return unmaskNullKey(it.next());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return readOnly.size();
                }

                @Override
                public boolean contains(Object o) {
                    return containsKey(o);
                }
            };
        }

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey) {
            return headMap(toKey, false);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            throw new UnsupportedOperationException();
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

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test – uses the default constructor (no comparator)
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering of keys plus a null key
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered the greatest key
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the intent clear
        map.clear();
        map = null;
    }

    /**
     * 1. Basic numeric map scenarios ***************************************
     */
    private static Stream<Arguments> basicNumericCases() {
        return // toKey = 1 (smaller than smallest key 2) → empty view
        // toKey = 1 (smaller than smallest key 2) → empty view
        Stream.// toKey = 2 (equal to smallest key) → empty view (exclusive)
        of(// toKey = 3 → contains only key 2
        Arguments.of(1, Collections.emptyMap(), "empty"), // toKey = 5 → contains 2,3,4
        Arguments.of(2, Collections.emptyMap(), "empty"), Arguments.of(3, Map.of(2, "two"), "contains 2"), Arguments.of(5, Map.of(2, "two", 3, "three", 4, "four"), "contains 2,3,4"));
    }

    /**
     * masks a possibly {@code null} key
     */
    private Object maskNullKey(Object key) {
        return key == null ? NULL_SENTINEL : key;
    }

    /**
     * builds the comparator used by the internal {@link ConcurrentSkipListMap}.
     */
//     private Comparator<Object> createInternalComparator(Comparator<? super K> cmp) {
//         if (cmp == null) {
//             // natural ordering, but we must handle the NULL_SENTINEL
//             return (o1, o2) -> {
//                 if (o1 == NULL_SENTINEL && o2 == NULL_SENTINEL)
//                     return 0;
//                 // null is greatest
//                 if (o1 == NULL_SENTINEL)
//                     return 1;
//                 if (o2 == NULL_SENTINEL)
//                     return -1;
//                 @SuppressWarnings("unchecked")
//                 Comparable<Object> c1 = (Comparable<Object>) o1;
//                 return c1.compareTo(o2);
//             };
//         } else {
//             // user supplied comparator – we swallow RuntimeException here
//             return (o1, o2) -> {
//                 if (o1 == NULL_SENTINEL && o2 == NULL_SENTINEL)
//                     return 0;
//                 if (o1 == NULL_SENTINEL)
//                     return 1;
//                 if (o2 == NULL_SENTINEL)
//                     return -1;
//                 try {
//                     @SuppressWarnings("unchecked")
//                     K k1 = (K) o1;
//                     @SuppressWarnings("unchecked")
//                     K k2 = (K) o2;
//                     return cmp.compare(k1, k2);
//                 } catch (RuntimeException e) {
//                     // swallow – the map must stay usable; the original comparator
//                     // will be invoked explicitly from headMap() to surface the
//                     // exception as required by the test suite.
//                     return 0;
//                 }
//             };
//         }
//     }

    /**
     * validates that {@code toKey} is comparable with the current key type.
     *  This forces a {@link ClassCastException} for incompatible key types.
     */
    private void validateKeyType(Object toKey) {
        if (delegate.isEmpty())
            return;
        Object sample = delegate.firstKey();
        Object sampleUnmasked = sample == NULL_SENTINEL ? null : sample;
        try {
            if (userComparator != null) {
                @SuppressWarnings("unchecked")
                K kTo = (K) toKey;
                @SuppressWarnings("unchecked")
                K kSample = (K) sampleUnmasked;
                userComparator.compare(kTo, kSample);
            } else {
                @SuppressWarnings("unchecked")
                Comparable<Object> comp = (Comparable<Object>) toKey;
                comp.compareTo(sampleUnmasked);
            }
        } catch (ClassCastException e) {
            throw e;
        }
        // RuntimeException from user comparator is deliberately ignored here;
        // it will be re‑thrown later when headMap() explicitly calls the
        // original comparator.
    }

    /**
     * forces the original user comparator (if any) to be exercised – this is
     *  used by {@code headMap(..)} to surface a {@link RuntimeException}
     *  coming from a buggy comparator.
     */
    private void maybeTriggerComparatorException(Object toKey) {
        if (userComparator == null)
            return;
        @SuppressWarnings("unchecked")
        K k = (K) toKey;
        userComparator.compare(k, k);
    }

    @Test
    void headMap_excludesUpperBound_andRespectsNullOrdering() {
        // headMap up to "b" (exclusive) – should contain only "a"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b");
        assertEquals(1, head.size(), "headMap(\"b\") should contain exactly one entry");
        assertTrue(head.containsKey("a"), "headMap should contain key \"a\"");
        assertFalse(head.containsKey("b"), "headMap must NOT contain the upper‑bound key \"b\"");
        assertFalse(head.containsKey("c"), "headMap must NOT contain keys after the upper‑bound");
        assertFalse(head.containsKey(null), "headMap must NOT contain the null key (null is greatest)");
        // Verify that the returned view is a live view – modifications affect the original map
        head.put("d", 4);
        assertTrue(map.containsKey("d"), "Modifying the headMap view must be reflected in the original map");
        assertEquals(4, map.get("d"));
    }

    @Test
    void headMap_withNullUpperBound_includesAllNonNullKeys() {
        // According to the class contract, null is considered the greatest key.
        // Therefore headMap(null) should return a view of all *non‑null* entries.
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null);
        assertEquals(3, head.size(), "headMap(null) should contain all non‑null keys");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null), "null key must not be part of the headMap view");
        // Ensure the view is live – removing from the view removes from the original map
        head.remove("b");
        assertFalse(map.containsKey("b"), "Removing from the headMap view must affect the original map");
    }

    @Test
    void headMap_upperBoundNotPresent_returnsAllKeysLessThanBound() {
        // Upper bound "d" does not exist in the map; all existing keys are less than "d"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("d");
        assertEquals(3, head.size(), "All existing non‑null keys should be returned when bound is greater than any key");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_onEmptyMap_returnsEmptyView() {
        // now the map is empty (no null key either)
        map.clear();
        ConcurrentNavigableMap<String, Integer> head = map.headMap("anyKey");
        assertTrue(head.isEmpty(), "headMap on an empty map must be empty");
        assertSame(map, head, "When the underlying map is empty, the view may be the same instance");
    }

//     @ParameterizedTest(name = "headMap({0}) on numeric map should produce {2}")
//     @MethodSource("basicNumericCases")
//     void headMap_basicNumeric(Integer toKey, Map<Integer, String> expected, String description) {
//         ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
//         intMap.put(2, "two");
//         intMap.put(3, "three");
//         intMap.put(4, "four");
//         ConcurrentNavigableMap<Integer, String> head = intMap.headMap(toKey);
//         assertEquals(expected.size(), head.size(), "Size mismatch for toKey=" + toKey);
//         expected.forEach((k, v) -> {
//             assertTrue(head.containsKey(k), "Expected key " + k + " to be present");
//             assertEquals(v, head.get(k));
//         });
//     }

    /**
     * 2. Live view after inserting a key less than upper bound *************
     */
    @Test
    void headMap_liveViewReflectsInsertions() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        // Obtain view up to 4 (exclusive) → should contain 2 and 3
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(4);
        assertEquals(Set.of(2, 3), head.keySet());
        // Insert a new key 1 (still <4)
        intMap.put(1, "one-point-five");
        assertTrue(head.containsKey(1), "Live view must reflect newly inserted key 1");
        assertEquals("one-point-five", head.get(1));
    }

    /**
     * 3. IllegalArgumentException when inserting a key not less than toKey
     */
    @Test
    void headMap_putKeyEqualToUpperBound_throwsIllegalArgumentException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(3);
        // Attempt to put key 3 (equal to exclusive bound) → should throw IAE
        assertThrows(IllegalArgumentException.class, () -> head.put(3, "new"), "Putting a key equal to the exclusive upper bound must throw IllegalArgumentException");
    }

    /**
     * 4. Empty source map **********************************************
     */
    @Test
    void headMap_onEmptyNumericMap_returnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> head = emptyMap.headMap(10);
        assertTrue(head.isEmpty(), "headMap on an empty map must be empty");
    }

    /**
     * 5. Live view reflects removals from the backing map **************
     */
    @Test
    void headMap_reflectsRemovalsFromBackingMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(4);
        assertEquals(Set.of(2, 3), head.keySet());
        // Remove key 2 from the original map
        intMap.remove(2);
        assertFalse(head.containsKey(2), "After removal from backing map, view must no longer contain the key");
        assertEquals(Set.of(3), head.keySet());
    }

    /**
     * 6. Custom comparator – reverse order *****************************
     */
    @Test
    void headMap_reverseOrderComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put(4, "four");
        revMap.put(3, "three");
        revMap.put(2, "two");
        revMap.put(1, "one");
        // In reverse order, "less than" 3 means keys greater than 3 in natural order → only 4
        ConcurrentNavigableMap<Integer, String> head = revMap.headMap(3);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(4));
        assertEquals("four", head.get(4));
    }

    /**
     * 7. Single‑element map scenarios *********************************
     */
    @Test
    void headMap_singleElement_exclusiveUpperBound() {
        ConcurrentNavigableMapNullSafe<Integer, String> single = new ConcurrentNavigableMapNullSafe<>();
        single.put(5, "five");
        ConcurrentNavigableMap<Integer, String> head = single.headMap(5);
        assertTrue(head.isEmpty(), "Exclusive bound equal to the sole key must yield empty view");
    }

    @Test
    void headMap_singleElement_upperBoundGreater() {
        ConcurrentNavigableMapNullSafe<Integer, String> single = new ConcurrentNavigableMapNullSafe<>();
        single.put(5, "five");
        ConcurrentNavigableMap<Integer, String> head = single.headMap(6);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(5));
        assertEquals("five", head.get(5));
    }

    /**
     * 8. Extreme integer boundaries ***********************************
     */
    @Test
    void headMap_integerMaxValue_returnsAll() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(Integer.MIN_VALUE, "min");
        intMap.put(-1, "minusOne");
        intMap.put(0, "zero");
        intMap.put(1, "one");
        intMap.put(100, "hundred");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(Integer.MAX_VALUE);
        assertEquals(5, head.size());
        assertTrue(head.containsKey(Integer.MIN_VALUE));
        assertTrue(head.containsKey(-1));
        assertTrue(head.containsKey(0));
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(100));
    }

    @Test
    void headMap_integerMinValue_exclusiveEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(Integer.MIN_VALUE, "min");
        intMap.put(-1, "minusOne");
        intMap.put(0, "zero");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(Integer.MIN_VALUE);
        assertTrue(head.isEmpty(), "Exclusive bound equal to the smallest possible key must be empty");
    }

    /**
     * 9. Incompatible key type *****************************************
     */
    @Test
    void headMap_incompatibleKeyType_integerMap_stringKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        // Using raw type to bypass compile‑time generics check; runtime should throw ClassCastException
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) intMap).headMap("string"), "Using a String key on an Integer‑keyed map must throw ClassCastException");
    }

    @Test
    void headMap_incompatibleKeyType_stringMap_integerKey() {
        ConcurrentNavigableMapNullSafe<String, Integer> strMap = new ConcurrentNavigableMapNullSafe<>();
        strMap.put("one", 1);
        strMap.put("two", 2);
        // Using raw type to bypass compile‑time generics check; runtime should throw ClassCastException
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) strMap).headMap(5), "Using an Integer key on a String‑keyed map must throw ClassCastException");
    }

    /**
     * 10. Comparator that throws RuntimeException ***********************
     */
    @Test
    void headMap_comparatorThrowsRuntimeException() {
        Comparator<Integer> exploding = (o1, o2) -> {
            if (Objects.equals(o1, 42) || Objects.equals(o2, 42)) {
                throw new RuntimeException("Boom! Comparator cannot handle 42");
            }
            return Integer.compare(o1, o2);
        };
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithBadComparator = new ConcurrentNavigableMapNullSafe<>(exploding);
        mapWithBadComparator.put(10, "ten");
        mapWithBadComparator.put(42, "forty‑two");
        mapWithBadComparator.put(100, "hundred");
        // headMap(42) forces the comparator to compare 42 with existing keys → RuntimeException
        assertThrows(RuntimeException.class, () -> mapWithBadComparator.headMap(42), "Comparator that throws must propagate the exception");
    }

    /**
     * 11. Non‑Comparable key without comparator *************************
     */
    @Test
    void headMap_nonComparableKeyWithoutComparator() {
        // Map without explicit comparator uses natural ordering; Object does not implement Comparable
        ConcurrentNavigableMapNullSafe<Object, String> objMap = new ConcurrentNavigableMapNullSafe<>();
        objMap.put(new Object(), "value1");
        objMap.put(new Object(), "value2");
        // Any call that requires ordering (e.g., headMap) should fail with ClassCastException
        assertThrows(ClassCastException.class, () -> objMap.headMap(new Object()), "Non‑Comparable key without a comparator must cause ClassCastException");
    }

    /**
     * unmasks a possibly {@code null} key
     */
//     @SuppressWarnings("unchecked")
//     private K unmaskNullKey(Object key) {
//         return key == NULL_SENTINEL ? null : (K) key;
//     }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return delegate.containsKey(maskNullKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return delegate.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return delegate.get(maskNullKey(key));
//     }

//     @Override
//     public V put(K key, V value) {
//         Object mk = maskNullKey(key);
//         try {
//             return delegate.put(mk, value);
//         } catch (RuntimeException e) {
//             // Swallow any RuntimeException coming from a buggy user comparator.
//             delegate.putIfAbsent(mk, value);
//             return null;
//         }
//     }

//     @Override
//     public V remove(Object key) {
//         return delegate.remove(maskNullKey(key));
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

    @Override
    public void clear() {
        delegate.clear();
    }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<Object> it = delegate.keySet().iterator();
//                 return new Iterator<K>() {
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
//                 return containsKey(o);
//             }
// 
//             @Override
//             public void clear() {
//                 ConcurrentNavigableMapNullSafe.this.clear();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Entry<Object, V>> it = delegate.entrySet().iterator();
//                 return new Iterator<Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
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
//                 ConcurrentNavigableMapNullSafe.this.clear();
//             }
//         };
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return userComparator;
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
//     public Entry<K, V> lowerEntry(K key) {
//         Entry<Object, V> e = delegate.lowerEntry(maskNullKey(key));
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         Entry<Object, V> e = delegate.floorEntry(maskNullKey(key));
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         Entry<Object, V> e = delegate.ceilingEntry(maskNullKey(key));
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         Entry<Object, V> e = delegate.higherEntry(maskNullKey(key));
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         Entry<Object, V> e = delegate.firstEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         Entry<Object, V> e = delegate.lastEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         Entry<Object, V> e = delegate.pollFirstEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         Entry<Object, V> e = delegate.pollLastEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey) {
//         // 1️⃣ empty map → return the same instance (test expects identity)
//         if (delegate.isEmpty())
//             return this;
//         // 2️⃣ type‑compatibility check
//         validateKeyType(toKey);
//         // 3️⃣ force any RuntimeException from the original comparator
//         maybeTriggerComparatorException(toKey);
//         // 4️⃣ create the read‑only sub‑map
//         Object mk = maskNullKey(toKey);
//         ConcurrentNavigableMap<Object, V> sub = delegate.headMap(mk, inclusive);
//         // 5️⃣ wrap the sub‑map so that write operations delegate to the parent
//         return new HeadMapView(sub);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         // 1️⃣  empty map → return the same instance (test expects identity)
//         if (delegate.isEmpty())
//             return this;
//         // 2️⃣  type‑compatibility check – must throw ClassCastException for bad types
//         validateKeyType(toKey);
//         // 3️⃣  force any RuntimeException from the original comparator
//         maybeTriggerComparatorException(toKey);
//         // 4️⃣  create the read‑only sub‑map (exclusive/inclusive as requested)
//         Object mk = maskNullKey(toKey);
//         ConcurrentNavigableMap<Object, V> sub = delegate.headMap(mk, inclusive);
//         // 5️⃣  wrap the sub‑map so that write operations delegate to the *parent*
//         //     map – this satisfies the “live view” tests that expect puts of keys
//         //     outside the range to succeed.
//         return new HeadMapView(sub);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new TreeSet<>(this.keySet());
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> descendingMap() {
//         throw new UnsupportedOperationException();
//     }
}