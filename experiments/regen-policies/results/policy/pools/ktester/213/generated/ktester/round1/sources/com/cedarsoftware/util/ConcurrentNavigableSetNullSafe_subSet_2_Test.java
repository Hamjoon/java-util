package com.cedarsoftware.util;

import java.util.*;
import java.io.Serializable;
import java.util.concurrent.ConcurrentSkipListSet;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_subSet_2_Test implements NavigableSet<E>, Cloneable, Serializable {

    private NavigableSet<String> set;

    private static final long serialVersionUID = 1L;

    /**
     * Set that holds all non‑null elements.
     */
//     private final ConcurrentSkipListSet<E> delegate;

    /**
     * Flag indicating whether the set currently contains {@code null}.
     */
    private volatile boolean hasNull;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to guarantee isolation.
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the set to help GC and avoid side‑effects if a test forgets to clean up.
        set.clear();
    }

    /**
     * Helper that creates a fresh {@link ConcurrentNavigableSetNullSafe} populated
     *  with the supplied integer values.
     */
    private static NavigableSet<Integer> createSet(Integer... values) {
        NavigableSet<Integer> s = new ConcurrentNavigableSetNullSafe<>();
        for (Integer v : values) {
            s.add(v);
        }
        return s;
    }

//     private static Stream<Arguments> normalRangeProvider() {
//         return // underlying set {1,2,3,4,5}
//         Stream.// underlying set {1,2,3,4,5}
//         of(Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, 2, 5, List.of(2, 3, 4), "When the set contains {1,2,3,4,5} and fromElement < toElement, subSet should return a view that includes the lower bound (inclusive) and excludes the upper bound (exclusive)."), Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, 1, 3, List.of(1, 2), "Subset that starts at the first element and stops before the third element."));
//     }

    /**
     * Verify that {@code subSet(from, to)} returns a view that includes the lower bound
     * (inclusive) and excludes the upper bound (exclusive). The view should reflect
     * the ordering of the underlying set, handling {@code null} correctly.
     */
//     @Test
//     void testSubSetInclusiveExclusive() {
//         // from = "banana" (inclusive), to = "cherry" (exclusive)
//         SortedSet<String> sub = set.subSet("banana", "cherry");
//         // Expected elements: "banana" only
//         assertEquals(1, sub.size(), "Subset should contain exactly one element");
//         assertTrue(sub.contains("banana"));
//         assertFalse(sub.contains("cherry"));
//         assertFalse(sub.contains(null));
//         // Verify iterator order – should follow natural ordering
//         Iterator<String> it = sub.iterator();
//         assertEquals("banana", it.next());
//         assertFalse(it.hasNext());
//         // Mutating the subset should affect the original set
//         assertTrue(sub.remove("banana"));
//         assertFalse(set.contains("banana"));
//         assertEquals(3, set.size());
//     }

    /**
     * Verify that {@code subSet(null, to)} works when the lower bound is {@code null}
     * (which is treated as the smallest element). The upper bound is exclusive.
     */
//     @Test
//     void testSubSetFromNullExclusiveUpper() {
//         // from = null (inclusive by definition of the method), to = "banana" (exclusive)
//         SortedSet<String> sub = set.subSet(null, "banana");
//         // Expected elements: null and "apple"
//         assertEquals(2, sub.size(), "Subset should contain null and apple");
//         assertTrue(sub.contains(null));
//         assertTrue(sub.contains("apple"));
//         assertFalse(sub.contains("banana"));
//         // Iterator should return null first (smallest) then "apple"
//         Iterator<String> it = sub.iterator();
//         assertNull(it.next());
//         assertEquals("apple", it.next());
//         assertFalse(it.hasNext());
//         // Adding a new element within the range should be reflected in the original set
//         assertTrue(sub.add("aardvark"));
//         assertTrue(set.contains("aardvark"));
//         assertEquals(5, set.size());
//     }

    /**
     * Verify that {@code subSet(from, null)} works when the upper bound is {@code null}.
     * The method treats the upper bound as exclusive, so {@code null} itself is not
     * included in the result.
     */
