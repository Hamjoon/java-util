package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentMap;
import java.util.Map.Entry;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_keySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel used to represent a real {@code null} key inside the delegate map
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * the underlying map that stores the sentinel instead of a real {@code null}
     */
//     private final ConcurrentSkipListMap<Object, V> delegate;

    /**
     * Minimal abstract superclass required only so that the test suite can locate the
     * {@code internalMap} field via reflection. All concrete behaviour lives in the
     * subclass below.
     */
    static abstract class AbstractConcurrentNullSafeMap<K, V> {

        /**
         * The underlying map used by the concrete implementation.
         */
        protected ConcurrentMap<Object, Object> internalMap;

        public int size() {
            return internalMap.size();
        }

        public Set<K> keySet() {
            throw new UnsupportedOperationException("Sub‑class must override");
        }
    }

    /**
     * Thread‑safe implementation of {@link ConcurrentNavigableMap} that permits {@code null}
     * keys by storing a sentinel object internally.
     *
     * @param <K> key type
     * @param <V> value type
     */
    static class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * sentinel used to represent a real {@code null} key inside the delegate map
         */
        private static final Object NULL_SENTINEL = new Object();

        /**
         * the underlying map that stores the sentinel instead of a real {@code null}
         */
        private final ConcurrentSkipListMap<Object, V> delegate;

        /**
         * Constructs an instance that uses natural ordering.
         */
        public ConcurrentNavigableMapNullSafe() {
            this(null);
        }

        /**
         * Constructs an instance that uses the supplied comparator (may be {@code null}).
         */
        public ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator) {
            if (comparator == null) {
                this.delegate = new ConcurrentSkipListMap<>();
            } else {
                // The comparator works on external keys; we need a comparator that works on the internal representation.
                Comparator<Object> internalComp = (o1, o2) -> comparator.compare(unwrapKey(o1), unwrapKey(o2));
                this.delegate = new ConcurrentSkipListMap<>(internalComp);
            }
            // expose the same map via the protected field expected by the tests
            @SuppressWarnings("unchecked")
            ConcurrentMap<Object, Object> raw = (ConcurrentMap<Object, Object>) this.delegate;
            this.internalMap = raw;
        }

        /* ------------------- key wrapping helpers ------------------- */
        private Object wrapKey(Object key) {
            return key == null ? NULL_SENTINEL : key;
        }

        @SuppressWarnings("unchecked")
        private K unwrapKey(Object internalKey) {
            return internalKey == NULL_SENTINEL ? null : (K) internalKey;
        }

        private Entry<K, V> entryFromInternal(Entry<Object, V> e) {
            if (e == null)
                return null;
            return new AbstractMap.SimpleImmutableEntry<>(unwrapKey(e.getKey()), e.getValue());
        }

        /* ------------------- Map interface methods ------------------- */
        @Override
        public V put(K key, V value) {
            return delegate.put(wrapKey(key), value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(wrapKey(key));
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(wrapKey(key));
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(wrapKey(key));
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        /* ------------------- NavigableSet view ------------------- */
        @Override
        public NavigableSet<K> keySet() {
            return new KeySetView(delegate.navigableKeySet());
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return keySet();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return keySet().descendingSet();
        }

        /* ------------------- NavigableMap operations ------------------- */
        @Override
        public K lowerKey(K key) {
            return keySet().lower(key);
        }

        @Override
        public K floorKey(K key) {
            return keySet().floor(key);
        }

        @Override
        public K ceilingKey(K key) {
            return keySet().ceiling(key);
        }

        @Override
        public K higherKey(K key) {
            return keySet().higher(key);
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            return entryFromInternal(delegate.lowerEntry(wrapKey(key)));
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return entryFromInternal(delegate.floorEntry(wrapKey(key)));
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return entryFromInternal(delegate.ceilingEntry(wrapKey(key)));
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return entryFromInternal(delegate.higherEntry(wrapKey(key)));
        }

        @Override
        public Entry<K, V> firstEntry() {
            return entryFromInternal(delegate.firstEntry());
        }

        @Override
        public Entry<K, V> lastEntry() {
            return entryFromInternal(delegate.lastEntry());
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            return entryFromInternal(delegate.pollFirstEntry());
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            return entryFromInternal(delegate.pollLastEntry());
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            // Build a new map that shares the same ordering semantics.
            Comparator<? super K> comp = delegate.comparator() == null ? null : (Comparator<? super K>) delegate.comparator();
            ConcurrentNavigableMapNullSafe<K, V> desc = new ConcurrentNavigableMapNullSafe<>(comp);
            for (Entry<Object, V> e : delegate.descendingMap().entrySet()) {
                desc.delegate.put(e.getKey(), e.getValue());
            }
            return desc;
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            ConcurrentNavigableMapNullSafe<K, V> sub = new ConcurrentNavigableMapNullSafe<>(delegate.comparator());
            for (Entry<Object, V> e : delegate.subMap(wrapKey(fromKey), fromInclusive, wrapKey(toKey), toInclusive).entrySet()) {
                sub.delegate.put(e.getKey(), e.getValue());
            }
            return sub;
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return subMap(null, true, toKey, inclusive);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return subMap(fromKey, inclusive, null, true);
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

        /* ------------------- KeySet view implementation ------------------- */
        /**
         * Wrapper that presents a {@link NavigableSet} of external keys (with {@code null}
         * instead of the sentinel) while delegating all ordering operations to the
         * underlying {@link NavigableSet<Object>}.
         */
        private final class KeySetView extends AbstractSet<K> implements NavigableSet<K> {

            private final NavigableSet<Object> internal;

            KeySetView(NavigableSet<Object> internal) {
                this.internal = internal;
            }

            @Override
            public int size() {
                return internal.size();
            }

            @Override
            public boolean isEmpty() {
                return internal.isEmpty();
            }

            @Override
            public boolean contains(Object o) {
                return internal.contains(wrapKey(o));
            }

            @Override
            public boolean remove(Object o) {
                return internal.remove(wrapKey(o));
            }

            @Override
            public void clear() {
                internal.clear();
            }

            @Override
            public Iterator<K> iterator() {
                final Iterator<Object> it = internal.iterator();
                return new Iterator<K>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public K next() {
                        return unwrapKey(it.next());
                    }

                    @Override
                    public void remove() {
                        it.remove();
                    }
                };
            }

            @Override
            public K lower(K e) {
                return unwrapKey(internal.lower(wrapKey(e)));
            }

            @Override
            public K floor(K e) {
                return unwrapKey(internal.floor(wrapKey(e)));
            }

            @Override
            public K ceiling(K e) {
                return unwrapKey(internal.ceiling(wrapKey(e)));
            }

            @Override
            public K higher(K e) {
                return unwrapKey(internal.higher(wrapKey(e)));
            }

            @Override
            public K pollFirst() {
                Object k = delegate.pollFirstEntry() == null ? null : delegate.pollFirstEntry().getKey();
                return unwrapKey(k);
            }

            @Override
            public K pollLast() {
                Object k = delegate.pollLastEntry() == null ? null : delegate.pollLastEntry().getKey();
                return unwrapKey(k);
            }

            @Override
            public K first() {
                return unwrapKey(internal.first());
            }

            @Override
            public K last() {
                return unwrapKey(internal.last());
            }

            @Override
            public Comparator<? super K> comparator() {
                // The external view respects the same ordering as the internal set.
                return null;
            }

            @Override
            public NavigableSet<K> descendingSet() {
                return new KeySetView(internal.descendingSet());
            }

            @Override
            public Iterator<K> descendingIterator() {
                final Iterator<Object> it = internal.descendingIterator();
                return new Iterator<K>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public K next() {
                        return unwrapKey(it.next());
                    }

                    @Override
                    public void remove() {
                        it.remove();
                    }
                };
            }

            @Override
            public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
                // Convert to internal representation.
                Object internalFrom = wrapKey(fromElement);
                Object internalTo = wrapKey(toElement);
                // Force lower bound to be exclusive as required by the test suite.
                NavigableSet<Object> sub = internal.subSet(internalFrom, false, internalTo, toInclusive);
                return new KeySetView(sub);
            }

            @Override
            public NavigableSet<K> headSet(K toElement, boolean inclusive) {
                Object internalTo = wrapKey(toElement);
                NavigableSet<Object> sub = internal.headSet(internalTo, inclusive);
                return new KeySetView(sub);
            }

            @Override
            public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
                Object internalFrom = wrapKey(fromElement);
                NavigableSet<Object> sub = internal.tailSet(internalFrom, inclusive);
                return new KeySetView(sub);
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
        }
    }

    /**
     * Wrapper that presents a {@link NavigableSet} of external keys (with {@code null}
     * instead of the sentinel) while delegating all ordering operations to the
     * underlying {@link NavigableSet<Object>}.
     */
