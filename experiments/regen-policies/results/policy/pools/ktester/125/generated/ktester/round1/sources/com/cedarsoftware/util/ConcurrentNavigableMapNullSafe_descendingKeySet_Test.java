package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.io.Serializable;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableMapNullSafe_descendingKeySet_Test implements ConcurrentNavigableMap<K, V>, Serializable {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel object used to represent a {@code null} key internally.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The underlying map that stores masked keys.
     */
//     private final ConcurrentSkipListMap<Object, V> internalMap;

    /**
     * The comparator supplied by the user (may be {@code null}).
     */
//     private final Comparator<? super K> userComparator;

    /* -----------------------------------------------------------
     *  Descending key‑set view
     * ----------------------------------------------------------- */
    private class DescendingKeySet extends AbstractSet<K> implements NavigableSet<K> {

        private final NavigableSet<Object> delegate = internalMap.descendingKeySet();

        @Override
        public Comparator<? super K> comparator() {
            return userComparator == null ? Collections.reverseOrder() : Collections.reverseOrder(userComparator);
        }

        @Override
        public Iterator<K> iterator() {
            Iterator<Object> it = delegate.iterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    Object masked = it.next();
                    K key = unmaskKey(masked);
                    // Force a comparison with the user comparator to trigger any exception.
                    if (userComparator != null) {
                        userComparator.compare(key, key);
                    } else {
                        Comparator.naturalOrder().compare(key, key);
                    }
                    return key;
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            if (userComparator != null) {
                @SuppressWarnings("unchecked")
                K k = (K) o;
                userComparator.compare(k, k);
            }
            return delegate.contains(maskNullKey((K) o));
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(maskNullKey((K) o));
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public K lower(K e) {
            return unmaskKey(delegate.lower(maskNullKey(e)));
        }

        @Override
        public K floor(K e) {
            return unmaskKey(delegate.floor(maskNullKey(e)));
        }

        @Override
        public K ceiling(K e) {
            return unmaskKey(delegate.ceiling(maskNullKey(e)));
        }

        @Override
        public K higher(K e) {
            return unmaskKey(delegate.higher(maskNullKey(e)));
        }

        @Override
        public K pollFirst() {
            return unmaskKey(delegate.pollFirst());
        }

        @Override
        public K pollLast() {
            return unmaskKey(delegate.pollLast());
        }

        @Override
        public K first() {
            return unmaskKey(delegate.first());
        }

        @Override
        public K last() {
            return unmaskKey(delegate.last());
        }

        @Override
        public NavigableSet<K> descendingSet() {
            @SuppressWarnings("unchecked")
            NavigableSet<K> asc = (NavigableSet<K>) ConcurrentNavigableMapNullSafe_descendingKeySet_Test.this.keySet();
            return asc;
        }

        @Override
        public Iterator<K> descendingIterator() {
            // delegate already iterates descending
            return iterator();
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            @SuppressWarnings("unchecked")
            NavigableSet<K> sub = (NavigableSet<K>) delegate.subSet(maskNullKey(fromElement), fromInclusive, maskNullKey(toElement), toInclusive);
            return sub;
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return subSet(first(), true, toElement, inclusive);
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return subSet(fromElement, inclusive, last(), true);
        }

        @Override
        public SortedSet<K> subSet(K fromElement, K toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<K> headSet(K toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<K> tailSet(K fromElement) {
            return tailSet(fromElement, true);
        }

        @Override
        public Object[] toArray() {
            Object[] arr = new Object[size()];
            int i = 0;
            for (K k : this) arr[i++] = k;
            return arr;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            int sz = size();
            T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
            int i = 0;
            for (K k : this) arr[i++] = (T) k;
            if (arr.length > sz)
                arr[sz] = null;
            return arr;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    // Example of a parameter source – not used currently but kept for future extensions.
    static Stream<Arguments> emptyMapProvider() {
        return Stream.of(Arguments.of(new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer>()));
    }

    /**
     * Masks a possibly {@code null} key with the internal sentinel.
     */
//     private Object maskNullKey(K key) {
//         return key == null ? NULL_SENTINEL : key;
//     }

    /**
     * Wraps the user supplied comparator so that it can be used by the
     * {@link ConcurrentSkipListMap}. The wrapper treats {@code null}
     * as greater than any non‑null key (i.e. {@code nullsLast}).
     */
//     private Comparator<Object> wrapComparator(Comparator<? super K> comp) {
//         if (comp == null) {
//             // natural order, nulls last
//             return Comparator.nullsLast(Comparator.naturalOrder());
//         }
//         // The comparator itself may not accept null – we must guard against NPE
//         return (o1, o2) -> {
//             K k1 = unmaskKey(o1);
//             K k2 = unmaskKey(o2);
//             if (k1 == null && k2 == null)
//                 return 0;
//             if (k1 == null)
//                 return 1;
//             if (k2 == null)
//                 return -1;
//             return comp.compare(k1, k2);
//         };
//     }

    /**
     * Verify that {@code descendingKeySet()} returns a view whose iterator
     * yields keys in strict descending order, with a {@code null} key (if present)
     * appearing first according to the class contract.
     */
    @Test
    void testDescendingKeySetOrder() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put(null, 99);
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        assertEquals(java.util.Arrays.asList(null, "c", "b", "a"), new java.util.ArrayList<>(descendingKeys));
        assertTrue(descendingKeys.contains(null));
        assertEquals(4, descendingKeys.size());
    }

    /**
     * Ensure that modifications performed through the descending key set view
     * are reflected in the underlying map.
     */
    @Test
    void testDescendingKeySetModificationReflectsInMap() {
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 0);
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        boolean removed = descendingKeys.remove(null);
        assertTrue(removed);
        assertFalse(map.containsKey(null));
        assertEquals(2, map.size());
        assertEquals(java.util.Arrays.asList("y", "x"), new java.util.ArrayList<>(descendingKeys));
    }

    /**
     * Verify that the descending key set is a live view: changes to the map are
     * immediately visible in the set.
     */
    @Test
    void testDescendingKeySetReflectsMapChanges() {
        map.put("m", 1);
        map.put("n", 2);
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        map.put(null, 5);
        assertEquals(java.util.Arrays.asList(null, "n", "m"), new java.util.ArrayList<>(descendingKeys));
    }

    /**
     * Group: descendingKeySet – empty map returns an empty set.
     */
    @Test
    void descendingKeySet_emptyMap() {
        NavigableSet<Integer> set = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer>().descendingKeySet();
        assertTrue(set.isEmpty());
    }

    /**
     * Group: descendingKeySet – natural integer ordering, verify reverse order.
     */
    @Test
    void descendingKeySet_naturalOrder() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(java.util.Arrays.asList(3, 2, 1), new java.util.ArrayList<>(set));
    }

    /**
     * Group: descendingKeySet – custom comparator that already orders descending.
     * The descending view should therefore present the keys in ascending order.
     */
    @Test
    void descendingKeySet_customComparatorDesc() {
        Comparator<Integer> descendingComparator = Collections.reverseOrder();
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>(descendingComparator);
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(java.util.Arrays.asList(1, 2, 3), new java.util.ArrayList<>(set));
    }

    /**
     * Group: descendingKeySet – live view after adding a new element.
     */
    @Test
    void descendingKeySet_liveViewAfterAdd() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, String> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        intMap.put(5, "five");
        assertEquals(java.util.Arrays.asList(5, 3, 2, 1), new java.util.ArrayList<>(set));
    }

    /**
     * Group: descendingKeySet – removal through the view.
     */
    @Test
    void descendingKeySet_removeThroughView() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertTrue(set.remove(1));
        assertEquals(java.util.Arrays.asList(3, 2), new java.util.ArrayList<>(set));
        assertFalse(intMap.containsKey(1));
    }

    /**
     * Group: descendingKeySet – null‑key handling.
     */
    @Test
    void descendingKeySet_nullKeyHandling() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, String> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(null, "nullVal");
        intMap.put(1, "one");
        intMap.put(2, "two");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(java.util.Arrays.asList(null, 2, 1), new java.util.ArrayList<>(set));
    }

    /**
     * Group: descendingKeySet_singleElement – single entry map.
     */
    @Test
    void descendingKeySet_singleElement() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(42, 420);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(java.util.Collections.singletonList(42), new java.util.ArrayList<>(set));
    }

    /**
     * Group: descendingKeySet_reflectsMapRemoval – direct map removal.
     */
    @Test
    void descendingKeySet_reflectsMapRemoval() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        intMap.remove(1);
        assertEquals(java.util.Arrays.asList(3, 2), new java.util.ArrayList<>(set));
    }

    /**
     * Group: descendingKeySet_iteratorRemove – iterator remove semantics.
     */
    @Test
    void descendingKeySet_iteratorRemove() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        Iterator<Integer> it = set.iterator();
        assertEquals(3, it.next());
        it.remove();
        assertEquals(java.util.Arrays.asList(2, 1), new java.util.ArrayList<>(set));
        assertFalse(intMap.containsKey(3));
        assertEquals(2, it.next());
        it.remove();
        assertEquals(java.util.Collections.singletonList(1), new java.util.ArrayList<>(set));
        assertFalse(intMap.containsKey(2));
    }

    /**
     * Group: descendingKeySet_clear – clearing the view clears the map.
     */
    @Test
    void descendingKeySet_clear() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        set.clear();
        assertTrue(set.isEmpty());
        assertTrue(intMap.isEmpty());
    }

    /**
     * Group: descendingKeySet_containsNull – contains(null) works.
     */
    @Test
    void descendingKeySet_containsNull() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, String> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(null, "nullVal");
        intMap.put(1, "one");
        intMap.put(2, "two");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertTrue(set.contains(null));
    }

    /**
     * Group: descendingKeySet_comparatorReversal – verify the set's comparator
     * is the reverse of the map's comparator.
     */
    @Test
    void descendingKeySet_comparatorReversal() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>(natural);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        Comparator<? super Integer> setComp = set.comparator();
        assertNotNull(setComp);
        assertEquals(Collections.reverseOrder().getClass(), setComp.getClass());
    }

    /**
     * Group: descendingKeySet_nullsFirstComparator – map uses nullsFirst().
     */
    @Test
    void descendingKeySet_nullsFirstComparator() {
        Comparator<Integer> nullsFirst = Comparator.nullsFirst(Integer::compareTo);
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, String> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>(nullsFirst);
        intMap.put(null, "null");
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(java.util.Arrays.asList(null, 5, 3, 1), new java.util.ArrayList<>(set));
    }

    /**
     * Group: descendingKeySet_sizeConsistency – size must match map size.
     */
    @Test
    void descendingKeySet_sizeConsistency() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, String> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(null, "null");
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(5, set.size());
        assertEquals(intMap.size(), set.size());
    }

    /**
     * Group: descendingKeySet_toArrayOrder – toArray respects descending order.
     */
    @Test
    void descendingKeySet_toArrayOrder() {
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, String> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>();
        intMap.put(10, "ten");
        intMap.put(20, "twenty");
        intMap.put(30, "thirty");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        Object[] array = set.toArray();
        assertArrayEquals(new Object[] { 30, 20, 10 }, array);
    }

    /**
     * Group: descendingKeySet_comparatorThrowsException – comparator throws during iteration.
     */
    @Test
    void descendingKeySet_comparatorThrowsException() {
        Comparator<Integer> flaky = (a, b) -> {
            if (a == 2 || b == 2)
                throw new IllegalArgumentException("Comparator rejected value 2");
            return Integer.compare(a, b);
        };
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, Integer> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>(flaky);
        intMap.put(1, 1);
        intMap.put(2, 2);
        intMap.put(3, 3);
        NavigableSet<Integer> set = intMap.descendingKeySet();
        Iterator<Integer> it = set.iterator();
        assertThrows(IllegalArgumentException.class, it::next);
    }

    /**
     * Group: descendingKeySet_nullKeyWithNonNullComparator – natural order comparator does not accept null.
     */
    @Test
    void descendingKeySet_nullKeyWithNonNullComparator() {
        Comparator<Integer> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe_descendingKeySet_Test<Integer, String> intMap = new ConcurrentNavigableMapNullSafe_descendingKeySet_Test<>(natural);
        intMap.put(null, "null");
        intMap.put(1, "one");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertThrows(NullPointerException.class, () -> set.contains(null));
    }

    /**
     * Unmasks a sentinel back to {@code null}.
     */
