import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_keySet_Test {

//     private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Sentinel object used to represent a {@code null} key inside the delegate map.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * Comparator that treats the sentinel as greater than any other key.
     */
    private static final Comparator<Object> NULL_SAFE_COMPARATOR = (o1, o2) -> {
        if (o1 == NULL_KEY) {
            // null key is last
            return o2 == NULL_KEY ? 0 : 1;
        }
        if (o2 == NULL_KEY) {
            return -1;
        }
        @SuppressWarnings("unchecked")
        Comparable<Object> c1 = ((Comparable<Object>) (o1));
        return c1.compareTo(o2);
    };

    /**
     * Wrapper around the delegate {@code NavigableSet<Object>} that presents a {@code Set<K>}.
     */
    private class NullSafeNavigableKeySet implements NavigableSet<K> {

        /**
         * The underlying set from the delegate map (contains the sentinel instead of {@code null}).
         */
        @SuppressWarnings("unchecked")
        private final NavigableSet<Object> delegate = ((ConcurrentSkipListMap<Object, V>) (internalMap)).navigableKeySet();

        /* ---------- Simple Set operations ---------- */
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(maskKey(o));
        }

        @Override
        public Iterator<K> iterator() {
            final Iterator<Object> it = delegate.iterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public com.cedarsoftware.util.K next() {
                    return unmaskKey(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public Object[] toArray() {
            Object[] arr = delegate.toArray();
            for (int i = 0; i < arr.length; i++) {
                arr[i] = unmaskKey(arr[i]);
            }
            return arr;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            Object[] raw = delegate.toArray();
            int size = raw.length;
            T[] result = (a.length >= size) ? a : ((T[]) (Array.newInstance(a.getClass().getComponentType(), size)));
            for (int i = 0; i < size; i++) {
                result[i] = ((T) (unmaskKey(raw[i])));
            }
            if (result.length > size) {
                result[size] = null;
            }
            return result;
        }

        @Override
        public boolean add(K k) {
            // The keySet view is read‑only – adding a key directly is not supported.
            throw new UnsupportedOperationException("add() not supported on keySet view");
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(maskKey(o));
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object o : c) {
                if (!contains(o)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            throw new UnsupportedOperationException("addAll() not supported on keySet view");
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            boolean modified = false;
            Iterator<K> it = iterator();
            while (it.hasNext()) {
                K k = it.next();
                if (!c.contains(k)) {
                    it.remove();
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean modified = false;
            for (Object o : c) {
                modified |= remove(o);
            }
            return modified;
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        /* ---------- NavigableSet specific operations ---------- */
        @Override
        public Comparator<? super K> comparator() {
            // The external view presents natural ordering (null considered last).
            // Returning null signals natural ordering.
            return null;
        }

        @Override
        public com.cedarsoftware.util.K lower(K e) {
            return unmaskKey(delegate.lower(maskKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K floor(K e) {
            return unmaskKey(delegate.floor(maskKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K ceiling(K e) {
            return unmaskKey(delegate.ceiling(maskKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K higher(K e) {
            return unmaskKey(delegate.higher(maskKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K pollFirst() {
            return unmaskKey(delegate.pollFirst());
        }

        @Override
        public com.cedarsoftware.util.K pollLast() {
            return unmaskKey(delegate.pollLast());
        }

        @Override
        public com.cedarsoftware.util.K first() {
            return unmaskKey(delegate.first());
        }

        @Override
        public com.cedarsoftware.util.K last() {
            return unmaskKey(delegate.last());
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new DescendingWrapper(delegate.descendingSet());
        }

        @Override
        public Iterator<K> descendingIterator() {
            final Iterator<Object> it = delegate.descendingIterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public com.cedarsoftware.util.K next() {
                    return unmaskKey(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return new NullSafeNavigableKeySet() {

                @Override
                public Iterator<K> iterator() {
                    final Iterator<Object> it = delegate.subSet(maskKey(fromElement), fromInclusive, maskKey(toElement), toInclusive).iterator();
                    return new Iterator<K>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public com.cedarsoftware.util.K next() {
                            return unmaskKey(it.next());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.subSet(maskKey(fromElement), fromInclusive, maskKey(toElement), toInclusive).size();
                }

                @Override
                public boolean isEmpty() {
                    return size() == 0;
                }
            };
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

        /* ---------- Helper class for descendingSet ---------- */
        private class DescendingWrapper implements NavigableSet<K> {

            private final NavigableSet<Object> d;

            DescendingWrapper(NavigableSet<Object> d) {
                this.d = d;
            }

            @Override
            public Comparator<? super K> comparator() {
                return null;
            }

            @Override
            public com.cedarsoftware.util.K lower(K e) {
                return unmaskKey(d.lower(maskKey(e)));
            }

            @Override
            public com.cedarsoftware.util.K floor(K e) {
                return unmaskKey(d.floor(maskKey(e)));
            }

            @Override
            public com.cedarsoftware.util.K ceiling(K e) {
                return unmaskKey(d.ceiling(maskKey(e)));
            }

            @Override
            public com.cedarsoftware.util.K higher(K e) {
                return unmaskKey(d.higher(maskKey(e)));
            }

            @Override
            public com.cedarsoftware.util.K pollFirst() {
                return unmaskKey(d.pollFirst());
            }

            @Override
            public com.cedarsoftware.util.K pollLast() {
                return unmaskKey(d.pollLast());
            }

            @Override
            public com.cedarsoftware.util.K first() {
                return unmaskKey(d.first());
            }

            @Override
            public com.cedarsoftware.util.K last() {
                return unmaskKey(d.last());
            }

            @Override
            public int size() {
                return d.size();
            }

            @Override
            public boolean isEmpty() {
                return d.isEmpty();
            }

            @Override
            public boolean contains(Object o) {
                return d.contains(maskKey(o));
            }

            @Override
            public Iterator<K> iterator() {
                final Iterator<Object> it = d.iterator();
                return new Iterator<K>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public com.cedarsoftware.util.K next() {
                        return unmaskKey(it.next());
                    }

                    @Override
                    public void remove() {
                        it.remove();
                    }
                };
            }

            @Override
            public Object[] toArray() {
                return d.toArray();
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return d.toArray(a);
            }

            @Override
            public boolean add(K k) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean remove(Object o) {
                return d.remove(maskKey(o));
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return d.containsAll(maskCollection(c));
            }

            @Override
            public boolean addAll(Collection<? extends K> c) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return d.retainAll(maskCollection(c));
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return d.removeAll(maskCollection(c));
            }

            @Override
            public void clear() {
                d.clear();
            }

            @Override
            public NavigableSet<K> descendingSet() {
                return NullSafeNavigableKeySet.this;
            }

            @Override
            public Iterator<K> descendingIterator() {
                final Iterator<Object> it = d.descendingIterator();
                return new Iterator<K>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public com.cedarsoftware.util.K next() {
                        return unmaskKey(it.next());
                    }

                    @Override
                    public void remove() {
                        it.remove();
                    }
                };
            }

            @Override
            public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
                return new DescendingWrapper(d.subSet(maskKey(fromElement), fromInclusive, maskKey(toElement), toInclusive));
            }

            @Override
            public NavigableSet<K> headSet(K toElement, boolean inclusive) {
                return new DescendingWrapper(d.headSet(maskKey(toElement), inclusive));
            }

            @Override
            public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
                return new DescendingWrapper(d.tailSet(maskKey(fromElement), inclusive));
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

            private Collection<Object> maskCollection(Collection<?> c) {
                List<Object> list = new ArrayList<>(c.size());
                for (Object o : c) list.add(maskKey(o));
                return list;
            }
        }
    }

    /* ---------- Helper class for descendingSet ---------- */
//     private class DescendingWrapper implements NavigableSet<K> {

        private final NavigableSet<Object> d;

        DescendingWrapper(NavigableSet<Object> d) {
            this.d = d;
        }

//         @Override
//         public Comparator<? super K> comparator() {
//             return null;
//         }

//         @Override
//         public com.cedarsoftware.util.K lower(K e) {
//             return unmaskKey(d.lower(maskKey(e)));
//         }

//         @Override
//         public com.cedarsoftware.util.K floor(K e) {
//             return unmaskKey(d.floor(maskKey(e)));
//         }

//         @Override
//         public com.cedarsoftware.util.K ceiling(K e) {
//             return unmaskKey(d.ceiling(maskKey(e)));
//         }

//         @Override
//         public com.cedarsoftware.util.K higher(K e) {
//             return unmaskKey(d.higher(maskKey(e)));
//         }

//         @Override
//         public com.cedarsoftware.util.K pollFirst() {
//             return unmaskKey(d.pollFirst());
//         }

//         @Override
//         public com.cedarsoftware.util.K pollLast() {
//             return unmaskKey(d.pollLast());
//         }

//         @Override
//         public com.cedarsoftware.util.K first() {
//             return unmaskKey(d.first());
//         }

//         @Override
//         public com.cedarsoftware.util.K last() {
//             return unmaskKey(d.last());
//         }

        @Override
        public int size() {
            return d.size();
        }

        @Override
        public boolean isEmpty() {
            return d.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return d.contains(maskKey(o));
        }

//         @Override
//         public Iterator<K> iterator() {
//             final Iterator<Object> it = d.iterator();
//             return new Iterator<K>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public com.cedarsoftware.util.K next() {
//                     return unmaskKey(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

        @Override
        public Object[] toArray() {
            return d.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return d.toArray(a);
        }

//         @Override
//         public boolean add(K k) {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public boolean remove(Object o) {
            return d.remove(maskKey(o));
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return d.containsAll(maskCollection(c));
        }

//         @Override
//         public boolean addAll(Collection<? extends K> c) {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public boolean retainAll(Collection<?> c) {
            return d.retainAll(maskCollection(c));
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return d.removeAll(maskCollection(c));
        }

        @Override
        public void clear() {
            d.clear();
        }

//         @Override
//         public NavigableSet<K> descendingSet() {
//             return NullSafeNavigableKeySet.this;
//         }

//         @Override
//         public Iterator<K> descendingIterator() {
//             final Iterator<Object> it = d.descendingIterator();
//             return new Iterator<K>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public com.cedarsoftware.util.K next() {
//                     return unmaskKey(it.next());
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
//             return new DescendingWrapper(d.subSet(maskKey(fromElement), fromInclusive, maskKey(toElement), toInclusive));
//         }

//         @Override
//         public NavigableSet<K> headSet(K toElement, boolean inclusive) {
//             return new DescendingWrapper(d.headSet(maskKey(toElement), inclusive));
//         }

//         @Override
//         public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
//             return new DescendingWrapper(d.tailSet(maskKey(fromElement), inclusive));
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

        private Collection<Object> maskCollection(Collection<?> c) {
            List<Object> list = new ArrayList<>(c.size());
            for (Object o : c) list.add(maskKey(o));
            return list;
        }
    }

    /* ---------- Helper class for descendingSet ---------- */
    private class DescendingWrapper implements NavigableSet<K> {

        private final NavigableSet<Object> d;

        DescendingWrapper(NavigableSet<Object> d) {
            this.d = d;
        }

        @Override
        public com.cedarsoftware.util.K lower(K e) {
            return unmaskKey(d.lower(maskKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K floor(K e) {
            return unmaskKey(d.floor(maskKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K ceiling(K e) {
            return unmaskKey(d.ceiling(maskKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K higher(K e) {
            return unmaskKey(d.higher(maskKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K pollFirst() {
            return unmaskKey(d.pollFirst());
        }

        @Override
        public com.cedarsoftware.util.K pollLast() {
            return unmaskKey(d.pollLast());
        }

        @Override
        public com.cedarsoftware.util.K first() {
            return unmaskKey(d.first());
        }

        @Override
        public com.cedarsoftware.util.K last() {
            return unmaskKey(d.last());
        }

        @Override
        public int size() {
            return d.size();
        }

        @Override
        public boolean isEmpty() {
            return d.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return d.contains(maskKey(o));
        }

        @Override
        public Iterator<K> iterator() {
            final Iterator<Object> it = d.iterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public com.cedarsoftware.util.K next() {
                    return unmaskKey(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public Object[] toArray() {
            return d.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return d.toArray(a);
        }

        @Override
        public boolean add(K k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            return d.remove(maskKey(o));
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return d.containsAll(maskCollection(c));
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return d.retainAll(maskCollection(c));
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return d.removeAll(maskCollection(c));
        }

        @Override
        public void clear() {
            d.clear();
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return NullSafeNavigableKeySet.this;
        }

        @Override
        public Iterator<K> descendingIterator() {
            final Iterator<Object> it = d.descendingIterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public com.cedarsoftware.util.K next() {
                    return unmaskKey(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return new ConcurrentNavigableMapNullSafe_keySet_Test.DescendingWrapper(d.subSet(maskKey(fromElement), fromInclusive, maskKey(toElement), toInclusive));
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return new ConcurrentNavigableMapNullSafe_keySet_Test.DescendingWrapper(d.headSet(maskKey(toElement), inclusive));
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return new ConcurrentNavigableMapNullSafe_keySet_Test.DescendingWrapper(d.tailSet(maskKey(fromElement), inclusive));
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

        private Collection<Object> maskCollection(Collection<?> c) {
            List<Object> list = new ArrayList<>(c.size());
            for (Object o : c) list.add(maskKey(o));
            return list;
        }

        @Override
        public Comparator<? extends K> comparator() {
            return null;
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return d.toArray(a);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return d.containsAll(maskCollection(c));
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return d.retainAll(maskCollection(c));
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return d.removeAll(maskCollection(c));
        }

        private Collection<Object> maskCollection(Collection<?> c) {
            List<Object> list = new ArrayList<>(c.size());
            for (Object o : c) {
                list.add(maskKey(o));
            }
            return list;
        }
    }

    /* ------------------------------------------------------------------------- */
    abstract class AbstractConcurrentNullSafeMap<K, V> {

        /**
         * The underlying concurrent map that never stores a real {@code null} key.
         */
        protected ConcurrentMap<Object, V> internalMap;
    }

    @FunctionalInterface
    private interface Executable {

        void execute() throws Throwable;
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /**
     * Uses reflection to replace the {@code internalMap} field of a {@link ConcurrentNavigableMapNullSafe}
     * instance. This is required for the custom‑comparator test because the public API does not expose a
     * constructor that accepts a comparator.
     *
     * @param target
     * 		the map whose internal map should be replaced
     * @param newMap
     * 		the new {@link ConcurrentSkipListMap} instance (with the desired comparator)
     * @throws Exception
     * 		if reflection fails
     */
//     private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, ConcurrentSkipListMap<?, ?> newMap) throws Exception {
//         // The internal field is declared in the library's AbstractConcurrentNullSafeMap class.
//         Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         f.setAccessible(true);
//         f.set(target, newMap);
//     }

    /* --------------------------------------------------------------------- */
    private static Object maskKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

//     private Entry<K, V> mapEntry(Entry<Object, V> e) {
//         return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

    // Helper imports for assertions
    private static void assertEquals(Object expected, Object actual, String message) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual, message);
    }

    private static void assertTrue(boolean condition, String message) {
        org.junit.jupiter.api.Assertions.assertTrue(condition, message);
    }

    private static void assertFalse(boolean condition, String message) {
        org.junit.jupiter.api.Assertions.assertFalse(condition, message);
    }

    private static void assertNotNull(Object obj, String message) {
        org.junit.jupiter.api.Assertions.assertNotNull(obj, message);
    }

    private static void assertNull(Object obj, String message) {
        org.junit.jupiter.api.Assertions.assertNull(obj, message);
    }

//     private static void assertThrows(Class<? extends Throwable> expectedType, Executable executable, String message) {
//         org.junit.jupiter.api.Assertions.assertThrows(expectedType, executable, message);
//     }

    /**
     * Verify that an empty map returns an empty NavigableSet.
     */
    @Test
    void keySetEmptyMap() {
        NavigableSet<String> ks = map.keySet();
        assertNotNull(ks, "keySet() must never return null");
        assertTrue(ks.isEmpty(), "keySet of an empty map should be empty");
        assertEquals(0, ks.size(), "Size of keySet should be 0 for empty map");
    }

    /**
     * Verify that keySet contains all inserted keys, respects ordering,
     * and places a null key last (as defined by the class contract).
     */
    @Test
    void keySetContainsAllKeysAndOrdering() {
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", 3);
        map.put(null, 99);
        NavigableSet<String> ks = map.keySet();
        assertEquals(4, ks.size(), "keySet size should match number of distinct keys");
        assertTrue(ks.contains("a"));
        assertTrue(ks.contains("b"));
        assertTrue(ks.contains("c"));
        assertTrue(ks.contains(null));
        // natural ordering for non‑null keys: a < b < c
        assertEquals("a", ks.first(), "first() should be the smallest non‑null key");
        // null is considered greater than any non‑null key
        assertEquals("c", ks.lower(null), "null is considered greater than any non‑null key");
        // the last key according to the contract is null
        assertNull(ks.last(), "last() should be null because null keys are ordered last");
    }

    /**
     * Ensure that the view returned by keySet is live: removing an element
     * from the set removes the corresponding entry from the map.
     */
    @Test
    void keySetIsLiveView() {
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 30);
        NavigableSet<String> ks = map.keySet();
        // Remove a non‑null key via the set
        assertTrue(ks.remove("x"));
        assertFalse(map.containsKey("x"));
        assertEquals(2, map.size());
        // Remove the null key via the set
        assertTrue(ks.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
        // The remaining key should be "y"
        assertTrue(ks.contains("y"));
        assertFalse(ks.contains("x"));
        assertFalse(ks.contains(null));
    }

    /**
     * Verify that navigational operations on the returned set behave as expected.
     */
    @Test
    void keySetNavigationalOperations() {
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        map.put(null, 99);
        NavigableSet<String> ks = map.keySet();
        assertEquals("beta", ks.higher("alpha"));
        assertEquals("alpha", ks.lower("beta"));
        assertEquals("beta", ks.ceiling("beta"));
        assertEquals("alpha", ks.floor("beta"));
        // For the null key, higher should be null (nothing greater), lower should be the greatest non‑null key
        assertNull(ks.higher(null), "No key should be higher than null");
        assertEquals("gamma", ks.lower(null), "The greatest non‑null key should be lower than null");
    }

    /**
     * Confirm that modifications to the map are reflected in the previously obtained keySet view.
     */
    @Test
    void keySetReflectsMapChanges() {
        NavigableSet<String> ks = map.keySet();
        // Initially empty
        assertTrue(ks.isEmpty());
        // Add entries after obtaining the view
        map.put("one", 1);
        map.put(null, 2);
        // The view should now contain the new keys
        assertEquals(2, ks.size());
        assertTrue(ks.contains("one"));
        assertTrue(ks.contains(null));
    }

    /**
     * When the map is constructed with a custom comparator, the keySet view must preserve that ordering.
     */
    @Test
    void keySetWithCustomComparator() throws Exception {
        // Create a map instance and replace its internal ConcurrentSkipListMap with one that uses a reverse order comparator.
        ConcurrentNavigableMapNullSafe<String, Integer> customMap = new ConcurrentNavigableMapNullSafe<>();
        setInternalMap(customMap, new ConcurrentSkipListMap<>(Comparator.reverseOrder()));
        // Populate the map
        customMap.put("apple", 1);
        customMap.put("banana", 2);
        customMap.put("cherry", 3);
        NavigableSet<String> ks = customMap.keySet();
        // Expected order is reverse lexical: cherry, banana, apple
        List<String> expected = Arrays.asList("cherry", "banana", "apple");
        List<String> actual = new ArrayList<>();
        ks.forEach(actual::add);
        assertEquals(expected, actual, "keySet iterator must respect the custom comparator ordering");
    }

    /**
     * The {@link NavigableSet} view of a map is not a mutable set for adding elements; attempting to add a key should raise {@link UnsupportedOperationException}.
     */
    @Test
    void keySetUnsupportedAddOperation() {
        map.put("existing", 1);
        NavigableSet<String> ks = map.keySet();
        assertThrows(UnsupportedOperationException.class, () -> ks.add("newKey"), "Adding directly to the keySet view must throw UnsupportedOperationException");
    }

    /**
     * Removing an element via the iterator's {@code remove()} method must delete the corresponding entry from the underlying map.
     */
    @Test
    void keySetIteratorRemoveReflectsMap() {
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        NavigableSet<String> ks = map.keySet();
        int originalSize = ks.size();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        assertEquals("apple", it.next(), "First element according to natural ordering should be 'apple'");
        // Remove via iterator
        it.remove();
        assertFalse(map.containsKey("apple"), "Map must no longer contain the removed key");
        assertEquals(originalSize - 1, ks.size(), "keySet size must shrink after iterator removal");
        assertFalse(ks.contains("apple"), "keySet must no longer contain the removed key");
    }

    @SuppressWarnings("unchecked")
    private static <K> K unmaskKey(Object key) {
        return key == NULL_KEY ? null : (K) key;
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public MapConversions.V put(K key, V value) {
//         return internalMap.put(maskKey(key), value);
//     }

//     @Override
//     public MapConversions.V get(Object key) {
//         return internalMap.get(maskKey(key));
//     }

//     @Override
//     public MapConversions.V remove(Object key) {
//         return internalMap.remove(maskKey(key));
//     }

    @Override
    public boolean containsKey(Object key) {
        return internalMap.containsKey(maskKey(key));
    }

    @Override
    public void clear() {
        internalMap.clear();
    }

    @Override
    public int size() {
        return internalMap.size();
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public NavigableSet<K> keySet() {
//         return new NullSafeNavigableKeySet();
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return mapEntry(internalMap.lowerEntry(maskKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.K lowerKey(Object key) {
//         return unmaskKey(internalMap.lowerKey(maskKey(key)));
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return mapEntry(internalMap.floorEntry(maskKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.K floorKey(Object key) {
//         return unmaskKey(internalMap.floorKey(maskKey(key)));
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return mapEntry(internalMap.ceilingEntry(maskKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.K ceilingKey(Object key) {
//         return unmaskKey(internalMap.ceilingKey(maskKey(key)));
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return mapEntry(internalMap.higherEntry(maskKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.K higherKey(Object key) {
//         return unmaskKey(internalMap.higherKey(maskKey(key)));
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return mapEntry(internalMap.firstEntry());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return mapEntry(internalMap.lastEntry());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         return mapEntry(internalMap.pollFirstEntry());
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         return mapEntry(internalMap.pollLastEntry());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         // Return a view that also respects the null‑key ordering.
//         return new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<K, MapConversions.V>> entrySet() {
//                 Set<Entry<Object, MapConversions.V>> raw = ((ConcurrentSkipListMap) (internalMap)).descendingMap().entrySet();
//                 Set<Entry<K, MapConversions.V>> wrapped = new LinkedHashSet<>(raw.size());
//                 for (Entry<Object, MapConversions.V> e : raw) {
//                     wrapped.add(new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue()));
//                 }
//                 return wrapped;
//             }
// 
//             @Override
//             public Comparator<? extends K> comparator() {
//                 // natural ordering (null last) – same as the forward map
//                 return null;
//             }
//         };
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
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         throw new UnsupportedOperationException("subMap not needed for tests");
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         throw new UnsupportedOperationException("headMap not needed for tests");
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         throw new UnsupportedOperationException("tailMap not needed for tests");
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, true, toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

    @Override
    public SortedMap<K, V> tailMap(K fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public Collection<V> values() {
        return internalMap.values();
    }

    @Override
    public java.util.Set<Entry<K, V>> entrySet() {
        java.util.Set<Entry<Object, V>> raw = ((ConcurrentSkipListMap<Object, V>) (internalMap)).entrySet();
        java.util.Set<Entry<K, V>> wrapped = new LinkedHashSet<>(raw.size());
        for (Entry<Object, V> e : raw) {
            wrapped.add(new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), e.getValue()));
        }
        return wrapped;
    }
}