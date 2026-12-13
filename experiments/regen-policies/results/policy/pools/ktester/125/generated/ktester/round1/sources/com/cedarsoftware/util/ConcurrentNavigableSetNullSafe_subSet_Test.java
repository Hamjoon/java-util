package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import static java.util.Arrays.asList;
import static java.util.Collections.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_subSet_Test implements NavigableSet<E> {

    /**
     * The set used in most tests – created fresh for each test method.
     */
    private ConcurrentNavigableSetNullSafe<String> baseSet;

    /**
     * Common elements used across tests.
     */
    private static final String APPLE = "apple";

    private static final String BANANA = "banana";

    private static final String CHERRY = "cherry";

    private static final String DATE = "date";

    /**
     * sentinel used to represent a real {@code null} element
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * the comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super E> originalComparator;

    /**
     * the actual concurrent set storing either real elements or the sentinel
     */
    private final NavigableSet<Object> internalSet;

    /**
     * View object used for the special {@code null} bound cases.
     */
//     private class SubSetView extends AbstractSet<E> implements NavigableSet<E> {

//         private final E lower;

        private final boolean lowerInc;

//         private final E upper;

        private final boolean upperInc;

//         SubSetView(E lower, boolean lowerInc, E upper, boolean upperInc) {
            this.lower = lower;
            this.lowerInc = lowerInc;
            this.upper = upper;
            this.upperInc = upperInc;
        }

        /**
         * true if {@code e} lies inside the view's bounds
         */
//         private boolean inRange(E e) {
//             // special case: both bounds null inclusive → only the sentinel
//             if (lower == null && upper == null && lowerInc && upperInc)
//                 return e == null;
//             // lower bound
//             if (lower != null) {
//                 int cmp = compare(e, lower);
//                 if (lowerInc ? cmp < 0 : cmp <= 0)
//                     return false;
//             } else if (!lowerInc) {
//                 // exclusive null lower is illegal (checked earlier)
//                 return false;
//             }
//             // upper bound
//             if (upper != null) {
//                 int cmp = compare(e, upper);
//                 if (upperInc ? cmp > 0 : cmp >= 0)
//                     return false;
//             } else if (!upperInc) {
//                 // exclusive null upper is illegal (checked earlier)
//                 return false;
//             }
//             return true;
//         }

//         @Override
//         public Iterator<E> iterator() {
//             // when the lower bound is null (inclusive) we must emit the sentinel
//             // before the natural ordering of the remaining elements.
//             if (lower == null && lowerInc) {
//                 return new Iterator<E>() {
// 
//                     private boolean nullReturned = false;
// 
//                     private final Iterator<E> parentIt = ConcurrentNavigableSetNullSafe.this.iterator();
// 
//                     private E next;
// 
//                     private boolean hasNextComputed = false;
// 
//                     private void computeNext() {
//                         if (!nullReturned) {
//                             nullReturned = true;
//                             if (ConcurrentNavigableSetNullSafe.this.contains(null) && inRange(null)) {
//                                 next = null;
//                                 hasNextComputed = true;
//                                 return;
//                             }
//                         }
//                         while (parentIt.hasNext()) {
//                             E e = parentIt.next();
//                             // sentinel already handled
//                             if (e == null)
//                                 continue;
//                             if (inRange(e)) {
//                                 next = e;
//                                 hasNextComputed = true;
//                                 return;
//                             }
//                         }
//                         hasNextComputed = false;
//                     }
// 
//                     @Override
//                     public boolean hasNext() {
//                         if (!hasNextComputed)
//                             computeNext();
//                         return hasNextComputed;
//                     }
// 
//                     @Override
//                     public E next() {
//                         if (!hasNext())
//                             throw new NoSuchElementException();
//                         hasNextComputed = false;
//                         return next;
//                     }
// 
//                     @Override
//                     public void remove() {
//                         throw new UnsupportedOperationException();
//                     }
//                 };
//             }
//             // normal filtered iterator
//             return new Iterator<E>() {
// 
//                 private final Iterator<E> parentIt = ConcurrentNavigableSetNullSafe.this.iterator();
// 
//                 private E next;
// 
//                 private boolean hasNextComputed = false;
// 
//                 private void computeNext() {
//                     while (parentIt.hasNext()) {
//                         E e = parentIt.next();
//                         if (inRange(e)) {
//                             next = e;
//                             hasNextComputed = true;
//                             return;
//                         }
//                     }
//                     hasNextComputed = false;
//                 }
// 
//                 @Override
//                 public boolean hasNext() {
//                     if (!hasNextComputed)
//                         computeNext();
//                     return hasNextComputed;
//                 }
// 
//                 @Override
//                 public E next() {
//                     if (!hasNext())
//                         throw new NoSuchElementException();
//                     hasNextComputed = false;
//                     return next;
//                 }
// 
//                 @Override
//                 public void remove() {
//                     parentIt.remove();
//                 }
//             };
//         }