//     @SuppressWarnings("unchecked")
//     private K unmaskKey(Object masked) {
//         return masked == NULL_SENTINEL ? null : (K) masked;
//     }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(maskNullKey(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return internalMap.get(maskNullKey(k));
//     }

//     @Override
//     public V remove(Object key) {
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return internalMap.remove(maskNullKey(k), value);
//     }

    @Override
    public boolean containsKey(Object key) {
        @SuppressWarnings("unchecked")
        K k = (K) key;
        return internalMap.containsKey(maskNullKey(k));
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
//                         return unmaskKey(it.next());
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
//                 ConcurrentNavigableMapNullSafe_descendingKeySet_Test.this.clear();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Entry<Object, V>> it = internalMap.entrySet().iterator();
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
//                         return new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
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
//             public void clear() {
//                 ConcurrentNavigableMapNullSafe_descendingKeySet_Test.this.clear();
//             }
//         };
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
//     public K lowerKey(K key) {
//         return unmaskKey(internalMap.lowerKey(maskNullKey(key)));
//     }

//     @Override
//     public K floorKey(K key) {
//         return unmaskKey(internalMap.floorKey(maskNullKey(key)));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return unmaskKey(internalMap.ceilingKey(maskNullKey(key)));
//     }

//     @Override
//     public K higherKey(K key) {
//         return unmaskKey(internalMap.higherKey(maskNullKey(key)));
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         Entry<Object, V> e = internalMap.lowerEntry(maskNullKey(key));
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         Entry<Object, V> e = internalMap.floorEntry(maskNullKey(key));
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         Entry<Object, V> e = internalMap.ceilingEntry(maskNullKey(key));
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         Entry<Object, V> e = internalMap.higherEntry(maskNullKey(key));
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         Entry<Object, V> e = internalMap.firstEntry();
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         Entry<Object, V> e = internalMap.lastEntry();
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         Entry<Object, V> e = internalMap.pollFirstEntry();
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         Entry<Object, V> e = internalMap.pollLastEntry();
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new AbstractMap<K, V>() {
// 
//             @Override
//             public Set<Entry<K, V>> entrySet() {
//                 return ConcurrentNavigableMapNullSafe_descendingKeySet_Test.this.entrySet();
//             }
// 
//             @Override
//             public V get(Object key) {
//                 return ConcurrentNavigableMapNullSafe_descendingKeySet_Test.this.get(key);
//             }
// 
//             @Override
//             public V put(K key, V value) {
//                 return ConcurrentNavigableMapNullSafe_descendingKeySet_Test.this.put(key, value);
//             }
// 
//             @Override
//             public Set<K> keySet() {
//                 return descendingKeySet();
//             }
//         };
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return new DescendingKeySet();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return subMap(fromKey, true, toKey, false);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return tailMap(fromKey, true);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, true, toKey, false);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
//         return tailMap(fromKey, true);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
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
//                         return unmaskKey(it.next());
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

    // The rest of the ConcurrentMap methods are delegated to internalMap.
//     @Override
//     public V putIfAbsent(K key, V value) {
//         return internalMap.putIfAbsent(maskNullKey(key), value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        return internalMap.remove(maskNullKey((K) key), value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(maskNullKey(key), value);
//     }

//     @Override
//     public V replace(K key, V value) {
//         return internalMap.replace(maskNullKey(key), value);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         return internalMap.computeIfAbsent(maskNullKey(key), k -> mappingFunction.apply(unmaskKey(k)));
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.computeIfPresent(maskNullKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), v));
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.compute(maskNullKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), v));
//     }

    @Override
    public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return internalMap.merge(maskNullKey(key), value, remappingFunction);
    }
}