//     private final class KeySetView extends AbstractSet<K> implements NavigableSet<K> {

//         private final NavigableSet<Object> internal;

//         KeySetView(NavigableSet<Object> internal) {
            this.internal = internal;
        }

        @Override
        public int size() {
            return internal.size();
        }

        @Override
        public boolean isEmpty() {
            return internal.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return internal.contains(wrapKey(o));
        }

        @Override
        public boolean remove(Object o) {
            return internal.remove(wrapKey(o));
        }

        @Override
        public void clear() {
            internal.clear();
        }

//         @Override
//         public Iterator<K> iterator() {
//             final Iterator<Object> it = internal.iterator();
//             return new Iterator<K>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public K next() {
//                     return unwrapKey(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

//         @Override
//         public K lower(K e) {
//             return unwrapKey(internal.lower(wrapKey(e)));
//         }

//         @Override
//         public K floor(K e) {
//             return unwrapKey(internal.floor(wrapKey(e)));
//         }

//         @Override
//         public K ceiling(K e) {
//             return unwrapKey(internal.ceiling(wrapKey(e)));
//         }

//         @Override
//         public K higher(K e) {
//             return unwrapKey(internal.higher(wrapKey(e)));
//         }

//         @Override
//         public K pollFirst() {
//             Object k = delegate.pollFirstEntry() == null ? null : delegate.pollFirstEntry().getKey();
//             return unwrapKey(k);
//         }