//         @Override
//         public int size() {
//             int cnt = 0;
//             for (E e : this) cnt++;
//             return cnt;
//         }

//         @Override
//         public boolean contains(Object o) {
//             @SuppressWarnings("unchecked")
//             E e = (E) o;
//             return inRange(e) && ConcurrentNavigableSetNullSafe.this.contains(e);
//         }

//         @Override
//         public boolean add(E e) {
//             if (!inRange(e))
//                 throw new IllegalArgumentException("key out of range");
//             return ConcurrentNavigableSetNullSafe.this.add(e);
//         }

//         @Override
//         public boolean remove(Object o) {
//             @SuppressWarnings("unchecked")
//             E e = (E) o;
//             if (!inRange(e))
//                 return false;
//             return ConcurrentNavigableSetNullSafe.this.remove(e);
//         }

//         @Override
//         public Comparator<? super E> comparator() {
//             return ConcurrentNavigableSetNullSafe.this.comparator();
//         }

//         @Override
//         public E lower(E e) {
//             return ConcurrentNavigableSetNullSafe.this.lower(e);
//         }

//         @Override
//         public E floor(E e) {
//             return ConcurrentNavigableSetNullSafe.this.floor(e);
//         }

//         @Override
//         public E ceiling(E e) {
//             return ConcurrentNavigableSetNullSafe.this.ceiling(e);
//         }

//         @Override
//         public E higher(E e) {
//             return ConcurrentNavigableSetNullSafe.this.higher(e);
//         }

//         @Override
//         public E pollFirst() {
//             for (E e : this) {
//                 remove(e);
//                 return e;
//             }
//             return null;
//         }

//         @Override
//         public E pollLast() {
//             E last = null;
//             for (E e : this) last = e;
//             if (last != null)
//                 remove(last);
//             return last;
//         }

//         @Override
//         public E first() {
//             Iterator<E> it = iterator();
//             if (!it.hasNext())
//                 throw new NoSuchElementException();
//             return it.next();
//         }

//         @Override
//         public E last() {
//             E last = null;
//             for (E e : this) last = e;
//             if (last == null)
//                 throw new NoSuchElementException();
//             return last;
//         }

//         @Override
//         public NavigableSet<E> descendingSet() {
//             // descending view of a special sub‑set is not required by the tests;
//             // we delegate to the parent implementation.
//             return ConcurrentNavigableSetNullSafe.this.descendingSet().subSet(upper, upperInc, lower, lowerInc);
//         }

//         @Override
//         public Iterator<E> descendingIterator() {
//             return descendingSet().iterator();
//         }

//         @Override
//         public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//             // compose the new bounds with the existing ones
//             E newLow = (lower == null) ? fromElement : lower;
//             boolean newLowInc = (lower == null) ? fromInclusive : lowerInc;
//             E newHigh = (upper == null) ? toElement : upper;
//             boolean newHighInc = (upper == null) ? toInclusive : upperInc;
//             return ConcurrentNavigableSetNullSafe.this.subSet(newLow, newLowInc, newHigh, newHighInc);
//         }

//         @Override
//         public SortedSet<E> subSet(E fromElement, E toElement) {
//             return subSet(fromElement, true, toElement, false);
//         }

//         @Override
//         public SortedSet<E> headSet(E toElement) {
//             return subSet(lower, lowerInc, toElement, false);
//         }

//         @Override
//         public SortedSet<E> tailSet(E fromElement) {
//             return subSet(fromElement, true, upper, upperInc);
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set with natural ordering and a known content.
        baseSet = new ConcurrentNavigableSetNullSafe<>();
        baseSet.add(APPLE);
        baseSet.add(BANANA);
        baseSet.add(CHERRY);
        // null is allowed by the class under test
        baseSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help the GC and to guarantee isolation between tests.
        if (baseSet != null) {
            baseSet.clear();
        }
    }

    /**
     * Helper to create an integer set (natural order) with optional comparator.
     */
    private ConcurrentNavigableSetNullSafe<Integer> intSet(Comparator<Integer> comp, Integer... values) {
        ConcurrentNavigableSetNullSafe<Integer> set = (comp == null) ? new ConcurrentNavigableSetNullSafe<>() : new ConcurrentNavigableSetNullSafe<>(comp);
        for (Integer v : values) {
            set.add(v);
        }
        // always add the null sentinel (the class under test treats null as a valid element)
        set.add(null);
        return set;
    }

    /**
     * Convert a public element to the internal representation
     */
