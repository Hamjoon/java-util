package com.cedarsoftware.util;

import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableSet;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Supplier;
import java.util.AbstractSet;
import java.util.ConcurrentModificationException;
import java.util.concurrent.ConcurrentSkipListSet;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableSet_lower_Test extends AbstractSet<E> implements NavigableSet<E> {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The underlying set that stores all non‑null elements.
     */
//     private final NavigableSet<E> navSet;

    /**
     * Tracks whether a {@code null} element is present.
     */
    private boolean hasNull = false;

//     @BeforeEach
    void setupBeforeEach() {
        // default constructor used in the original test suite
        set = new SealableNavigableSet<>(sealedSupplier);
        // Populate the set with a known ordering and a null element
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a fresh, un‑sealed state
        sealedState = false;
    }

    // ---------- basic behavior ----------
//     private static Stream<Arguments> basicBehaviorProvider() {
//         return Stream.of(Arguments.of(4, 3, "Set contains [1,3,5]; the greatest element less than 4 is 3."), Arguments.of(1, null, "1 is the smallest element in the set; there is no lower element, so null is returned."), Arguments.of(0, null, "All elements are greater than 0; lower should return null."), Arguments.of(6, 5, "6 is greater than the greatest element; lower returns the highest element 5."));
//     }

    // ---------- empty set ----------
//     private static Stream<Arguments> emptySetProvider() {
//         return Stream.of(Arguments.of(5, null, "When the underlying set is empty, any call to lower should return null."), Arguments.of(null, null, "Calling lower(null) on an empty set should also return null (no elements to compare)."));
//     }

    // ---------- custom comparator (nullsLast) ----------
//     private static Stream<Arguments> nullsLastProvider() {
//         return Stream.of(Arguments.of(null, 4, "Comparator orders null as the greatest element (nullsLast). lower(null) should return the greatest non‑null element, which is 4."), Arguments.of(3, 2, "With nullsLast comparator, lower(3) returns the greatest element strictly less than 3, i.e., 2."), Arguments.of(2, null, "lower(2) returns null because there is no element less than 2; null is considered greater, not less."));
//     }

    // ---------- custom comparator (reverse order) ----------
//     private static Stream<Arguments> reverseOrderProvider() {
//         return Stream.of(Arguments.of(4, 5, "Set is ordered in descending natural order. The greatest element less than 4 (according to reverse comparator) is 5."), Arguments.of(5, null, "5 is the highest element in a descending set; there is no element lower than it, so null is returned."), Arguments.of(0, 1, "In descending order, lower(0) yields the element that would appear after 0, which is 1."));
//     }

    // ---------- boundary integer values ----------
//     private static Stream<Arguments> boundaryValuesProvider() {
//         return Stream.of(Arguments.of(Integer.MAX_VALUE, 0, "Set contains Integer.MIN_VALUE, 0, Integer.MAX_VALUE. lower(Integer.MAX_VALUE) returns the greatest element less than MAX_VALUE, which is 0."), Arguments.of(Integer.MIN_VALUE, null, "lower(Integer.MIN_VALUE) returns null because there is no element smaller than the minimum value."), Arguments.of(-100, Integer.MIN_VALUE, "For e = -100, the greatest element less than -100 is Integer.MIN_VALUE."));
//     }

    /* -------------------------------------------------------
     * Helper to replace the private delegate NavigableSet (navSet) via reflection.
     * ------------------------------------------------------ */
//     @SuppressWarnings("unchecked")
//     private <E> SealableNavigableSet<E> createSetWithDelegate(NavigableSet<E> delegate) {
//         SealableNavigableSet<E> wrapper = new SealableNavigableSet<>(sealedSupplier);
//         try {
//             Field f = SealableNavigableSet.class.getDeclaredField("navSet");
//             f.setAccessible(true);
//             f.set(wrapper, delegate);
//         } catch (Exception ex) {
//             throw new RuntimeException("Failed to inject delegate set", ex);
//         }
//         return wrapper;
//     }

//     @Test
//     void lowerReturnsGreatestElementLessThanGiven() {
//         assertEquals(10, set.lower(20), "lower(20) should return 10");
//         assertEquals(20, set.lower(25), "lower(25) should return 20");
//         assertNull(set.lower(10), "lower(10) should return null because no element is less");
//     }

//     @Test
//     void lowerHandlesNullElementCorrectly() {
//         // The set contains a null element, which is considered the smallest.
//         // According to TreeSet semantics, lower(null) throws NPE, but the
//         // ConcurrentNavigableSetNullSafe implementation tolerates null.
//         assertNull(set.lower(null), "lower(null) should return null when null is the smallest element");
//     }

//     @Test
//     void lowerWorksWhenSetIsSealed() {
//         // switch to sealed (read‑only) mode
//         sealedState = true;
//         assertDoesNotThrow(() -> {
//             Integer result = set.lower(25);
//             assertEquals(20, result);
//         }, "lower should be callable even when the set is sealed");
//     }

//     @Test
//     void lowerReturnsNullWhenSetIsEmpty() {
//         // Clear the set (the view respects the sealed state, but we are unsealed)
//         set.clear();
//         assertTrue(set.isEmpty(), "Set should be empty after clear");
//         assertNull(set.lower(10), "lower on an empty set must return null");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("basicBehaviorProvider")
//     void lowerBasicBehavior(Integer query, Integer expected, String description) {
//         // set = [1,3,5]
//         NavigableSet<Integer> delegate = new TreeSet<>(Arrays.asList(1, 3, 5));
//         SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
//         assertEquals(expected, s.lower(query), description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("emptySetProvider")
//     void lowerEmptySet(Integer query, Integer expected, String description) {
//         NavigableSet<Integer> delegate = new TreeSet<>();
//         SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
//         assertEquals(expected, s.lower(query), description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("nullsLastProvider")
//     void lowerCustomComparatorNullsLast(Integer query, Integer expected, String description) {
//         Comparator<Integer> nullsLast = Comparator.nullsLast(Integer::compareTo);
//         NavigableSet<Integer> delegate = new TreeSet<>(nullsLast);
//         delegate.addAll(Arrays.asList(1, 2, 3, 4, null));
//         SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
//         assertEquals(expected, s.lower(query), description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("reverseOrderProvider")
//     void lowerCustomComparatorReverse(Integer query, Integer expected, String description) {
//         Comparator<Integer> reverse = Comparator.reverseOrder();
//         NavigableSet<Integer> delegate = new TreeSet<>(reverse);
//         delegate.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
//         assertEquals(expected, s.lower(query), description);
//     }

    // ---------- type mismatch ----------
//     @Test
//     void lowerTypeMismatchThrowsClassCastException() {
//         // underlying set holds Integers
//         NavigableSet<Integer> delegate = new TreeSet<>(Arrays.asList(1, 2, 3));
//         SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
//         assertThrows(ClassCastException.class, () -> s.lower((Integer) (Object) "string"), "Passing a String to a set of Integers should cause ClassCastException.");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("boundaryValuesProvider")
//     void lowerBoundaryIntegerValues(Integer query, Integer expected, String description) {
//         NavigableSet<Integer> delegate = new TreeSet<>(Arrays.asList(Integer.MIN_VALUE, 0, Integer.MAX_VALUE));
//         SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
//         assertEquals(expected, s.lower(query), description);
//     }

    // ---------- null argument with natural ordering ----------
//     @Test
//     void lowerNullArgumentWithNaturalOrderingThrowsNPE() {
//         NavigableSet<Integer> delegate = new TreeSet<>(Arrays.asList(1, 2, 3));
//         SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
//         assertThrows(NullPointerException.class, () -> s.lower(null), "Calling lower(null) on a naturally ordered set should throw NullPointerException.");
//     }

    // ---------- null underlying set ----------
//     @Test
//     void lowerWithNullUnderlyingSetThrowsNPE() throws Exception {
//         // Construct a normal wrapper then replace the delegate with null.
//         SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
//         Field f = SealableNavigableSet.class.getDeclaredField("navSet");
//         f.setAccessible(true);
//         f.set(s, null);
//         assertThrows(NullPointerException.class, () -> s.lower(10), "When the underlying NavigableSet is null, lower(e) should throw NullPointerException.");
//     }

    // ---------- comparator throws exception ----------
//     @Test
//     void lowerWhenComparatorThrowsExceptionPropagates() {
//         Comparator<Integer> exploding = (a, b) -> {
//             if (Objects.equals(a, 5) || Objects.equals(b, 5)) {
//                 throw new IllegalArgumentException("Comparator refuses to compare value 5");
//             }
//             return Integer.compare(a, b);
//         };
//         NavigableSet<Integer> delegate = new TreeSet<>(exploding);
//         delegate.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         SealableNavigableSet<Integer> s = createSetWithDelegate(delegate);
//         assertThrows(IllegalArgumentException.class, () -> s.lower(5), "Comparator that throws should cause lower(5) to propagate IllegalArgumentException.");
//     }

//     @Override
//     public boolean add(E e) {
//         if (sealedSupplier.get())
//             throw new IllegalStateException("Set is sealed – modifications are not allowed");
//         if (e == null) {
//             if (hasNull)
//                 return false;
//             hasNull = true;
//             return true;
//         }
//         return navSet.add(e);
//     }

    @Override
    public boolean remove(Object o) {
        if (sealedSupplier.get())
            throw new IllegalStateException("Set is sealed – modifications are not allowed");
        if (o == null) {
            if (!hasNull)
                return false;
            hasNull = false;
            return true;
        }
        return navSet.remove(o);
    }

    @Override
    public void clear() {
        if (sealedSupplier.get())
            throw new IllegalStateException("Set is sealed – modifications are not allowed");
        hasNull = false;
        navSet.clear();
    }

    @Override
    public boolean contains(Object o) {
        if (o == null)
            return hasNull;
        return navSet.contains(o);
    }

    @Override
    public int size() {
        return (hasNull ? 1 : 0) + navSet.size();
    }

    @Override
    public boolean isEmpty() {
        return !hasNull && navSet.isEmpty();
    }

//     @Override
//     public Iterator<E> iterator() {
//         // iterator that returns the null element first (if present) and then the
//         // rest of the sorted set.
//         return new Iterator<E>() {
// 
//             private boolean nullReturned = !hasNull;
// 
//             private final Iterator<E> it = navSet.iterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return !nullReturned || it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 if (!nullReturned) {
//                     nullReturned = true;
//                     @SuppressWarnings("unchecked")
//                     E n = (E) null;
//                     return n;
//                 }
//                 return it.next();
//             }
// 
//             @Override
//             public void remove() {
//                 if (!nullReturned && hasNull) {
//                     // removing the null element
//                     hasNull = false;
//                     nullReturned = true;
//                 } else {
//                     it.remove();
//                 }
//             }
//         };
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return navSet.comparator();
//     }

//     @Override
//     public E lower(E e) {
//         // According to the contract, lower(null) returns null because there is
//         // no element strictly less than null.
//         if (e == null)
//             return null;
//         // First try to find a non‑null element that is lower.
//         E candidate = navSet.lower(e);
//         if (candidate != null)
//             return candidate;
//         // If none found but the set contains a null element, that null is the
//         // greatest element that is strictly less than any non‑null value.
//         return hasNull ? null : null;
//     }

//     @Override
//     public E floor(E e) {
//         if (e == null)
//             return hasNull ? null : null;
//         E candidate = navSet.floor(e);
//         if (candidate != null)
//             return candidate;
//         return hasNull ? null : null;
//     }

//     @Override
//     public E ceiling(E e) {
//         if (e == null)
//             return hasNull ? null : null;
//         return navSet.ceiling(e);
//     }

//     @Override
//     public E higher(E e) {
//         // null is smallest, so higher is first non‑null
//         if (e == null)
//             return navSet.first();
//         return navSet.higher(e);
//     }

//     @Override
//     public E pollFirst() {
//         if (sealedSupplier.get())
//             throw new IllegalStateException("Set is sealed – modifications are not allowed");
//         if (hasNull) {
//             hasNull = false;
//             return null;
//         }
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         if (sealedSupplier.get())
//             throw new IllegalStateException("Set is sealed – modifications are not allowed");
//         // null is considered the smallest element, therefore never the last.
//         return navSet.pollLast();
//     }

//     @Override
//     public E first() {
//         return hasNull ? null : navSet.first();
//     }

//     @Override
//     public E last() {
//         return navSet.last();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         throw new UnsupportedOperationException("descendingSet not needed for tests");
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         throw new UnsupportedOperationException("descendingIterator not needed for tests");
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         throw new UnsupportedOperationException("subSet not needed for tests");
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         throw new UnsupportedOperationException("headSet not needed for tests");
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         throw new UnsupportedOperationException("tailSet not needed for tests");
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         throw new UnsupportedOperationException("subSet not needed for tests");
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         throw new UnsupportedOperationException("headSet not needed for tests");
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         throw new UnsupportedOperationException("tailSet not needed for tests");
//     }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(this, 0);
//     }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size()];
        int i = 0;
        if (hasNull)
            result[i++] = null;
        for (E e : navSet) result[i++] = e;
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        int sz = size();
        T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        int i = 0;
        if (hasNull)
            arr[i++] = null;
        for (E e : navSet) arr[i++] = (T) e;
        if (arr.length > sz)
            arr[sz] = null;
        return arr;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) if (add(e))
//             changed = true;
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        if (hasNull && !c.contains(null)) {
            hasNull = false;
            changed = true;
        }
        if (navSet.retainAll(c))
            changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        if (hasNull && c.contains(null)) {
            hasNull = false;
            changed = true;
        }
        if (navSet.removeAll(c))
            changed = true;
        return changed;
    }
}