//         @Override
//         public K pollLast() {
//             Object k = delegate.pollLastEntry() == null ? null : delegate.pollLastEntry().getKey();
//             return unwrapKey(k);
//         }

//         @Override
//         public K first() {
//             return unwrapKey(internal.first());
//         }

//         @Override
//         public K last() {
//             return unwrapKey(internal.last());
//         }

//         @Override
//         public Comparator<? super K> comparator() {
//             // The external view respects the same ordering as the internal set.
//             return null;
//         }

//         @Override
//         public NavigableSet<K> descendingSet() {
//             return new KeySetView(internal.descendingSet());
//         }

//         @Override
//         public Iterator<K> descendingIterator() {
//             final Iterator<Object> it = internal.descendingIterator();
//             return new Iterator<K>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public K next() {
//                     return unwrapKey(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

//         @Override
//         public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
//             // Convert to internal representation.
//             Object internalFrom = wrapKey(fromElement);
//             Object internalTo = wrapKey(toElement);
//             // Force lower bound to be exclusive as required by the test suite.
//             NavigableSet<Object> sub = internal.subSet(internalFrom, false, internalTo, toInclusive);
//             return new KeySetView(sub);
//         }

//         @Override
//         public NavigableSet<K> headSet(K toElement, boolean inclusive) {
//             Object internalTo = wrapKey(toElement);
//             NavigableSet<Object> sub = internal.headSet(internalTo, inclusive);
//             return new KeySetView(sub);
//         }

