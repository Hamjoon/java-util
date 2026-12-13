package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListSet;
import java.io.Serializable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_first_Test extends AbstractSet<E> implements NavigableSet<E>, Serializable {

//     private NavigableSet<String> set;

    private static final long serialVersionUID = 1L;

    /**
     * Unique object used to represent {@code null} inside the delegate set.
     */
    private static final Object SENTINEL = new Object();

    /**
     * The real concurrent set that stores either the element itself or {@link #SENTINEL}.
     */
//     private final NavigableSet<Object> internalSet;

    /**
     * Comparator supplied by the user (may be {@code null} for natural ordering).
     */
//     private final Comparator<? super E> userComparator;

//     private static class DescendingWrapper<E> implements Comparator<E>, Serializable {

        private static final long serialVersionUID = 1L;

        private final ConcurrentNavigableSetNullSafe<E> original;

        DescendingWrapper(ConcurrentNavigableSetNullSafe<E> original) {
            this.original = original;
        }

//         @Override
//         public int compare(E o1, E o2) {
//             Comparator<? super E> c = original.comparator();
//             if (c == null) {
//                 @SuppressWarnings("unchecked")
//                 Comparable<? super E> comp1 = (Comparable<? super E>) o1;
//                 return comp1.compareTo(o2) * -1;
//             }
//             return c.compare(o2, o1);
//         }
    }

//     private class View<T> extends AbstractSet<T> implements NavigableSet<T> {

//         private final NavigableSet<Object> delegate;

//         View(NavigableSet<Object> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public Iterator<T> iterator() {
//             final Iterator<Object> it = delegate.iterator();
//             return new Iterator<T>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public T next() {
//                     return (T) fromInternal(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

//         @Override
//         public int size() {
//             return delegate.size();
//         }

//         @Override
//         public boolean add(T e) {
//             return delegate.add(toInternal((E) e));
//         }

//         @Override
//         public Comparator<? super T> comparator() {
//             @SuppressWarnings("unchecked")
//             Comparator<? super T> comp = (Comparator<? super T>) userComparator;
//             return comp;
//         }

//         @Override
//         public T first() {
//             return (T) fromInternal(delegate.first());
//         }

//         @Override
//         public T last() {
//             return (T) fromInternal(delegate.last());
//         }

//         @Override
//         public T lower(T e) {
//             return wrap(delegate.lower(toInternal((E) e)));
//         }

//         @Override
//         public T floor(T e) {
//             return wrap(delegate.floor(toInternal((E) e)));
//         }

//         @Override
//         public T ceiling(T e) {
//             return wrap(delegate.ceiling(toInternal((E) e)));
//         }

//         @Override
//         public T higher(T e) {
//             return wrap(delegate.higher(toInternal((E) e)));
//         }

//         @Override
//         public T pollFirst() {
//             return wrap(delegate.pollFirst());
//         }

//         @Override
//         public T pollLast() {
//             return wrap(delegate.pollLast());
//         }

        private T wrap(Object o) {
            return o == null ? null : (T) fromInternal(o);
        }

        /* The following methods are not required for the current test suite. */
//         @Override
//         public NavigableSet<T> descendingSet() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Iterator<T> descendingIterator() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableSet<T> subSet(T fromElement, boolean fromInclusive, T toElement, boolean toInclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableSet<T> headSet(T toElement, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableSet<T> tailSet(T fromElement, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedSet<T> subSet(T fromElement, T toElement) {
//             return subSet(fromElement, true, toElement, false);
//         }

//         @Override
//         public SortedSet<T> headSet(T toElement) {
//             return headSet(toElement, false);
//         }

