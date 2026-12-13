import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.SortedSet;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_pollFirst_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Sentinel value used to represent a real {@code null} inside the delegate set.
     */
    private static final Object NULL = new Object();

    /**
     * The real concurrent set that stores either real elements or the {@code NULL} sentinel.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * Adapter that presents a descending view of a {@link ConcurrentNavigableSetNullSafe}.
     */
//     private static class DescendingSetAdapter<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final ConcurrentNavigableSetNullSafe<E> original;

        DescendingSetAdapter(ConcurrentNavigableSetNullSafe<E> original) {
            this.original = original;
        }

        @Override
        public int size() {
            return original.size();
        }

        @Override
        public boolean isEmpty() {
            return original.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return original.contains(o);
        }

        @Override
        public E lower(E e) {
            return original.lower(e);
        }

        @Override
        public E floor(E e) {
            return original.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return original.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return original.higher(e);
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return original.subSet(toElement, toInclusive, fromElement, fromInclusive);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return original.tailSet(toElement, inclusive);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return original.headSet(fromElement, inclusive);
        }

//         @Override
//         public SortedSet<E> subSet(E fromElement, E toElement) {
//             return subSet(fromElement, true, toElement, false);
//         }

//         @Override
//         public SortedSet<E> headSet(E toElement) {
//             return headSet(toElement, false);
//         }

//         @Override
//         public SortedSet<E> tailSet(E fromElement) {
//             return tailSet(fromElement, true);
//         }

//         @Override
//         public Iterator<Math.E> iterator() {
//             return original.descendingIterator();
//         }

//         @Override
//         public Math.E lower(Math.E e) {
//             return original.lower(e);
//         }

//         @Override
//         public Math.E floor(Math.E e) {
//             return original.floor(e);
//         }

//         @Override
//         public Math.E ceiling(Math.E e) {
//             return original.ceiling(e);
//         }

//         @Override
//         public Math.E higher(Math.E e) {
//             return original.higher(e);
//         }

//         @Override
//         public Math.E pollFirst() {
//             return original.pollLast();
//         }

//         @Override
//         public Math.E pollLast() {
//             return original.pollFirst();
//         }

//         @Override
//         public Comparator<? extends Math.E> comparator() {
//             return original.comparator();
//         }

//         @Override
//         public NavigableSet<Math.E> descendingSet() {
//             return original;
//         }

//         @Override
//         public Iterator<Math.E> descendingIterator() {
//             return original.iterator();
//         }

//         @Override
//         public NavigableSet<Math.E> subSet(Math.E fromElement, boolean fromInclusive, Math.E toElement, boolean toInclusive) {
//             return original.subSet(toElement, toInclusive, fromElement, fromInclusive);
//         }

//         @Override
//         public NavigableSet<Math.E> headSet(Math.E toElement, boolean inclusive) {
//             return original.tailSet(toElement, inclusive);
//         }

//         @Override
//         public NavigableSet<Math.E> tailSet(Math.E fromElement, boolean inclusive) {
//             return original.headSet(fromElement, inclusive);
//         }

//         @Override
//         public SortedSet<Math.E> subSet(Math.E fromElement, Math.E toElement) {
//             return subSet(fromElement, true, toElement, false);
//         }

//         @Override
//         public SortedSet<Math.E> headSet(Math.E toElement) {
//             return headSet(toElement, false);
//         }

//         @Override
//         public SortedSet<Math.E> tailSet(Math.E fromElement) {
//             return tailSet(fromElement, true);
//         }

//         @Override
//         public Math.E first() {
//             return original.last();
//         }