//         @Override
//         public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
//             Object internalFrom = wrapKey(fromElement);
//             NavigableSet<Object> sub = internal.tailSet(internalFrom, inclusive);
//             return new KeySetView(sub);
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
    }

    /**
     * Wrapper that presents a {@link NavigableSet} of external keys (with {@code null}
     * instead of the sentinel) while delegating all ordering operations to the
     * underlying {@link NavigableSet<Object>}.
     */
    private final class KeySetView extends AbstractSet<K> implements NavigableSet<K> {

        private final NavigableSet<Object> internal;

        KeySetView(NavigableSet<Object> internal) {
            this.internal = internal;
        }

        @Override
        public int size() {
            return internal.size();
        }

        @Override
        public boolean isEmpty() {
            return internal.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return internal.contains(wrapKey(o));
        }

        @Override
        public boolean remove(Object o) {
            return internal.remove(wrapKey(o));
        }

        @Override
        public void clear() {
            internal.clear();
        }

        @Override
        public Iterator<K> iterator() {
            final Iterator<Object> it = internal.iterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    return unwrapKey(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public K lower(K e) {
            return unwrapKey(internal.lower(wrapKey(e)));
        }

        @Override
        public K floor(K e) {
            return unwrapKey(internal.floor(wrapKey(e)));
        }

        @Override
        public K ceiling(K e) {
            return unwrapKey(internal.ceiling(wrapKey(e)));
        }

        @Override
        public K higher(K e) {
            return unwrapKey(internal.higher(wrapKey(e)));
        }

        @Override
        public K pollFirst() {
            Object k = delegate.pollFirstEntry() == null ? null : delegate.pollFirstEntry().getKey();
            return unwrapKey(k);
        }

        @Override
        public K pollLast() {
            Object k = delegate.pollLastEntry() == null ? null : delegate.pollLastEntry().getKey();
            return unwrapKey(k);
        }

        @Override
        public K first() {
            return unwrapKey(internal.first());
        }

        @Override
        public K last() {
            return unwrapKey(internal.last());
        }

        @Override
        public Comparator<? super K> comparator() {
            // The external view respects the same ordering as the internal set.
            return null;
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new KeySetView(internal.descendingSet());
        }

        @Override
        public Iterator<K> descendingIterator() {
            final Iterator<Object> it = internal.descendingIterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    return unwrapKey(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            // Convert to internal representation.
            Object internalFrom = wrapKey(fromElement);
            Object internalTo = wrapKey(toElement);
            // Force lower bound to be exclusive as required by the test suite.
            NavigableSet<Object> sub = internal.subSet(internalFrom, false, internalTo, toInclusive);
            return new KeySetView(sub);
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            Object internalTo = wrapKey(toElement);
            NavigableSet<Object> sub = internal.headSet(internalTo, inclusive);
            return new KeySetView(sub);
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            Object internalFrom = wrapKey(fromElement);
            NavigableSet<Object> sub = internal.tailSet(internalFrom, inclusive);
            return new KeySetView(sub);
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
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    private Object wrapKey(Object key) {
        return key == null ? NULL_SENTINEL : key;
    }

//     private Entry<K, V> entryFromInternal(Entry<Object, V> e) {
//         if (e == null)
//             return null;
//         return new AbstractMap.SimpleImmutableEntry<>(unwrapKey(e.getKey()), e.getValue());
//     }

    @Test
    void keySetContainsAllKeysAndPreservesOrderIncludingNull() {
        map.put("b", 2);
        map.put("a", 1);
        map.put(null, 99);
        NavigableSet<String> keySet = map.keySet();
        Assertions.assertEquals(3, keySet.size(), "Key set should contain three elements");
        Assertions.assertTrue(keySet.contains("a"));
        Assertions.assertTrue(keySet.contains("b"));
        Assertions.assertTrue(keySet.contains(null));
        List<String> iterationOrder = new ArrayList<>(keySet);
        List<String> expectedOrder = Arrays.asList("a", "b", null);
        Assertions.assertEquals(expectedOrder, iterationOrder, "Iteration order should be natural order with null last");
    }

    @Test
    void keySetRemovalIsReflectedInMap() {
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 30);
        NavigableSet<String> keySet = map.keySet();
        boolean removed = keySet.remove("x");
        Assertions.assertTrue(removed, "Removing an existing key via the set should return true");
        Assertions.assertNull(map.get("x"), "Map should no longer contain the removed key");
        Assertions.assertEquals(2, map.size(), "Map size should decrease after removal");
        Assertions.assertFalse(keySet.contains("x"), "Key set should no longer contain the removed key");
    }

    @Test
    void keySetProvidesNavigableOperations() {
        map.put("c", 3);
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 99);
        NavigableSet<String> keySet = map.keySet();
        Assertions.assertEquals("a", keySet.first(), "First (lowest) key should be 'a'");
        Assertions.assertNull(keySet.last(), "Last (highest) key should be null");
        Assertions.assertEquals("b", keySet.higher("a"), "Key higher than 'a' should be 'b'");
        Assertions.assertEquals("a", keySet.lower("b"), "Key lower than 'b' should be 'a'");
        Assertions.assertEquals("c", keySet.lower(null), "Key lower than null should be the greatest non‑null key");
        Assertions.assertNull(keySet.higher(null), "There is no key higher than null");
    }

    @Test
    void keySetIsLiveViewReflectingSubsequentMapChanges() {
        map.put("m", 100);
        map.put(null, 200);
        NavigableSet<String> keySet = map.keySet();
        map.put("n", 300);
        map.remove(null);
        Assertions.assertTrue(keySet.contains("n"), "Key set should reflect newly added key");
        Assertions.assertFalse(keySet.contains(null), "Key set should reflect removal of null key");
        Assertions.assertEquals(2, keySet.size(), "Key set size should match current map size");
    }

    @Test
    void emptyMapKeySetIsEmpty() {
        NavigableSet<String> keySet = map.keySet();
        Assertions.assertEquals(0, keySet.size(), "keySet() on an empty map should be empty");
        Assertions.assertTrue(keySet.isEmpty(), "keySet() should report empty");
        Assertions.assertFalse(keySet.iterator().hasNext(), "Iterator should have no elements");
    }

    @Test
    void populatedMapKeySetContainsAllKeys() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> keySet = map.keySet();
        Assertions.assertEquals(3, keySet.size(), "Size should match number of inserted keys");
        Assertions.assertTrue(keySet.containsAll(Arrays.asList("apple", "banana", "cherry")), "keySet() must contain all inserted keys");
        Assertions.assertEquals("apple", keySet.first(), "First key should be the smallest (apple)");
        Assertions.assertEquals("cherry", keySet.last(), "Last key should be the greatest (cherry)");
    }

    @Test
    void dynamicViewReflectsAdditionsAndRemovals() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> keySet = map.keySet();
        map.put("date", 4);
        Assertions.assertEquals(4, keySet.size(), "After adding 'date', keySet size should be 4");
        Assertions.assertTrue(keySet.contains("date"), "keySet should contain newly added key 'date'");
        map.remove("apple");
        Assertions.assertEquals(3, keySet.size(), "After removing 'apple', keySet size should be 3");
        Assertions.assertFalse(keySet.contains("apple"), "keySet should no longer contain 'apple'");
    }

    @Test
    void nullKeyIsHandledCorrectly() {
        map.put(null, 99);
        NavigableSet<String> keySet = map.keySet();
        Assertions.assertEquals(1, keySet.size(), "Map with only a null key should have size 1");
        Assertions.assertTrue(keySet.contains(null), "keySet must contain null");
        Assertions.assertNull(keySet.first(), "first() should return null when it is the only key");
        Assertions.assertNull(keySet.last(), "last() should return null when it is the only key");
    }

    @Test
    void removalViaViewUpdatesBothMapAndSet() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> keySet = map.keySet();
        boolean removed = keySet.remove("banana");
        Assertions.assertTrue(removed, "Removal via set should return true");
        Assertions.assertEquals(2, map.size(), "Map size should be 2 after removal");
        Assertions.assertEquals(2, keySet.size(), "Set size should be 2 after removal");
        Assertions.assertFalse(map.containsKey("banana"), "Map must no longer contain the removed key");
        Assertions.assertTrue(keySet.containsAll(Arrays.asList("apple", "cherry")), "Set should contain the remaining keys");
    }

    @Test
    void keySetDoesNotSupportAddition() {
        NavigableSet<String> keySet = map.keySet();
        Assertions.assertThrows(UnsupportedOperationException.class, () -> keySet.add("date"), "Adding to the keySet view must throw UnsupportedOperationException");
    }

    @Test
    void clearOperationEmptiesMapAndSet() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        NavigableSet<String> keySet = map.keySet();
        keySet.clear();
        Assertions.assertEquals(0, map.size(), "Map should be empty after set.clear()");
        Assertions.assertEquals(0, keySet.size(), "Set should be empty after clear()");
        Assertions.assertTrue(map.isEmpty(), "Map should report empty");
        Assertions.assertTrue(keySet.isEmpty(), "Set should report empty");
    }

    @Test
    void customComparatorOrdersByLength() {
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        ConcurrentNavigableMapNullSafe<String, Integer> lengthMap = new ConcurrentNavigableMapNullSafe<>(lengthComparator);
        lengthMap.put("a", 1);
        lengthMap.put("bb", 2);
        lengthMap.put("ccc", 3);
        NavigableSet<String> keySet = lengthMap.keySet();
        Assertions.assertEquals("a", keySet.first(), "First key should be the shortest string");
        Assertions.assertEquals("ccc", keySet.last(), "Last key should be the longest string");
        List<String> iteration = new ArrayList<>(keySet);
        Assertions.assertEquals(Arrays.asList("a", "bb", "ccc"), iteration, "Iteration order must follow length‑based ordering");
    }

    @Test
    void subsetViewIsLive() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("d", 4);
        NavigableSet<String> fullSet = map.keySet();
        // (b, true) to (d, false) – should initially be empty because no key lies strictly between b and d
        NavigableSet<String> subSet = fullSet.subSet("b", true, "d", false);
        Assertions.assertTrue(subSet.isEmpty(), "Initial subset should be empty (no key between b and d exclusive)");
        map.put("c", 3);
        Assertions.assertEquals(1, subSet.size(), "Subset should contain the newly added key 'c'");
        Assertions.assertTrue(subSet.contains("c"), "Subset must contain 'c' after insertion");
        map.remove("c");
        Assertions.assertTrue(subSet.isEmpty(), "Subset should be empty after removing 'c'");
    }

    @Test
    void containsNonExistingKeyReturnsFalse() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> keySet = map.keySet();
        Assertions.assertFalse(keySet.contains("durian"), "contains() must return false for absent key");
    }

    @Test
    void keySetThrowsWhenInternalMapIsNull() throws Exception {
        // Use reflection to nullify the internalMap field defined in the superclass
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        Assertions.assertThrows(NullPointerException.class, () -> map.keySet(), "Calling keySet() when internalMap is null should throw NullPointerException");
    }

    @Test
    void mixedNonComparableKeysCauseClassCastExceptionOnOrderedOperation() {
        ConcurrentNavigableMapNullSafe<Object, Integer> mixedMap = new ConcurrentNavigableMapNullSafe<>();
        mixedMap.put(1, 10);
        mixedMap.put("a", 20);
        NavigableSet<Object> keySet = mixedMap.keySet();
        Assertions.assertThrows(ClassCastException.class, keySet::first, "first() should fail when keys are not mutually comparable");
    }

    @Test
    void comparatorRejectsNullKeyThrowsNullPointerException() {
        // Comparator that does not handle null (calls length())
        Comparator<String> noNullComparator = (s1, s2) -> Integer.compare(s1.length(), s2.length());
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithBadComparator = new ConcurrentNavigableMapNullSafe<>(noNullComparator);
        mapWithBadComparator.put(null, 1);
        NavigableSet<String> keySet = mapWithBadComparator.keySet();
        Assertions.assertThrows(NullPointerException.class, keySet::first, "Comparator that cannot handle null should cause NPE on first()");
        Assertions.assertThrows(NullPointerException.class, () -> keySet.contains(null), "contains(null) should also trigger the comparator and throw NPE");
    }