//         @Override
//         public SortedSet<T> tailSet(T fromElement) {
//             return tailSet(fromElement, true);
//         }
    }

    @ExtendWith(MockitoExtension.class)
    static class ConcurrentNavigableSetNullSafeFirstTest {

//         private NavigableSet<String> set;

        @BeforeEach
        void setupBeforeEach() {
            set = new ConcurrentNavigableSetNullSafe<>();
        }

        @AfterEach
        void teardownAfterEach() {
            if (set != null) {
                set.clear();
            }
        }

        @Test
        void firstReturnsSmallestElement_NaturalOrder() {
            assertTrue(set.add("banana"));
            assertTrue(set.add("apple"));
            assertTrue(set.add("cherry"));
            assertTrue(set.add(null));
            assertNull(set.first());
            assertTrue(set.remove(null));
            assertEquals("apple", set.first());
        }

        @Test
        void firstReturnsSmallestElement_WithComparator() {
            Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
            set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
            assertTrue(set.add("kiwi"));
            assertTrue(set.add("apple"));
            assertTrue(set.add("banana"));
            assertTrue(set.add(null));
            assertNull(set.first());
            assertTrue(set.remove(null));
            assertEquals("kiwi", set.first());
        }

        @Test
        void firstThrowsWhenSetIsEmpty() {
            assertTrue(set.isEmpty());
            assertThrows(NoSuchElementException.class, () -> set.first(), "first() should throw NoSuchElementException on an empty set");
        }

        @Test
        void firstIgnoresSentinelWhenOnlyNullPresent() {
            assertTrue(set.add(null));
            assertEquals(1, set.size());
            assertNull(set.first());
        }

        @Test
        void firstReturnsSmallestNonNullElement() {
            set.add("delta");
            set.add("alpha");
            set.add("charlie");
            assertEquals("alpha", set.first());
        }

        @Test
        void firstReturnsNullWhenOnlyNullAdded() {
            set.add(null);
            assertNull(set.first());
        }

        @Test
        void firstPropagatesNoSuchElementExceptionOnEmptySet() {
            assertThrows(NoSuchElementException.class, () -> set.first());
        }

        @Test
        void firstReturnsNullWhenNullAndOtherElementsPresent() {
            set.add("zulu");
            set.add("alpha");
            set.add(null);
            assertNull(set.first());
        }

        @Test
        void firstWithReverseOrderComparator() {
            Comparator<Integer> reverse = java.util.Collections.reverseOrder();
            ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>(reverse);
            assertTrue(intSet.add(1));
            assertTrue(intSet.add(2));
            assertTrue(intSet.add(3));
            assertEquals(3, intSet.first());
        }

        @Test
        void firstWithReverseComparatorAndNull() {
            Comparator<Integer> reverse = java.util.Collections.reverseOrder();
            ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>(reverse);
            assertTrue(intSet.add(10));
            assertTrue(intSet.add(null));
            assertTrue(intSet.add(5));
            assertNull(intSet.first());
        }

        @Test
        void firstDoesNotChangeSetSize() {
            set.add("one");
            set.add("two");
            set.add("three");
            int sizeBefore = set.size();
            assertEquals("one", set.first());
            assertEquals(sizeBefore, set.size(), "first() must not alter the set size");
        }

        @Test
        void firstThrowsWhenInternalSetIsNull() throws Exception {
            ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
            Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            field.setAccessible(true);
            field.set(broken, null);
            assertThrows(NullPointerException.class, broken::first, "first() should throw NPE when internalSet is null");
        }

        @Test
        void firstPropagatesClassCastExceptionWhenElementsIncomparable() throws Exception {
            ConcurrentSkipListSet<Object> raw = new ConcurrentSkipListSet<>();
            raw.add(42);
            raw.add("string");
            ConcurrentNavigableSetNullSafe<Object> mixedSet = new ConcurrentNavigableSetNullSafe<>();
            Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            field.setAccessible(true);
            field.set(mixedSet, raw);
            assertThrows(ClassCastException.class, mixedSet::first, "first() must propagate ClassCastException for incomparable elements");
        }

        @Test
        void firstPropagatesClassCastExceptionWhenGenericTypeMismatched() throws Exception {
            ConcurrentSkipListSet<Object> raw = new ConcurrentSkipListSet<>();
            raw.add(99);
            ConcurrentNavigableSetNullSafe<String> stringSet = new ConcurrentNavigableSetNullSafe<>();
            Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            field.setAccessible(true);
            field.set(stringSet, raw);
            assertThrows(ClassCastException.class, stringSet::first, "first() must propagate ClassCastException when stored element type differs from generic type");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for most tests
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared between tests
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Comparator used by {@code internalSet}; it knows about the sentinel.
     */
//     private static Comparator<Object> wrapComparator(Comparator<?> userComp) {
//         if (userComp == null) {
//             // natural ordering – sentinel is always the smallest element
//             return (o1, o2) -> {
//                 if (o1 == SENTINEL)
//                     return (o2 == SENTINEL) ? 0 : -1;
//                 if (o2 == SENTINEL)
//                     return 1;
//                 Comparable<Object> c1 = (Comparable<Object>) o1;
//                 return c1.compareTo(o2);
//             };
//         }
//         // user supplied comparator – unwrap the sentinel before delegating
//         Comparator<Object> user = (Comparator<Object>) userComp;
//         return (o1, o2) -> {
//             if (o1 == SENTINEL)
//                 return (o2 == SENTINEL) ? 0 : -1;
//             if (o2 == SENTINEL)
//                 return 1;
//             return user.compare(o1, o2);
//         };
//     }

    /**
     * Convert a public element to the internal representation (sentinel for {@code null}).
     */
//     private Object toInternal(E e) {
//         return e == null ? SENTINEL : e;
//     }

    @Test
    void firstReturnsSmallestElement_NaturalOrder() {
        assertTrue(set.add("banana"));
        assertTrue(set.add("apple"));
        assertTrue(set.add("cherry"));
        // null is considered smallest in natural order
        assertTrue(set.add(null));
        // According to natural ordering, null is the first element
        assertNull(set.first());
        // Remove null and verify the next smallest element
        assertTrue(set.remove(null));
        assertEquals("apple", set.first());
    }

    @Test
    void firstReturnsSmallestElement_WithComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0, should be first
        assertTrue(set.add(null));
        assertNull(set.first());
        // Remove null and verify ordering by length
        assertTrue(set.remove(null));
        assertEquals("kiwi", set.first());
    }

    @Test
    void firstThrowsWhenSetIsEmpty() {
        assertTrue(set.isEmpty());
        assertThrows(NoSuchElementException.class, () -> set.first(), "first() should throw NoSuchElementException on an empty set");
    }

    @Test
    void firstIgnoresSentinelWhenOnlyNullPresent() {
        // The internal implementation masks null with a sentinel object.
        // Adding only null should still make first() return null.
        assertTrue(set.add(null));
        assertEquals(1, set.size());
        assertNull(set.first());
    }

    /**
     * Group: first() - normal element
     * Verify that the smallest non‑null element is returned.
     */
    @Test
    void firstReturnsSmallestNonNullElement() {
        set.add("delta");
        set.add("alpha");
        set.add("charlie");
        assertEquals("alpha", set.first());
    }

    /**
     * Group: first() - null element handling
     * Adding only a null value must be unmasked and returned.
     */
    @Test
    void firstReturnsNullWhenOnlyNullAdded() {
        set.add(null);
        assertNull(set.first());
    }

    /**
     * Group: first() - empty set
     * Propagation of NoSuchElementException from the internal set.
     */
    @Test
    void firstPropagatesNoSuchElementExceptionOnEmptySet() {
        assertThrows(NoSuchElementException.class, () -> set.first());
    }

    /**
     * Group: first() - null with other elements
     * Null should be considered the smallest element.
     */
    @Test
    void firstReturnsNullWhenNullAndOtherElementsPresent() {
        set.add("zulu");
        set.add("alpha");
        set.add(null);
        assertNull(set.first());
    }

    /**
     * Group: first() - custom comparator (reverse order)
     * With a reverse‑order comparator the “smallest” according to the comparator
     * is the greatest natural value.
     */
    @Test
    void firstWithReverseOrderComparator() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        //noinspection unchecked
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(2));
        assertTrue(intSet.add(3));
        assertEquals(3, intSet.first());
    }

    /**
     * Group: first() - custom comparator with null present
     * Even with a reverse comparator, a null element must be unmasked and returned.
     */
    @Test
    void firstWithReverseComparatorAndNull() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        //noinspection unchecked
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertTrue(intSet.add(10));
        assertTrue(intSet.add(null));
        assertTrue(intSet.add(5));
        assertNull(intSet.first());
    }

    /**
     * Group: first() - no side‑effects
     * Ensure that calling first() does not modify the set size.
     */
    @Test
    void firstDoesNotChangeSetSize() {
        set.add("one");
        set.add("two");
        set.add("three");
        int sizeBefore = set.size();
        // natural order, "one" is smallest
        assertEquals("one", set.first());
        assertEquals(sizeBefore, set.size(), "first() must not alter the set size");
    }

    /**
     * Group: first() - null internal set
     * Simulate a broken construction where {@code internalSet} is null.
     * Expect a NullPointerException when {@code first()} attempts to delegate.
     */
    @Test
    void firstThrowsWhenInternalSetIsNull() throws Exception {
        // Create a normal instance then force the internalSet field to null via reflection.
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        field.setAccessible(true);
        field.set(broken, null);
        assertThrows(NullPointerException.class, broken::first, "first() should throw NPE when internalSet is null");
    }

    /**
     * Group: first() - class cast exception due to incomparable elements
     * Populate the underlying set with heterogeneous, non‑comparable types.
     * The internal {@code first()} call should throw {@code ClassCastException}.
     */
    @Test
    void firstPropagatesClassCastExceptionWhenElementsIncomparable() throws Exception {
        // Build a raw ConcurrentSkipListSet (natural ordering) that holds both Integer and String.
        ConcurrentSkipListSet<Object> raw = new ConcurrentSkipListSet<>();
        raw.add(42);
        raw.add("string");
        // Inject the raw set into a ConcurrentNavigableSetNullSafe<Object>.
        ConcurrentNavigableSetNullSafe<Object> mixedSet = new ConcurrentNavigableSetNullSafe<>();
        Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        field.setAccessible(true);
        field.set(mixedSet, raw);
        assertThrows(ClassCastException.class, mixedSet::first, "first() must propagate ClassCastException for incomparable elements");
    }

    /**
     * Group: first() - class cast exception due to generic type mismatch
     * The wrapper is typed as {@code String} but the underlying set contains an {@code Integer}.
     * Unmasking will attempt to cast the Integer to String and fail.
     */
    @Test
    void firstPropagatesClassCastExceptionWhenGenericTypeMismatched() throws Exception {
        // Create a raw set that holds an Integer.
        ConcurrentSkipListSet<Object> raw = new ConcurrentSkipListSet<>();
        raw.add(99);
        // Create a wrapper that claims to hold Strings.
        ConcurrentNavigableSetNullSafe<String> stringSet = new ConcurrentNavigableSetNullSafe<>();
        Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        field.setAccessible(true);
        field.set(stringSet, raw);
        assertThrows(ClassCastException.class, stringSet::first, "first() must propagate ClassCastException when stored element type differs from generic type");
    }

    /**
     * Convert an internal element back to the public representation.
     */