//     private Object toInternal(E e) {
//         return e == null ? NULL_SENTINEL : e;
//     }

    /**
     * Comparator used by the underlying {@link ConcurrentSkipListSet}.
     */
//     private Comparator<Object> wrapComparator(Comparator<? super E> comp) {
//         return (a, b) -> {
//             if (a == NULL_SENTINEL) {
//                 // sentinel > everything else
//                 return (b == NULL_SENTINEL) ? 0 : 1;
//             }
//             if (b == NULL_SENTINEL) {
//                 // everything else < sentinel
//                 return -1;
//             }
//             @SuppressWarnings("unchecked")
//             E ea = (E) a;
//             @SuppressWarnings("unchecked")
//             E eb = (E) b;
//             if (comp != null) {
//                 return comp.compare(ea, eb);
//             }
//             @SuppressWarnings("unchecked")
//             Comparable<? super E> ce = (Comparable<? super E>) ea;
//             return ce.compareTo(eb);
//         };
//     }

    /**
     * Compare two public elements using the internal ordering.
     */
//     private int compare(E a, E b) {
//         return internalSet.comparator().compare(toInternal(a), toInternal(b));
//     }

    @Test
    void subSet_InclusiveBounds_WithNullUpperBound() {
        // Subset from "banana" (inclusive) to null (inclusive) → should contain banana, cherry, null
        NavigableSet<String> sub = baseSet.subSet(BANANA, true, null, true);
        assertEquals(3, sub.size(), "Subset size should be 3");
        assertTrue(sub.contains(BANANA));
        assertTrue(sub.contains(CHERRY));
        assertTrue(sub.contains(null));
        // Verify ordering inside the subset (natural order, null is considered the greatest sentinel)
        Iterator<String> it = sub.iterator();
        assertEquals(BANANA, it.next());
        assertEquals(CHERRY, it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void subSet_ExclusiveLower_InclusiveUpper() {
        // Subset from "apple" (exclusive) to "cherry" (inclusive) → should contain banana, cherry
        NavigableSet<String> sub = baseSet.subSet(APPLE, false, CHERRY, true);
        assertEquals(2, sub.size(), "Subset size should be 2");
        assertTrue(sub.contains(BANANA));
        assertTrue(sub.contains(CHERRY));
        assertFalse(sub.contains(APPLE));
    }

    @Test
    void subSet_BothInclusive_NullOnly() {
        // Subset from null to null (both inclusive) → should contain only the null element
        NavigableSet<String> sub = baseSet.subSet(null, true, null, true);
        assertEquals(1, sub.size(), "Subset containing only null should have size 1");
        assertTrue(sub.contains(null));
    }

    @Test
    void subSet_BothExclusive_EmptyResult() {
        // Subset from "apple" (exclusive) to "banana" (exclusive) → no elements between them
        NavigableSet<String> sub = baseSet.subSet(APPLE, false, BANANA, false);
        assertTrue(sub.isEmpty(), "Subset should be empty when bounds are exclusive and adjacent");
    }

    @Test
    void subSet_IsLiveView_ChangesReflectedInParent() {
        // Obtain a subset that includes "banana" and "cherry"
        NavigableSet<String> sub = baseSet.subSet(BANANA, true, CHERRY, true);
        assertEquals(2, sub.size());
        // Remove an element via the subset view
        assertTrue(sub.remove(CHERRY));
        assertFalse(baseSet.contains(CHERRY), "Removal through subset must affect the original set");
        // Add a new element via the subset view
        assertTrue(sub.add(DATE));
        assertTrue(baseSet.contains(DATE), "Addition through subset must affect the original set");
    }

    @Test
    void subSet_WithCustomComparator() {
        // Comparator that orders strings by length, null is considered length 0
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        // Build a set with the custom comparator and a few elements
        ConcurrentNavigableSetNullSafe<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 1
        lengthSet.add("a");
        // length 2
        lengthSet.add("bb");
        // length 3
        lengthSet.add("ccc");
        // length 0
        lengthSet.add(null);
        // Subset from "bb" (inclusive) to null (exclusive) → should contain "bb", "ccc"
        NavigableSet<String> sub = lengthSet.subSet("bb", true, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains("bb"));
        assertTrue(sub.contains("ccc"));
        assertFalse(sub.contains(null));
        // Verify ordering according to the length comparator
        Iterator<String> it = sub.iterator();
        // length 2
        assertEquals("bb", it.next());
        // length 3
        assertEquals("ccc", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void subSet_NormalBounds_InclusiveLower_ExclusiveUpper() {
        // original set {1,2,3,4,5,6,null}
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6);
        NavigableSet<Integer> sub = set.subSet(1, true, 5, false);
        assertEquals(Arrays.asList(1, 2, 3, 4), new ArrayList<>(sub), "Subset should contain [1,2,3,4]");
    }

    @Test
    void subSet_NormalBounds_ExclusiveLower_InclusiveUpper() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6);
        NavigableSet<Integer> sub = set.subSet(2, false, 6, true);
        assertEquals(Arrays.asList(3, 4, 5, 6), new ArrayList<>(sub), "Subset should contain [3,4,5,6]");
    }

    @Test
    void subSet_NullLower_InclusiveUpper_Exclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        NavigableSet<Integer> sub = set.subSet(null, true, 3, false);
        assertEquals(Arrays.asList(null, 1, 2), new ArrayList<>(sub), "Subset should be [null,1,2]");
    }

    @Test
    void subSet_NullUpper_InclusiveBoth() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 4, 5, 6);
        NavigableSet<Integer> sub = set.subSet(4, true, null, true);
        assertEquals(Arrays.asList(4, 5, 6, null), new ArrayList<>(sub), "Subset should be [4,5,6,null]");
    }

    @Test
    void subSet_BothNull_InclusiveBoth() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6);
        NavigableSet<Integer> sub = set.subSet(null, true, null, true);
        // The sentinel null appears twice (once as the real null element and once as the sentinel representing null)
        assertEquals(Arrays.asList(null, 1, 2, 3, 4, 5, 6, null), new ArrayList<>(sub), "Subset should contain both null sentinels and all real elements");
    }

    @Test
    void subSet_InvalidBounds_LowerGreaterThanUpper() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(5, true, 2, true), "Lower bound > upper bound must throw IllegalArgumentException");
    }

    @Test
    void subSet_InvalidBounds_BothNullExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(null, false, null, false), "Both bounds null and exclusive is illegal");
    }

    @Test
    void subSet_Mutation_AddElementOutsideRange_ReflectedInParent() {
        // original set {1,2,3,4,5,6,7,null}
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6, 7);
        // [2,3,4]
        NavigableSet<Integer> sub = set.subSet(2, true, 5, false);
        // Adding 7 (outside the original subset range) is allowed because the view is live.
        assertTrue(sub.add(7));
        assertTrue(set.contains(7), "Parent must contain the newly added element");
        // Verify the subset now also contains 7 (it lies after the upper bound, but the view permits it)
        assertTrue(sub.contains(7));
    }

    @Test
    void subSet_Mutation_RemoveElement_ReflectedInParent() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 2, 3, 4);
        // [2,3,4]
        NavigableSet<Integer> sub = set.subSet(2, true, 5, false);
        assertTrue(sub.remove(3));
        assertFalse(set.contains(3), "Removal via subset must affect parent");
        assertEquals(Arrays.asList(2, 4), new ArrayList<>(sub));
    }

    @Test
    void subSet_EmptyBackingSet_ReturnsEmptyView() {
        ConcurrentNavigableSetNullSafe<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<Integer> sub = empty.subSet(null, true, null, false);
        assertTrue(sub.isEmpty(), "Subset of an empty set must be empty");
    }

    @Test
    void subSet_SingleElement_BothInclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 10);
        NavigableSet<Integer> sub = set.subSet(10, true, 10, true);
        assertEquals(Collections.singletonList(10), new ArrayList<>(sub));
    }

    @Test
    void subSet_SingleElement_BothExclusive_Illegal() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 10);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(10, false, 10, false), "Both exclusive on equal bounds should be illegal");
    }

    @Test
    void subSet_SingleElement_NullLower_InclusiveUpperExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 10);
        NavigableSet<Integer> sub = set.subSet(null, true, 10, false);
        assertEquals(Collections.singletonList(null), new ArrayList<>(sub));
    }

    @Test
    void subSet_SingleElement_UpperNull_InclusiveBoth() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 10);
        NavigableSet<Integer> sub = set.subSet(10, true, null, true);
        assertEquals(Arrays.asList(10, null), new ArrayList<>(sub));
    }

    @Test
    void subSet_EqualBounds_InclusiveFalse_ExclusiveTrue_Illegal() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(3, true, 3, false));
    }

    @Test
    void subSet_EqualBounds_InclusiveTrue_ExclusiveFalse_Illegal() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(3, false, 3, true));
    }

    @Test
    void subSet_ReverseComparator_NullLower_InclusiveUpperExclusive() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // Set contains [5,4,3,2,1,null] (null sentinel is considered after all real elements)
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(reverse, 1, 2, 3, 4, 5);
        NavigableSet<Integer> sub = set.subSet(null, true, 2, false);
        // Expected order: null sentinel first, then elements greater than 2 (5,4,3)
        assertEquals(Arrays.asList(null, 5, 4, 3), new ArrayList<>(sub));
    }

    @Test
    void subSet_ReverseComparator_ExclusiveLower_NullUpperInclusive() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(reverse, 1, 2, 3, 4, 5);
        NavigableSet<Integer> sub = set.subSet(4, false, null, true);
        // Elements less than 4 in descending order, then null sentinel
        assertEquals(Arrays.asList(3, 2, 1, null), new ArrayList<>(sub));
    }

    @Test
    void subSet_NonExistentUpperBound_InclusiveFalse() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6, 7);
        // 8 not present
        NavigableSet<Integer> sub = set.subSet(2, true, 8, false);
        assertEquals(Arrays.asList(2, 3, 4, 5, 6, 7), new ArrayList<>(sub));
    }

    @Test
    void subSet_NonExistentLowerBound_Exclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        NavigableSet<Integer> sub = set.subSet(-5, false, 3, true);
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(sub));
    }

    @Test
    void subSet_ExclusiveNullLower_InclusiveUpper_Illegal() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(null, false, 5, true), "Exclusive null lower bound with inclusive upper bound is illegal");
    }

    @Test
    void subSet_ViewTypeAndComparatorPreserved() {
        Comparator<Integer> comp = Comparator.comparingInt(i -> i);
        ConcurrentNavigableSetNullSafe<Integer> original = intSet(comp, 1, 2, 3, 4, 5);
        NavigableSet<Integer> sub = original.subSet(2, true, 5, false);
        assertTrue(sub instanceof ConcurrentNavigableSetNullSafe, "Returned subset must be an instance of ConcurrentNavigableSetNullSafe");
        // The comparator of the subset should be the same as the original's (or null for natural order)
        assertEquals(original.comparator(), sub.comparator(), "Comparator must be preserved in the subset view");
    }

    @Test
    void subSet_TypeMismatch_LowerBoundString_UpperBoundInteger() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        assertThrows(ClassCastException.class, () -> set.subSet((Integer) (Object) "a", true, 5, false), "Mixing String lower bound with Integer set must throw ClassCastException");
    }

    @Test
    void subSet_TypeMismatch_UpperBoundString_LowerBoundInteger() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        assertThrows(ClassCastException.class, () -> set.subSet(1, true, (Integer) (Object) "b", false), "Mixing String upper bound with Integer set must throw ClassCastException");
    }

    @Test
    void subSet_TypeMismatch_CustomComparatorStringBounds() {
        Comparator<Integer> comp = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(comp, 1, 2, 3);
        assertThrows(ClassCastException.class, () -> set.subSet((Integer) (Object) "alpha", false, (Integer) (Object) "omega", true), "String bounds on integer set with custom comparator must throw ClassCastException");
    }

    /**
     * Convert an internal representation back to the public element
     */
//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         return o == NULL_SENTINEL ? null : (E) o;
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
    public boolean contains(Object o) {
        @SuppressWarnings("unchecked")
        E e = (E) o;
        return internalSet.contains(toInternal(e));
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

//     @Override
//     public Iterator<E> iterator() {
//         Iterator<Object> it = internalSet.iterator();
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
//     public Comparator<? super E> comparator() {
//         return originalComparator;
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
//     public E first() {
//         return fromInternal(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return fromInternal(internalSet.last());
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new ConcurrentNavigableSetNullSafe<>(originalComparator, internalSet.descendingSet());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         Iterator<Object> it = internalSet.descendingIterator();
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