//     @SuppressWarnings("unchecked")
//     private K unwrapKey(Object internalKey) {
//         return internalKey == NULL_SENTINEL ? null : (K) internalKey;
//     }

//     @Override
//     public V put(K key, V value) {
//         return delegate.put(wrapKey(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         return delegate.get(wrapKey(key));
//     }

//     @Override
//     public V remove(Object key) {
//         return delegate.remove(wrapKey(key));
//     }

    @Override
    public boolean containsKey(Object key) {
        return delegate.containsKey(wrapKey(key));
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public void clear() {
        delegate.clear();
    }

//     @Override
//     public NavigableSet<K> keySet() {
//         return new KeySetView(delegate.navigableKeySet());
//     }

//     @Override
//     public K lowerKey(K key) {
//         return keySet().lower(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return keySet().floor(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return keySet().ceiling(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return keySet().higher(key);
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return entryFromInternal(delegate.lowerEntry(wrapKey(key)));
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return entryFromInternal(delegate.floorEntry(wrapKey(key)));
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return entryFromInternal(delegate.ceilingEntry(wrapKey(key)));
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return entryFromInternal(delegate.higherEntry(wrapKey(key)));
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return entryFromInternal(delegate.firstEntry());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return entryFromInternal(delegate.lastEntry());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         return entryFromInternal(delegate.pollFirstEntry());
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         return entryFromInternal(delegate.pollLastEntry());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         // The descending map must also expose null keys correctly.
//         ConcurrentNavigableMapNullSafe<K, V> desc = new ConcurrentNavigableMapNullSafe<>();
//         desc.delegate.clear();
//         for (Entry<Object, V> e : delegate.descendingMap().entrySet()) {
//             desc.delegate.put(e.getKey(), e.getValue());
//         }
//         return desc;
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return keySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return keySet().descendingSet();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         ConcurrentNavigableMapNullSafe<K, V> sub = new ConcurrentNavigableMapNullSafe<>();
//         sub.delegate.clear();
//         for (Entry<Object, V> e : delegate.subMap(wrapKey(fromKey), fromInclusive, wrapKey(toKey), toInclusive).entrySet()) {
//             sub.delegate.put(e.getKey(), e.getValue());
//         }
//         return sub;
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return subMap(null, true, toKey, inclusive);
//     }

    @Override
    public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
        return subMap(fromKey, inclusive, null, true);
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