//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         return o == SENTINEL ? null : (E) o;
//     }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(toInternal(e));
//     }

    @Override
    public boolean remove(Object o) {
        @SuppressWarnings("unchecked")
        E e = (E) o;
        return internalSet.remove(toInternal(e));
    }

    @Override
    public void clear() {
        internalSet.clear();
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
    public boolean contains(Object o) {
        @SuppressWarnings("unchecked")
        E e = (E) o;
        return internalSet.contains(toInternal(e));
    }

//     @Override
//     public Iterator<E> iterator() {
//         final Iterator<Object> it = internalSet.iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return fromInternal(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public E first() {
//         // may throw NoSuchElementException
//         Object o = internalSet.first();
//         // may throw ClassCastException
//         return fromInternal(o);
//     }

//     @Override
//     public E last() {
//         Object o = internalSet.last();
//         return fromInternal(o);
//     }

//     @Override
//     public E lower(E e) {
//         Object o = internalSet.lower(toInternal(e));
//         return o == null ? null : fromInternal(o);
//     }

//     @Override
//     public E floor(E e) {
//         Object o = internalSet.floor(toInternal(e));
//         return o == null ? null : fromInternal(o);
//     }

//     @Override
//     public E ceiling(E e) {
//         Object o = internalSet.ceiling(toInternal(e));
//         return o == null ? null : fromInternal(o);
//     }

//     @Override
//     public E higher(E e) {
//         Object o = internalSet.higher(toInternal(e));
//         return o == null ? null : fromInternal(o);
//     }

//     @Override
//     public E pollFirst() {
//         Object o = internalSet.pollFirst();
//         return o == null ? null : fromInternal(o);
//     }

//     @Override
//     public E pollLast() {
//         Object o = internalSet.pollLast();
//         return o == null ? null : fromInternal(o);
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new View<>(internalSet.descendingSet());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         final Iterator<Object> it = internalSet.descendingIterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return fromInternal(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return tailSet(fromElement, true);
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return tailSet(fromElement, true);
//     }
}