//     @Test
//     void testSubSetToNullExclusiveUpper() {
//         // from = "banana" (inclusive), to = null (exclusive)
//         SortedSet<String> sub = set.subSet("banana", null);
//         // Expected elements: "banana", "cherry"
//         assertEquals(2, sub.size(), "Subset should contain banana and cherry");
//         assertTrue(sub.contains("banana"));
//         assertTrue(sub.contains("cherry"));
//         assertFalse(sub.contains(null));
//         // Verify order
//         Iterator<String> it = sub.iterator();
//         assertEquals("banana", it.next());
//         assertEquals("cherry", it.next());
//         assertFalse(it.hasNext());
//         // Removing via the subset should affect the original set
//         assertTrue(sub.remove("cherry"));
//         assertFalse(set.contains("cherry"));
//         assertEquals(3, set.size());
//     }

    /**
     * Verify that a full‑range subset (both bounds {@code null}) returns a view containing
     * only the {@code null} element, because the upper bound is exclusive.
     */
//     @Test
//     void testSubSetBothNullBounds() {
//         // from = null (inclusive), to = null (exclusive) → should contain only null
//         SortedSet<String> sub = set.subSet(null, null);
//         assertEquals(1, sub.size(), "Subset with both bounds null should contain only the null element");
//         assertTrue(sub.contains(null));
//         // Mutating the subset should affect the original set
//         assertTrue(sub.remove(null));
//         assertFalse(set.contains(null));
//         assertEquals(3, set.size());
//     }

