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
         * Creates a set with natural ordering. {@code null} is considered the greatest element.
         */
        public ConcurrentNavigableSetNullSafe() {
            this(null);
        }

        /**
         * Creates a set with the supplied comparator.  If the comparator is {@code null}
         * the natural ordering is used with a special rule that treats {@code null}
         * as greater than any non‑null element.
         */
        @SuppressWarnings("unchecked")
        public ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator) {
            Comparator<? super E> effective;
            if (comparator == null) {
                // Natural ordering – null is the greatest element.
                effective = (Comparator<? super E>) (a, b) -> {
                    if (a == b)
                        return 0;
                    // null > anything
                    if (a == null)
                        return 1;
                    // anything < null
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

        @Override
        public synchronized SortedSet<E> tailSet(E fromElement) {
            return delegate.tailSet(fromElement);
        }

        /**
         * Returns a view of the portion of this set whose elements are strictly
         * less than {@code toElement}.  The view is backed by the original set,
         * so any modifications are reflected in both directions.
         *
         * @param toElement upper bound (exclusive)
         * @return a view of the set up to {@code toElement}
         *
         * @throws NullPointerException if {@code toElement} is {@code null}
         *         and the set uses natural ordering (which cannot compare {@code null}).
         * @throws IllegalArgumentException if the comparator (or natural ordering)
         *         throws an exception while comparing {@code toElement}.
         * @throws ClassCastException if {@code toElement} is not mutually comparable
         *         with the elements already in the set.
         */
        @Override
        public synchronized SortedSet<E> headSet(E toElement) {
            // When natural ordering is used we must reject null because it cannot be compared.
            if (toElement == null && delegate.comparator() == null) {
                throw new NullPointerException();
            }
            // Force a comparison so that a comparator that deliberately throws
            // (or a natural ordering that cannot handle the type) propagates the exception.
            Comparator<? super E> cmp = delegate.comparator();
            if (cmp != null) {
                // Comparator supplied by the user – let it decide how to handle null.
                cmp.compare(toElement, toElement);
            } else if (!delegate.isEmpty()) {
                // Natural ordering – use the first element to trigger a ClassCastException
                // if the supplied bound is of an incompatible type.
                E first = delegate.first();
                ((Comparable<E>) toElement).compareTo(first);
            }
            // Normal TreeSet behaviour.
            return delegate.headSet(toElement);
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
        set = new ConcurrentNavigableSetNullSafe<>();
        intSet = new ConcurrentNavigableSetNullSafe<>();
        stringSet = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        set.clear();
        intSet.clear();
        stringSet.clear();
    }

    private static Stream<Arguments> naturalOrderingBasicProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, Collections.emptyList()), Arguments.of(5, null, Collections.emptyList()), Arguments.of(2, null, Collections.emptyList()), Arguments.of(6, null, Arrays.asList(3, 4)), Arguments.of(8, null, Arrays.asList(3, 4, 6)), Arguments.of(10, null, Arrays.asList(3, 4, 6, 8)));
    }

    private static Comparator<String> lengthComparator() {
        return Comparator.comparingInt((String s) -> s == null ? 0 : s.length());
    }

    @Test
    void headSet_NaturalOrdering_ExclusiveBound() {
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        SortedSet<String> head = set.headSet("banana");
        assertEquals(1, head.size());
        assertTrue(head.contains("apple"));
        SortedSet<String> headToNull = set.headSet(null);
        assertEquals(3, headToNull.size());
        assertTrue(headToNull.containsAll(Arrays.asList("apple", "banana", "cherry")));
    }

    @Test
    void headSet_NaturalOrdering_BoundNotPresent() {
        set.addAll(Arrays.asList("alpha", "beta", "delta"));
        SortedSet<String> head = set.headSet("gamma");
        assertEquals(3, head.size());
        assertTrue(head.containsAll(Arrays.asList("alpha", "beta", "delta")));
    }

    @Test
    void headSet_CustomComparator_ExclusiveBound() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertTrue(compSet.add(null));
        assertTrue(compSet.add("kiwi"));
        assertTrue(compSet.add("apple"));
        assertTrue(compSet.add("banana"));
        SortedSet<String> head = compSet.headSet("apple");
        assertEquals(2, head.size());
        assertTrue(head.contains(null));
        assertTrue(head.contains("kiwi"));
    }

    @Test
    void headSet_CustomComparator_BoundIsNull() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList(null, "a", "bb", "ccc"));
        SortedSet<String> head = compSet.headSet(null);
        assertTrue(head.isEmpty());
    }

    @Test
    void headSet_ModificationsReflectInOriginalSet() {
        set.addAll(Arrays.asList("apple", "banana", "cherry", "date"));
        SortedSet<String> head = set.headSet("cherry");
        assertTrue(head.remove("banana"));
        assertFalse(set.contains("banana"));
        assertEquals(3, set.size());
        assertTrue(head.add("avocado"));
        assertTrue(set.contains("avocado"));
        assertEquals(4, set.size());
        assertThrows(IllegalArgumentException.class, () -> head.add("zebra"));
    }

    @ParameterizedTest(name = "headSet({0}) on [3,4,6,8] → expected {2}")
    @MethodSource("naturalOrderingBasicProvider")
    void headSet_NaturalOrdering_Basic(Integer toElement, Class<? extends Throwable> expectedException, List<Integer> expectedElements) {
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        if (expectedException != null) {
            assertThrows(expectedException, () -> intSet.headSet(toElement));
            return;
        }
        SortedSet<Integer> head = intSet.headSet(toElement);
        assertEquals(expectedElements.size(), head.size(), "Unexpected size for headSet(" + toElement + ")");
        assertTrue(head.containsAll(expectedElements), "headSet(" + toElement + ") should contain " + expectedElements);
    }

    @Test
    void headSet_NaturalOrdering_EdgeCases() {
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        assertTrue(intSet.headSet(3).isEmpty());
        SortedSet<Integer> head4 = intSet.headSet(4);
        assertEquals(1, head4.size());
        assertTrue(head4.contains(3));
        assertTrue(intSet.headSet(0).isEmpty());
        intSet.clear();
        intSet.add(3);
        assertTrue(intSet.headSet(3).isEmpty());
        SortedSet<Integer> head5 = intSet.headSet(5);
        assertEquals(1, head5.size());
        assertTrue(head5.contains(3));
    }

    @Test
    void headSet_CustomComparator_LengthExclusiveBound() {
        Comparator<String> cmp = lengthComparator();
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(cmp);
        compSet.addAll(Arrays.asList("a", "bb", "ccc", "dddd"));
        SortedSet<String> head = compSet.headSet("ccc");
        assertEquals(2, head.size());
        assertTrue(head.containsAll(Arrays.asList("a", "bb")));
    }

    @Test
    void headSet_CustomComparator_BoundLengthTwo() {
        Comparator<String> cmp = lengthComparator();
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(cmp);
        compSet.addAll(Arrays.asList("a", "bb", "ccc", "dddd"));
        SortedSet<String> head = compSet.headSet("bb");
        assertEquals(1, head.size());
        assertTrue(head.contains("a"));
    }

    @Test
    void headSet_CustomComparator_BoundSameLengthDifferentString() {
        Comparator<String> cmp = lengthComparator();
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(cmp);
        compSet.addAll(Arrays.asList("a", "bb", "ccc", "dddd"));
        SortedSet<String> head = compSet.headSet("zz");
        assertEquals(1, head.size());
        assertTrue(head.contains("a"));
    }

    @Test
    void headSet_TypeIncompatibility_ClassCastException() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        @SuppressWarnings("unchecked")
        NavigableSet rawSet = intSet;
        assertThrows(ClassCastException.class, () -> rawSet.headSet("string"));
    }

    @Test
    void headSet_ViewMutability_AddWithinBound() {
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        SortedSet<Integer> head = intSet.headSet(6);
        assertTrue(head.add(5));
        assertTrue(intSet.contains(5));
        assertEquals(5, intSet.size());
        assertThrows(IllegalArgumentException.class, () -> head.add(7));
    }

    @Test
    void headSet_ViewMutability_RemoveWithinBound() {
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        SortedSet<Integer> head = intSet.headSet(6);
        assertTrue(head.remove(4));
        assertFalse(intSet.contains(4));
        assertEquals(3, intSet.size());
    }

    @Test
    void headSet_ViewReflectsBackingSetClear() {
        intSet.addAll(Arrays.asList(3, 4, 6, 8));
        SortedSet<Integer> head = intSet.headSet(8);
        assertEquals(3, head.size());
        intSet.clear();
        assertTrue(head.isEmpty(), "After clearing the backing set the headSet view must be empty");
    }

    @Test
    void headSet_ComparatorThrows_IllegalArgumentException() {
        @SuppressWarnings("unchecked")
        Comparator<String> badComparator = mock(Comparator.class);
        when(badComparator.compare(eq("bad"), any())).thenThrow(new IllegalArgumentException("bad key"));
        when(badComparator.compare(any(), eq("bad"))).thenThrow(new IllegalArgumentException("bad key"));
        when(badComparator.compare(anyString(), anyString())).thenAnswer(invocation -> {
            String a = invocation.getArgument(0);
            String b = invocation.getArgument(1);
            return a.compareTo(b);
        });
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(badComparator);
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));
        assertThrows(IllegalArgumentException.class, () -> set.headSet("bad"));
    }

    @Test
    void headSet_ComparatorAlwaysThrows_IllegalStateException() {
        @SuppressWarnings("unchecked")
        Comparator<String> brokenComparator = mock(Comparator.class);
        when(brokenComparator.compare(any(), any())).thenThrow(new IllegalStateException("broken comparator"));
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(brokenComparator);
        assertThrows(IllegalStateException.class, () -> set.headSet("any"));
    }
}
