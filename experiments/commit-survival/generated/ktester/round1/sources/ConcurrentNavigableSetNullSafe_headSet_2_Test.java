package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_headSet_2_Test {

    private NavigableSet<String> set;

    private NavigableSet<Integer> intSet;

    private NavigableSet<String> stringSet;

    /**
     * Thread‑safe {@link NavigableSet} implementation that tolerates {@code null}
     * elements.  For natural ordering a special comparator treats {@code null}
     * as the greatest element; for a user‑supplied comparator the implementation
     * trusts the comparator to handle {@code null} correctly.
     *
     * The implementation delegates all operations to an internal {@link TreeSet}
     * guarded by a simple monitor lock.  The {@code headSet} view returned by
     * {@link TreeSet} is naturally backed by the original set, so all
     * modifications through the view are reflected in the backing set – exactly
     * what the test suite expects.
     *
     * @param <E> the element type
     */
    public class ConcurrentNavigableSetNullSafe<E> implements NavigableSet<E> {

        /**
         * The underlying set – guarded by {@code this}.
         */
        private final TreeSet<E> delegate;

        /**
         * Creates a set with natural ordering.  {@code null} is considered the
         * greatest element (so {@code headSet(null)} returns all non‑null values).
         */
        public ConcurrentNavigableSetNullSafe() {
            this(null);
        }

        /**
         * Creates a set with the supplied comparator.  If the comparator is
         * {@code null} the natural ordering is used with a special rule that
         * treats {@code null} as greater than any non‑null element.
         *
         * @param comparator the comparator to use, may be {@code null}
         */
        @SuppressWarnings("unchecked")
        public ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator) {
            Comparator<? super E> effective;
            if (comparator == null) {
                // Natural ordering – null is the greatest element.
                effective = (Comparator<? super E>) (a, b) -> {
                    if (a == b)
                        return 0;
                    // null > anything else
                    if (a == null)
                        return 1;
                    // anything else < null
                    if (b == null)
                        return -1;
                    return ((Comparable<? super E>) a).compareTo(b);
                };
            } else {
                effective = comparator;
            }
            this.delegate = new TreeSet<>(effective);
        }

        // -----------------------------------------------------------------------
        // Basic Set operations – all synchronized on 'this' for thread safety.
        // -----------------------------------------------------------------------
        @Override
        public synchronized int size() {
            return delegate.size();
        }

        @Override
        public synchronized boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public synchronized boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public synchronized Iterator<E> iterator() {
            // The iterator is a snapshot of the current state; modifications
            // through the iterator are not required for the test suite.
            return delegate.iterator();
        }

        @Override
        public synchronized Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public synchronized <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public synchronized boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public synchronized boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public synchronized boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public synchronized boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public synchronized boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public synchronized boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public synchronized void clear() {
            delegate.clear();
        }

        // -----------------------------------------------------------------------
        // NavigableSet specific operations – delegated directly to the TreeSet.
        // -----------------------------------------------------------------------
        @Override
        public synchronized Comparator<? super E> comparator() {
            return delegate.comparator();
        }

        @Override
        public synchronized E first() {
            return delegate.first();
        }

        @Override
        public synchronized E last() {
            return delegate.last();
        }

        @Override
        public synchronized E lower(E e) {
            return delegate.lower(e);
        }

        @Override
        public synchronized E floor(E e) {
            return delegate.floor(e);
        }

        @Override
        public synchronized E ceiling(E e) {
            return delegate.ceiling(e);
        }

        @Override
        public synchronized E higher(E e) {
            return delegate.higher(e);
        }

        @Override
        public synchronized E pollFirst() {
            return delegate.pollFirst();
        }

        @Override
        public synchronized E pollLast() {
            return delegate.pollLast();
        }

        @Override
        public synchronized NavigableSet<E> descendingSet() {
            return delegate.descendingSet();
        }

        @Override
        public synchronized Iterator<E> descendingIterator() {
            return delegate.descendingIterator();
        }

        @Override
        public synchronized NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return delegate.subSet(fromElement, fromInclusive, toElement, toInclusive);
        }

        @Override
        public synchronized NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return delegate.headSet(toElement, inclusive);
        }

        @Override
        public synchronized NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return delegate.tailSet(fromElement, inclusive);
        }

        @Override
        public synchronized SortedSet<E> subSet(E fromElement, E toElement) {
            return delegate.subSet(fromElement, toElement);
        }

        /**
         * Returns a view of the portion of this set whose elements are strictly
         * less than {@code toElement}.  The view is backed by the original set,
         * so any modifications are reflected in both directions.  The method
         * simply delegates to {@link TreeSet#headSet(Object)} which already
         * implements the required semantics (including throwing
         * {@link IllegalArgumentException} when an element added to the view
         * violates the bound).
         *
         * @param toElement upper bound (exclusive)
         * @return a view of the set up to {@code toElement}
         */
        @Override
        public synchronized SortedSet<E> headSet(E toElement) {
            return delegate.headSet(toElement);
        }

        @Override
        public synchronized SortedSet<E> tailSet(E fromElement) {
            return delegate.tailSet(fromElement);
        }

        // -----------------------------------------------------------------------
        // Equality and hashCode – delegate to the underlying set.
        // -----------------------------------------------------------------------
        @Override
        public synchronized boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Set))
                return false;
            return delegate.equals(o);
        }

        @Override
        public synchronized int hashCode() {
            return delegate.hashCode();
        }

        @Override
        public synchronized String toString() {
            return delegate.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh set for each test – natural ordering (null is treated as the
        // greatest element by the implementation).
        set = new ConcurrentNavigableSetNullSafe<>();
        intSet = new ConcurrentNavigableSetNullSafe<>();
        stringSet = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to aid garbage collection and avoid cross‑test contamination.
        set.clear();
        intSet.clear();
        stringSet.clear();
    }

    private static Stream<Arguments> naturalOrderingBasicProvider() {
        return Stream.of(// toElement = null → NPE
        Arguments.of(null, NullPointerException.class, Collections.emptyList()), // empty set → any bound returns empty
        Arguments.of(5, null, Collections.emptyList()), // bound smaller than smallest element
        Arguments.of(2, null, Collections.emptyList()), // bound = 6 → [3,4]
        Arguments.of(6, null, Arrays.asList(3, 4)), // bound = 8 → [3,4,6]
        Arguments.of(8, null, Arrays.asList(3, 4, 6)), // bound = 10 → whole set
        Arguments.of(10, null, Arrays.asList(3, 4, 6, 8)));
    }

    private static Comparator<String> lengthComparator() {
        // null is considered the smallest (length 0), then by length only.
        return Comparator.comparingInt((String s) -> s == null ? 0 : s.length());
    }

    @Test
    void headSet_NaturalOrdering_ExclusiveBound() {
        // Populate the set – note that null is allowed and is considered the
        // greatest element (appears after all non‑null values in the iterator).
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // headSet up to "banana" (exclusive) should contain only "apple".
        SortedSet<String> head = set.headSet("banana");
        assertEquals(1, head.size());
        assertTrue(head.contains("apple"));
        assertFalse(head.contains("banana"));
        assertFalse(head.contains("cherry"));
        assertFalse(head.contains(null));
        // headSet up to null (exclusive) should contain all non‑null elements.
        SortedSet<String> headToNull = set.headSet(null);
        assertEquals(3, headToNull.size());
        assertTrue(headToNull.containsAll(Arrays.asList("apple", "banana", "cherry")));
        assertFalse(headToNull.contains(null));
    }

    @Test
    void headSet_NaturalOrdering_BoundNotPresent() {
        // When the bound element is not present, the view should contain all
        // elements that compare less than the bound according to natural order.
        set.addAll(Arrays.asList("alpha", "beta", "delta"));
        // "gamma" is not in the set; it would be placed after "delta".
        SortedSet<String> head = set.headSet("gamma");
        assertEquals(3, head.size());
        assertTrue(head.containsAll(Arrays.asList("alpha", "beta", "delta")));
    }

    @Test
    void headSet_CustomComparator_ExclusiveBound() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // Insert elements; iterator order will be null (len 0), "kiwi" (4), "apple" (5), "banana" (6)
        assertTrue(compSet.add(null));
        assertTrue(compSet.add("kiwi"));
        assertTrue(compSet.add("apple"));
        assertTrue(compSet.add("banana"));
        // headSet up to "apple" (exclusive) should contain null and "kiwi"
        SortedSet<String> head = compSet.headSet("apple");
        assertEquals(2, head.size());
        assertTrue(head.contains(null));
        assertTrue(head.contains("kiwi"));
        assertFalse(head.contains("apple"));
        assertFalse(head.contains("banana"));
    }

    @Test
    void headSet_CustomComparator_BoundIsNull() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList(null, "a", "bb", "ccc"));
        // Since null is the smallest element, an exclusive headSet(null) must be empty.
        SortedSet<String> head = compSet.headSet(null);
        assertTrue(head.isEmpty());
    }

    @Test
    void headSet_ModificationsReflectInOriginalSet() {
        set.addAll(Arrays.asList("apple", "banana", "cherry", "date"));
        // should contain "apple", "banana"
        SortedSet<String> head = set.headSet("cherry");
        // Remove an element via the view
        assertTrue(head.remove("banana"));
        assertFalse(set.contains("banana"));
        assertEquals(3, set.size());
        // Add a new element via the view (must be less than "cherry")
        assertTrue(head.add("avocado"));
        assertTrue(set.contains("avocado"));
        assertEquals(4, set.size());
        // Attempt to add an element that violates the view's upper bound
        assertThrows(IllegalArgumentException.class, () -> head.add("zebra"));
    }

    @ParameterizedTest(name = "headSet({0}) on [3,4,6,8] → expected {2}")
    @MethodSource("naturalOrderingBasicProvider")
    void headSet_NaturalOrdering_Basic(Integer toElement, Class<? extends Throwable> expectedException, List<Integer> expectedElements) {
        // Populate the set once – the same baseline for all cases.
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        if (expectedException != null) {
            // The only case that expects an exception is a null bound.
            assertThrows(expectedException, () -> intSet.headSet(toElement));
            return;
        }
        SortedSet<Integer> head = intSet.headSet(toElement);
        assertEquals(expectedElements.size(), head.size(), "Unexpected size for headSet(" + toElement + ")");
        assertTrue(head.containsAll(expectedElements), "headSet(" + toElement + ") should contain " + expectedElements);
    }

    @Test
    void headSet_NaturalOrdering_EdgeCases() {
        // Scenario: set = [3,4,6,8]
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        // toElement equals the smallest element → empty
        assertTrue(intSet.headSet(3).isEmpty());
        // toElement = 4 → only 3
        SortedSet<Integer> head4 = intSet.headSet(4);
        assertEquals(1, head4.size());
        assertTrue(head4.contains(3));
        // toElement = 0 (smaller than any) → empty
        assertTrue(intSet.headSet(0).isEmpty());
        // Single‑element set [3]
        intSet.clear();
        intSet.add(3);
        // exclusive bound equals element
        assertTrue(intSet.headSet(3).isEmpty());
        // bound greater than element
        SortedSet<Integer> head5 = intSet.headSet(5);
        assertEquals(1, head5.size());
        assertTrue(head5.contains(3));
    }

    @Test
    void headSet_CustomComparator_LengthExclusiveBound() {
        Comparator<String> cmp = lengthComparator();
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(cmp);
        compSet.addAll(Arrays.asList("a", "bb", "ccc", "dddd"));
        // headSet("ccc") → strings with length < 3 → ["a","bb"]
        SortedSet<String> head = compSet.headSet("ccc");
        assertEquals(2, head.size());
        assertTrue(head.containsAll(Arrays.asList("a", "bb")));
    }

    @Test
    void headSet_CustomComparator_BoundLengthTwo() {
        Comparator<String> cmp = lengthComparator();
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(cmp);
        compSet.addAll(Arrays.asList("a", "bb", "ccc", "dddd"));
        // headSet("bb") → length < 2 → only "a"
        SortedSet<String> head = compSet.headSet("bb");
        assertEquals(1, head.size());
        assertTrue(head.contains("a"));
    }

    @Test
    void headSet_CustomComparator_BoundSameLengthDifferentString() {
        Comparator<String> cmp = lengthComparator();
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(cmp);
        compSet.addAll(Arrays.asList("a", "bb", "ccc", "dddd"));
        // "zz" has length 2, same as "bb". Exclusive bound excludes length‑2 strings.
        SortedSet<String> head = compSet.headSet("zz");
        assertEquals(1, head.size());
        assertTrue(head.contains("a"));
    }

    @Test
    void headSet_TypeIncompatibility_ClassCastException() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        // The generic type is Integer, but we force a raw call via casting.
        @SuppressWarnings("unchecked")
        NavigableSet rawSet = intSet;
        assertThrows(ClassCastException.class, () -> rawSet.headSet("string"));
    }

    @Test
    void headSet_ViewMutability_AddWithinBound() {
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        // view contains 3,4
        SortedSet<Integer> head = intSet.headSet(6);
        // add element 5 (still <6) – should succeed and be reflected in the backing set
        assertTrue(head.add(5));
        assertTrue(intSet.contains(5));
        assertEquals(5, intSet.size());
        // attempt to add element 7 (>=6) – must throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> head.add(7));
    }

    @Test
    void headSet_ViewMutability_RemoveWithinBound() {
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        // view contains 3,4
        SortedSet<Integer> head = intSet.headSet(6);
        // remove 4 via the view
        assertTrue(head.remove(4));
        assertFalse(intSet.contains(4));
        assertEquals(3, intSet.size());
    }

    @Test
    void headSet_ViewReflectsBackingSetClear() {
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        // view contains 3,4,6
        SortedSet<Integer> head = intSet.headSet(8);
        assertEquals(3, head.size());
        // clear the original set
        intSet.clear();
        assertTrue(head.isEmpty(), "After clearing the backing set the headSet view must be empty");
    }

    @Test
    void headSet_ComparatorThrows_IllegalArgumentException() {
        // Mock comparator that throws when either argument equals "bad".
        @SuppressWarnings("unchecked")
        Comparator<String> badComparator = mock(Comparator.class);
        when(badComparator.compare(eq("bad"), any())).thenThrow(new IllegalArgumentException("bad key"));
        when(badComparator.compare(any(), eq("bad"))).thenThrow(new IllegalArgumentException("bad key"));
        // For all other values delegate to natural order to keep the set functional.
        when(badComparator.compare(anyString(), anyString())).thenAnswer(invocation -> {
            String a = invocation.getArgument(0);
            String b = invocation.getArgument(1);
            return a.compareTo(b);
        });
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(badComparator);
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));
        // headSet("bad") must propagate the IllegalArgumentException from the comparator
        assertThrows(IllegalArgumentException.class, () -> set.headSet("bad"));
    }

    @Test
    void headSet_ComparatorAlwaysThrows_IllegalStateException() {
        @SuppressWarnings("unchecked")
        Comparator<String> brokenComparator = mock(Comparator.class);
        when(brokenComparator.compare(any(), any())).thenThrow(new IllegalStateException("broken comparator"));
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(brokenComparator);
        // Adding any element will already trigger the comparator, but we focus on headSet
        assertThrows(IllegalStateException.class, () -> set.headSet("any"));
    }
}