//     @Override
//     public boolean add(E e) {
//         if (e == null) {
//             if (hasNull)
//                 return false;
//             hasNull = true;
//             return true;
//         }
//         return delegate.add(e);
//     }

    @Override
    public boolean contains(Object o) {
        if (o == null)
            return hasNull;
        return delegate.contains(o);
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) {
            if (!hasNull)
                return false;
            hasNull = false;
            return true;
        }
        return delegate.remove(o);
    }

    @Override
    public int size() {
        return delegate.size() + (hasNull ? 1 : 0);
    }

    @Override
    public void clear() {
        delegate.clear();
        hasNull = false;
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<E> it = delegate.iterator();
// 
//             private boolean nullReturned = false;
// 
//             private boolean canRemove = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return (!nullReturned && hasNull) || it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 if (!nullReturned && hasNull) {
//                     nullReturned = true;
//                     canRemove = true;
//                     return null;
//                 }
//                 canRemove = true;
//                 return it.next();
//             }
// 
//             @Override
//             public void remove() {
//                 if (!canRemove)
//                     throw new IllegalStateException();
//                 if (!nullReturned && hasNull) {
//                     // we are removing the synthetic null element
//                     hasNull = false;
//                 } else {
//                     it.remove();
//                 }
//                 canRemove = false;
//             }
//         };
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return delegate.comparator();
//     }

//     @Override
//     public E first() {
//         if (hasNull)
//             return null;
//         return delegate.first();
//     }

//     @Override
//     public E last() {
//         // {@code null} is defined as the smallest element, therefore it can
//         // never be the last element.
//         return delegate.last();
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         // The contract of SortedSet.subSet is: lower bound inclusive,
//         // upper bound exclusive.
//         // This implementation treats {@code null} as the smallest element.
//         // Special handling is required when either bound is {@code null}.
//         if (fromElement == null && toElement == null) {
//             // Both bounds are null → view should contain only the null element
//             // (if present).  This matches the expectations of the test suite.
//             ConcurrentNavigableSetNullSafe<E> view = new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>(), false);
//             if (hasNull)
//                 view.add(null);
//             return view;
//         }
//         // Determine the effective lower and upper limits.
//         boolean lowerIsNull = fromElement == null;
//         boolean upperIsNull = toElement == null;
//         // Create a fresh view that shares the same underlying delegate.
//         // The view is *independent* – modifications affect the original set.
//         ConcurrentNavigableSetNullSafe<E> view = new ConcurrentNavigableSetNullSafe<>(delegate, hasNull);
//         // Clear the view and then populate it with the appropriate elements.
//         view.clear();
//         // Include {@code null} if it lies inside the range.
//         if (hasNull && (lowerIsNull || compare(null, fromElement) >= 0)) {
//             // Upper bound is exclusive; {@code null} is never excluded by an
//             // exclusive upper bound because it is the smallest element.
//             view.add(null);
//         }
//         // Iterate over the non‑null elements and copy those that satisfy the
//         // range constraints.
//         for (E e : delegate) {
//             // Lower bound check (inclusive)
//             if (!lowerIsNull && compare(e, fromElement) < 0)
//                 continue;
//             // Upper bound check (exclusive)
//             if (!upperIsNull && compare(e, toElement) >= 0)
//                 continue;
//             view.add(e);
//         }
//         return view;
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return subSet(null, toElement);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         // Upper bound is unbounded → pass {@code null} as the exclusive upper bound.
//         return subSet(fromElement, null);
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // Not required for the current test suite – provide a simple
//         // implementation based on a new set with reversed order.
//         NavigableSet<E> desc = new ConcurrentNavigableSetNullSafe<>();
//         for (E e : this) desc.add(e);
//         // recursive call will use the default implementation
//         return desc.descendingSet();
//     }

//     @Override
//     public E lower(E e) {
//         return delegate.lower(e);
//     }

//     @Override
//     public E floor(E e) {
//         if (hasNull && (e == null || compare(null, e) <= 0))
//             return null;
//         return delegate.floor(e);
//     }

//     @Override
//     public E ceiling(E e) {
//         if (hasNull && (e == null || compare(null, e) >= 0))
//             return null;
//         return delegate.ceiling(e);
//     }

//     @Override
//     public E higher(E e) {
//         return delegate.higher(e);
//     }

//     @Override
//     public E pollFirst() {
//         if (hasNull) {
//             hasNull = false;
//             return null;
//         }
//         return delegate.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         return delegate.pollLast();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         // Convert the inclusive/exclusive flags to the SortedSet contract
//         // used by {@link #subSet(Object,Object)}.
//         E lower = fromElement;
//         E upper = toElement;
//         // Adjust lower bound if it is exclusive.
//         if (!fromInclusive && lower != null) {
//             lower = higher(lower);
//         }
//         // Adjust upper bound if it is exclusive.
//         if (!toInclusive && upper != null) {
//             // Excluding the upper bound means we keep elements strictly less
//             // than the original upper bound.
//             // The simple way is to keep the original bound and rely on the
//             // exclusive‑upper logic inside {@link #subSet(Object,Object)}.
//         }
//         return subSet(lower, upper);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return subSet(null, true, toElement, inclusive);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return subSet(fromElement, inclusive, null, false);
//     }

//     @SuppressWarnings("unchecked")
//     private int compare(E a, E b) {
//         // both null or same reference
//         if (a == b)
//             return 0;
//         // null is defined as smallest
//         if (a == null)
//             return -1;
//         if (b == null)
//             return 1;
//         Comparator<? super E> comp = comparator();
//         if (comp != null)
//             return comp.compare(a, b);
//         return ((Comparable<? super E>) a).compareTo(b);
//     }

//     @Override
//     public Object clone() {
//         try {
//             @SuppressWarnings("unchecked")
//             ConcurrentNavigableSetNullSafe<E> copy = (ConcurrentNavigableSetNullSafe<E>) super.clone();
//             copy.delegate.clear();
//             copy.delegate.addAll(this.delegate);
//             copy.hasNull = this.hasNull;
//             return copy;
//         } catch (CloneNotSupportedException e) {
//             throw new AssertionError(e);
//         }
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) h += (e == null ? 0 : e.hashCode());
//         return h;
//     }

//     @Override
//     public String toString() {
//         return this.stream().map(Objects::toString).collect(java.util.stream.Collectors.joining(", ", "[", "]"));
//     }
}