//         @Override
//         public Math.E last() {
//             return original.first();
//         }
    }

    /**
     * Thread‑safe implementation of {@link NavigableSet} that permits {@code null}
     * elements by storing a unique sentinel internally.
     *
     * @param <E> element type
     */
    static class ConcurrentNavigableSetNullSafe<E> implements NavigableSet<E> {

        /**
         * The real concurrent set that stores either real elements or the {@code NULL} sentinel.
         */
        private final NavigableSet<Object> internalSet;

        /**
         * Constructs an empty set with natural ordering.
         */
        public ConcurrentNavigableSetNullSafe() {
            this.internalSet = new ConcurrentSkipListSet<>();
        }

        /**
         * Constructs an empty set with the supplied comparator.
         */
        public ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator) {
            @SuppressWarnings("unchecked")
            Comparator<Object> cmp = (Comparator<Object>) comparator;
            this.internalSet = new ConcurrentSkipListSet<>(cmp);
        }

        /**
         * Private constructor used for view/set adapters.
         */
        private ConcurrentNavigableSetNullSafe(NavigableSet<Object> internalSet) {
            this.internalSet = internalSet;
        }

        /**
         * Masks a possibly {@code null} element with the sentinel.
         */
        private Object maskNull(E e) {
            return e == null ? NULL : e;
        }

        /**
         * Unmasks a value coming from {@code internalSet}.
         */
        @SuppressWarnings("unchecked")
        private E unmaskNull(Object o) {
            if (o == NULL) {
                return null;
            }
            // may throw ClassCastException – intentional
            return (E) o;
        }

        @Override
        public E pollFirst() {
            Object raw = internalSet.pollFirst();
            if (raw == null) {
                return null;
            }
            return unmaskNull(raw);
        }

        @Override
        public E pollLast() {
            Object raw = internalSet.pollLast();
            if (raw == null) {
                return null;
            }
            return unmaskNull(raw);
        }

        @Override
        public boolean add(E e) {
            return internalSet.add(maskNull(e));
        }

        @Override
        public boolean remove(Object o) {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return internalSet.remove(maskNull(e));
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<Object> it = internalSet.iterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return unmaskNull(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return internalSet.size();
        }

        @Override
        public boolean isEmpty() {
            return internalSet.isEmpty();
        }

        @Override
        public void clear() {
            internalSet.clear();
        }

        @Override
        public boolean contains(Object o) {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return internalSet.contains(maskNull(e));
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
        public boolean addAll(Collection<? extends E> c) {
            boolean modified = false;
            for (E e : c) {
                if (add(e)) {
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            Set<Object> internal = new HashSet<>();
            for (Object o : c) {
                @SuppressWarnings("unchecked")
                E e = (E) o;
                internal.add(maskNull(e));
            }
            return internalSet.retainAll(internal);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean modified = false;
            for (Object o : c) {
                if (remove(o)) {
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public Object[] toArray() {
            return toArray(new Object[0]);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            List<T> list = new ArrayList<>(size());
            for (E e : this) {
                list.add((T) e);
            }
            return list.toArray(a);
        }

        @Override
        public E lower(E e) {
            return unmaskNull(internalSet.lower(maskNull(e)));
        }

        @Override
        public E floor(E e) {
            return unmaskNull(internalSet.floor(maskNull(e)));
        }

        @Override
        public E ceiling(E e) {
            return unmaskNull(internalSet.ceiling(maskNull(e)));
        }

        @Override
        public E higher(E e) {
            return unmaskNull(internalSet.higher(maskNull(e)));
        }

        @Override
        public E first() {
            return unmaskNull(internalSet.first());
        }

        @Override
        public E last() {
            return unmaskNull(internalSet.last());
        }

        @Override
        public Comparator<? super E> comparator() {
            Comparator<? super Object> c = internalSet.comparator();
            if (c == null) {
                return null;
            }
            return (o1, o2) -> c.compare(maskNull(o1), maskNull(o2));
        }

        @Override
        public NavigableSet<E> descendingSet() {
            @SuppressWarnings("unchecked")
            NavigableSet<Object> view = (NavigableSet<Object>) new DescendingSetAdapter<>(this);
            return new ConcurrentNavigableSetNullSafe<>(view);
        }

        @Override
        public Iterator<E> descendingIterator() {
            final Iterator<Object> it = internalSet.descendingIterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return unmaskNull(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return new ConcurrentNavigableSetNullSafe<>(internalSet.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive));
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new ConcurrentNavigableSetNullSafe<>(internalSet.headSet(maskNull(toElement), inclusive));
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return new ConcurrentNavigableSetNullSafe<>(internalSet.tailSet(maskNull(fromElement), inclusive));
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }

        /**
         * Adapter that presents a descending view of a {@link ConcurrentNavigableSetNullSafe}.
         */
        private static class DescendingSetAdapter<E> extends AbstractSet<E> implements NavigableSet<E> {

            private final ConcurrentNavigableSetNullSafe<E> original;

            DescendingSetAdapter(ConcurrentNavigableSetNullSafe<E> original) {
                this.original = original;
            }

            @Override
            public Iterator<E> iterator() {
                return original.descendingIterator();
            }

            @Override
            public int size() {
                return original.size();
            }

            @Override
            public boolean isEmpty() {
                return original.isEmpty();
            }

            @Override
            public boolean contains(Object o) {
                return original.contains(o);
            }

            @Override
            public E lower(E e) {
                return original.lower(e);
            }

            @Override
            public E floor(E e) {
                return original.floor(e);
            }

            @Override
            public E ceiling(E e) {
                return original.ceiling(e);
            }

            @Override
            public E higher(E e) {
                return original.higher(e);
            }

            @Override
            public E pollFirst() {
                return original.pollLast();
            }

            @Override
            public E pollLast() {
                return original.pollFirst();
            }

            @Override
            public Comparator<? super E> comparator() {
                return original.comparator();
            }

            @Override
            public NavigableSet<E> descendingSet() {
                return original;
            }

            @Override
            public Iterator<E> descendingIterator() {
                return original.iterator();
            }

            @Override
            public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
                return original.subSet(toElement, toInclusive, fromElement, fromInclusive);
            }

            @Override
            public NavigableSet<E> headSet(E toElement, boolean inclusive) {
                return original.tailSet(toElement, inclusive);
            }

            @Override
            public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
                return original.headSet(fromElement, inclusive);
            }

            @Override
            public SortedSet<E> subSet(E fromElement, E toElement) {
                return subSet(fromElement, true, toElement, false);
            }

            @Override
            public SortedSet<E> headSet(E toElement) {
                return headSet(toElement, false);
            }

            @Override
            public SortedSet<E> tailSet(E fromElement) {
                return tailSet(fromElement, true);
            }

            @Override
            public E first() {
                return original.last();
            }

            @Override
            public E last() {
                return original.first();
            }
        }
    }

    /**
     * Adapter that presents a descending view of a {@link ConcurrentNavigableSetNullSafe}.
     */
//     private static class DescendingSetAdapter<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final ConcurrentNavigableSetNullSafe<E> original;

        DescendingSetAdapter(ConcurrentNavigableSetNullSafe<E> original) {
            this.original = original;
        }

        @Override
        public Iterator<E> iterator() {
            return original.descendingIterator();
        }

        @Override
        public int size() {
            return original.size();
        }

        @Override
        public boolean isEmpty() {
            return original.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return original.contains(o);
        }

        @Override
        public E lower(E e) {
            return original.lower(e);
        }

        @Override
        public E floor(E e) {
            return original.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return original.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return original.higher(e);
        }

        @Override
        public E pollFirst() {
            return original.pollLast();
        }

        @Override
        public E pollLast() {
            return original.pollFirst();
        }

        @Override
        public Comparator<? super E> comparator() {
            return original.comparator();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return original;
        }

        @Override
        public Iterator<E> descendingIterator() {
            return original.iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return original.subSet(toElement, toInclusive, fromElement, fromInclusive);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return original.tailSet(toElement, inclusive);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return original.headSet(fromElement, inclusive);
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }

        @Override
        public E first() {
            return original.last();
        }

        @Override
        public E last() {
            return original.first();
        }
    }

    /**
     * Adapter that presents a descending view of a {@link ConcurrentNavigableSetNullSafe}.
     */
//     private static class DescendingSetAdapter<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final ConcurrentNavigableSetNullSafe<E> original;

        DescendingSetAdapter(ConcurrentNavigableSetNullSafe<E> original) {
            this.original = original;
        }

        @Override
        public Iterator<E> iterator() {
            return original.descendingIterator();
        }

        @Override
        public int size() {
            return original.size();
        }

        @Override
        public boolean isEmpty() {
            return original.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return original.contains(o);
        }

        @Override
        public E lower(E e) {
            return original.lower(e);
        }

        @Override
        public E floor(E e) {
            return original.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return original.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return original.higher(e);
        }

        @Override
        public E pollFirst() {
            return original.pollLast();
        }

        @Override
        public E pollLast() {
            return original.pollFirst();
        }

        @Override
        public Comparator<? super E> comparator() {
            return original.comparator();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return original;
        }

        @Override
        public Iterator<E> descendingIterator() {
            return original.iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return original.subSet(toElement, toInclusive, fromElement, fromInclusive);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return original.tailSet(toElement, inclusive);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return original.headSet(fromElement, inclusive);
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }

        @Override
        public E first() {
            return original.last();
        }

        @Override
        public E last() {
            return original.first();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Masks a possibly {@code null} element with the sentinel.
     */
//     private Object maskNull(Math.E e) {
//         return e == null ? NULL : e;
//     }

    @Test
    void pollFirstOnEmptySetReturnsNull() {
        assertTrue(set.isEmpty(), "Set should be empty before pollFirst");
        assertNull(set.pollFirst(), "pollFirst on an empty set must return null");
    }

    @Test
    void pollFirstReturnsLowestElement_NaturalOrder() {
        assertTrue(set.add("banana"));
        assertTrue(set.add("apple"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        // Expected order: apple, banana, cherry, null
        assertEquals("apple", set.iterator().next());
        assertEquals("apple", set.pollFirst(), "pollFirst should return the lowest element");
        assertEquals("banana", set.pollFirst(), "Second pollFirst should return the next element");
        assertEquals("cherry", set.pollFirst(), "Third pollFirst should return 'cherry'");
        assertNull(set.pollFirst(), "Fourth pollFirst should return the null sentinel");
        assertTrue(set.isEmpty(), "Set should be empty after polling all elements");
    }

    @Test
    void pollFirstRespectsCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertTrue(set.add("kiwi"));
        assertTrue(set.add("apple"));
        assertTrue(set.add(null));
        assertTrue(set.add("banana"));
        var it = set.iterator();
        assertNull(it.next(), "First element according to comparator should be null");
        assertEquals("kiwi", it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
        assertNull(set.pollFirst(), "pollFirst should return null first (shortest length)");
        assertEquals("kiwi", set.pollFirst(), "Next pollFirst should return 'kiwi'");
        assertEquals("apple", set.pollFirst(), "Next pollFirst should return 'apple'");
        assertEquals("banana", set.pollFirst(), "Final pollFirst should return 'banana'");
        assertTrue(set.isEmpty(), "Set should be empty after all elements are polled");
    }

    @Test
    void pollFirstDoesNotAffectOtherElements() {
        set.add("alpha");
        set.add("beta");
        set.add(null);
        set.add("gamma");
        int sizeBefore = set.size();
        String first = set.pollFirst();
        assertNotNull(first, "First element should not be null in natural order");
        assertEquals("alpha", first, "Expected 'alpha' as the smallest element");
        assertEquals(sizeBefore - 1, set.size(), "Size should decrease by one after pollFirst");
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("alpha"));
    }

    @Test
    void pollFirst_NullInternalSet_throwsNullPointerException() throws Exception {
        ConcurrentNavigableSetNullSafe<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe_pollFirst_Test.ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(unsafeSet, null);
        assertThrows(NullPointerException.class, unsafeSet::pollFirst, "pollFirst should throw NullPointerException when internalSet is null");
    }

    @Test
    void pollFirst_UnsupportedOperation_throwsUnsupportedOperationException(@Mock NavigableSet<Object> mockInternal) {
        when(mockInternal.pollFirst()).thenThrow(new UnsupportedOperationException("pollFirst not supported"));
        ConcurrentNavigableSetNullSafe<String> setWithMock = new ConcurrentNavigableSetNullSafe<>();
        try {
            Field internalField = ConcurrentNavigableSetNullSafe_pollFirst_Test.ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            internalField.setAccessible(true);
            internalField.set(setWithMock, mockInternal);
        } catch (Exception e) {
            fail("Reflection failed while injecting mock internal set: " + e);
        }
        assertThrows(UnsupportedOperationException.class, setWithMock::pollFirst, "pollFirst should propagate UnsupportedOperationException from the underlying set");
    }

    @Test
    void pollFirst_UnmaskNullClassCast_throwsClassCastException(@Mock NavigableSet<Object> mockInternal) {
        when(mockInternal.pollFirst()).thenReturn(Integer.valueOf(42));
        ConcurrentNavigableSetNullSafe<String> setWithMock = new ConcurrentNavigableSetNullSafe<>();
        try {
            Field internalField = ConcurrentNavigableSetNullSafe_pollFirst_Test.ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            internalField.setAccessible(true);
            internalField.set(setWithMock, mockInternal);
        } catch (Exception e) {
            fail("Reflection failed while injecting mock internal set: " + e);
        }
        assertThrows(ClassCastException.class, setWithMock::pollFirst, "pollFirst should throw ClassCastException when unmaskNull cannot cast the returned object");
    }

    /**
     * Unmasks a value coming from {@code internalSet}.  If the value is the
     * sentinel it is converted back to {@code null}; otherwise the value is
     * cast to {@code E}.  No catch block is used – a {@link ClassCastException}
     * must propagate to the caller (required by the test suite).
     */
//     @SuppressWarnings("unchecked")
//     private Math.E unmaskNull(Object o) {
//         if (o == NULL)
//             return null;
//         // Let a ClassCastException bubble up if the stored object is of the wrong type.
//         return ((Math.E) (o));
//     }

//     @Override
//     public Math.E pollFirst() {
//         // Let a NullPointerException surface if internalSet is null (tested explicitly).
//         Object raw = internalSet.pollFirst();
//         // raw may be null only when the delegate set itself returns null, which never
//         // happens because we always store either a real element or the sentinel.
//         // Nevertheless, guard against it for completeness.
//         if (raw == null)
//             return null;
//         return unmaskNull(raw);
//     }

//     @Override
//     public Math.E pollLast() {
//         Object raw = internalSet.pollLast();
//         if (raw == null)
//             return null;
//         return unmaskNull(raw);
//     }

//     @Override
//     public boolean add(Math.E e) {
//         return internalSet.add(maskNull(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         return internalSet.remove(maskNull(((Math.E) (o))));
//     }

//     @Override
//     public Iterator<Math.E> iterator() {
//         final Iterator<Object> it = internalSet.iterator();
//         return new Iterator<Math.E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public Math.E next() {
//                 return unmaskNull(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public int size() {
//         return internalSet.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalSet.isEmpty();
//     }

//     @Override
//     public void clear() {
//         internalSet.clear();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return internalSet.contains(maskNull(((Math.E) (o))));
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) if (!contains(o))
//             return false;
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends Math.E> c) {
//         boolean modified = false;
//         for (Math.E e : c) if (add(e))
//             modified = true;
//         return modified;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         // Convert the supplied collection to the internal representation.
//         Set<Object> internal = new HashSet<>();
//         for (Object o : c) internal.add(maskNull(((Math.E) (o))));
//         return internalSet.retainAll(internal);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean modified = false;
//         for (Object o : c) if (remove(o))
//             modified = true;
//         return modified;
//     }

//     @Override
//     public Object[] toArray() {
//         return toArray(new Object[0]);
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         List<T> list = new ArrayList<>(size());
//         for (Math.E e : this) list.add(((T) (e)));
//         return list.toArray(a);
//     }

//     @Override
//     public Math.E lower(Math.E e) {
//         return unmaskNull(internalSet.lower(maskNull(e)));
//     }

//     @Override
//     public Math.E floor(Math.E e) {
//         return unmaskNull(internalSet.floor(maskNull(e)));
//     }

//     @Override
//     public Math.E ceiling(Math.E e) {
//         return unmaskNull(internalSet.ceiling(maskNull(e)));
//     }

//     @Override
//     public Math.E higher(Math.E e) {
//         return unmaskNull(internalSet.higher(maskNull(e)));
//     }

//     @Override
//     public Math.E first() {
//         return unmaskNull(internalSet.first());
//     }

//     @Override
//     public Math.E last() {
//         return unmaskNull(internalSet.last());
//     }

//     @Override
//     public Comparator<? super Math.E> comparator() {
//         Comparator<? super Object> c = internalSet.comparator();
//         if (c == null)
//             return null;
//         // Adapt back to a comparator on E that treats null as the greatest.
//         return (o1, o2) -> c.compare(maskNull(o1), maskNull(o2));
//     }

//     @Override
//     public NavigableSet<Math.E> descendingSet() {
//         return new ConcurrentNavigableSetNullSafe<>(new ConcurrentNavigableSetNullSafe_pollFirst_Test.DescendingSetAdapter<>(this));
//     }

//     @Override
//     public Iterator<Math.E> descendingIterator() {
//         final Iterator<Object> it = internalSet.descendingIterator();
//         return new Iterator<Math.E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public Math.E next() {
//                 return unmaskNull(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public NavigableSet<Math.E> subSet(Math.E fromElement, boolean fromInclusive, Math.E toElement, boolean toInclusive) {
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive));
//     }

//     @Override
//     public NavigableSet<Math.E> headSet(Math.E toElement, boolean inclusive) {
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.headSet(maskNull(toElement), inclusive));
//     }

//     @Override
//     public NavigableSet<Math.E> tailSet(Math.E fromElement, boolean inclusive) {
//         return new ConcurrentNavigableSetNullSafe<>(internalSet.tailSet(maskNull(fromElement), inclusive));
//     }

//     @Override
//     public SortedSet<Math.E> subSet(Math.E fromElement, Math.E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<Math.E> headSet(Math.E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<Math.E> tailSet(Math.E fromElement) {
//         return tailSet(fromElement, true);
//     }
}