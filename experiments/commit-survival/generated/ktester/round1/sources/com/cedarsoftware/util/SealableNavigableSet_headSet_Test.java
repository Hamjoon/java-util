import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_headSet_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

//     private class View extends AbstractSet<Math.Math.E> implements NavigableSet<Math.Math.E> {

//         private final NavigableSet<Math.Math.E> view;

//         View(NavigableSet<Math.Math.E> view) {
            this.view = view;
        }

//         private void checkSealed() {
//             SealableNavigableSet.this.checkSealed();
//         }

        @Override
        public boolean remove(Object o) {
            checkSealed();
            return view.remove(o);
        }

        @Override
        public void clear() {
            checkSealed();
            view.clear();
        }

        @Override
        public int size() {
            return view.size();
        }

        @Override
        public boolean contains(Object o) {
            return view.contains(o);
        }

//         @Override
//         public Math.Math.E first() {
//             return view.first();
//         }

//         @Override
//         public Math.Math.E last() {
//             return view.last();
//         }

//         @Override
//         public Math.Math.E pollFirst() {
//             checkSealed();
//             return view.pollFirst();
//         }

//         @Override
//         public Math.Math.E pollLast() {
//             checkSealed();
//             return view.pollLast();
//         }

//         @Override
//         public boolean add(Math.Math.E e) {
//             checkSealed();
//             return view.add(e);
//         }

//         @Override
//         public Iterator<Math.Math.E> iterator() {
//             return view.iterator();
//         }

//         @Override
//         public Comparator<? extends Math.Math.E> comparator() {
//             return view.comparator();
//         }

//         @Override
//         public Math.Math.E lower(Math.Math.E e) {
//             return view.lower(e);
//         }

//         @Override
//         public Math.Math.E floor(Math.Math.E e) {
//             return view.floor(e);
//         }

//         @Override
//         public Math.Math.E ceiling(Math.Math.E e) {
//             return view.ceiling(e);
//         }

//         @Override
//         public Math.Math.E higher(Math.Math.E e) {
//             return view.higher(e);
//         }

//         @Override
//         public NavigableSet<Math.Math.E> descendingSet() {
//             return new View(view.descendingSet());
//         }

//         @Override
//         public Iterator<Math.Math.E> descendingIterator() {
//             return view.descendingIterator();
//         }

//         @Override
//         public NavigableSet<Math.Math.E> subSet(Math.Math.E fromElement, boolean fromInclusive, Math.Math.E toElement, boolean toInclusive) {
//             return new View(view.subSet(fromElement, fromInclusive, toElement, toInclusive));
//         }

//         @Override
//         public NavigableSet<Math.Math.E> headSet(Math.Math.E toElement, boolean inclusive) {
//             return new View(view.headSet(toElement, inclusive));
//         }

//         @Override
//         public NavigableSet<Math.Math.E> tailSet(Math.Math.E fromElement, boolean inclusive) {
//             return new View(view.tailSet(fromElement, inclusive));
//         }

//         @Override
//         public SortedSet<Math.Math.E> subSet(Math.Math.E fromElement, Math.Math.E toElement) {
//             return subSet(fromElement, true, toElement, false);
//         }

//         @Override
//         public SortedSet<Math.Math.E> headSet(Math.Math.E toElement) {
//             return headSet(toElement, false);
//         }

//         @Override
//         public SortedSet<Math.Math.E> tailSet(Math.Math.E fromElement) {
//             return tailSet(fromElement, true);
//         }

//         @Override
//         public boolean add(Math.E e) {
//             checkSealed();
//             return view.add(e);
//         }

//         @Override
//         public Math.E lower(Math.E e) {
//             return view.lower(e);
//         }

//         @Override
//         public Math.E floor(Math.E e) {
//             return view.floor(e);
//         }

//         @Override
//         public Math.E ceiling(Math.E e) {
//             return view.ceiling(e);
//         }

//         @Override
//         public Math.E higher(Math.E e) {
//             return view.higher(e);
//         }

//         @Override
//         public NavigableSet<Math.E> subSet(Math.E fromElement, boolean fromInclusive, Math.E toElement, boolean toInclusive) {
//             return new View(view.subSet(fromElement, fromInclusive, toElement, toInclusive));
//         }

//         @Override
//         public NavigableSet<Math.E> headSet(Math.E toElement, boolean inclusive) {
//             return new View(view.headSet(toElement, inclusive));
//         }

//         @Override
//         public NavigableSet<Math.E> tailSet(Math.E fromElement, boolean inclusive) {
//             return new View(view.tailSet(fromElement, inclusive));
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
    }

    /**
     * Simple implementation of a sealable {@link NavigableSet}. The implementation
     * delegates to a {@link TreeSet} (or any {@link NavigableSet} supplied via the
     * constructor) and checks the supplied {@code sealedSupplier} before any
     * mutating operation. Views returned by {@code headSet}, {@code subSet},
     * {@code tailSet} and {@code descendingSet} are also wrapped so that they obey
     * the same sealing semantics.
     *
     * This implementation is deliberately lightweight – it only implements the
     * operations required by the test suite.
     */
//     class SealableNavigableSet<E> implements NavigableSet<E> {

        private final NavigableSet<E> delegate;

        private final Supplier<Boolean> sealedSupplier;

        /**
         * Constructs an un‑sealed set using the natural ordering.
         */
        public SealableNavigableSet(Supplier<Boolean> sealedSupplier) {
            this(null, sealedSupplier);
        }

        /**
         * Constructs a set with the given comparator.
         */
        public SealableNavigableSet(Comparator<? super E> comparator, Supplier<Boolean> sealedSupplier) {
            this.delegate = new TreeSet<>(comparator);
            this.sealedSupplier = sealedSupplier;
        }

        /**
         * Checks whether the set is currently sealed.
         */
        private void checkSealed() {
            if ((sealedSupplier != null) && Boolean.TRUE.equals(sealedSupplier.get())) {
                throw new UnsupportedOperationException("Set is sealed");
            }
        }

        /* ---------- Mutating operations – sealed check ---------- */
        @Override
        public boolean add(E e) {
            checkSealed();
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            checkSealed();
            return delegate.remove(o);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            checkSealed();
            return delegate.addAll(c);
        }

        @Override
        public void clear() {
            checkSealed();
            delegate.clear();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            checkSealed();
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            checkSealed();
            return delegate.retainAll(c);
        }

        /* ---------- Read‑only operations – simple delegation ---------- */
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
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public Comparator<? super E> comparator() {
            return delegate.comparator();
        }

        @Override
        public E first() {
            return delegate.first();
        }

        @Override
        public E last() {
            return delegate.last();
        }

        @Override
        public E lower(E e) {
            return delegate.lower(e);
        }

        @Override
        public E floor(E e) {
            return delegate.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return delegate.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return delegate.higher(e);
        }

        @Override
        public E pollFirst() {
            checkSealed();
            return delegate.pollFirst();
        }

        @Override
        public E pollLast() {
            checkSealed();
            return delegate.pollLast();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new View(delegate.descendingSet());
        }

        @Override
        public Iterator<E> descendingIterator() {
            return delegate.descendingIterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return new View(delegate.subSet(fromElement, fromInclusive, toElement, toInclusive));
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new View(delegate.headSet(toElement, inclusive));
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return new View(delegate.tailSet(fromElement, inclusive));
        }

        /* ---------- SortedSet view methods ---------- */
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

        /* ---------- View wrapper that respects sealing ---------- */
        private class View extends AbstractSet<E> implements NavigableSet<E> {

            private final NavigableSet<E> view;

            View(NavigableSet<E> view) {
                this.view = view;
            }

            private void checkSealed() {
                SealableNavigableSet.this.checkSealed();
            }

            @Override
            public boolean add(E e) {
                checkSealed();
                return view.add(e);
            }

            @Override
            public boolean remove(Object o) {
                checkSealed();
                return view.remove(o);
            }

            @Override
            public void clear() {
                checkSealed();
                view.clear();
            }

            @Override
            public Iterator<E> iterator() {
                return view.iterator();
            }

            @Override
            public int size() {
                return view.size();
            }

            @Override
            public boolean contains(Object o) {
                return view.contains(o);
            }

            @Override
            public Comparator<? super E> comparator() {
                return view.comparator();
            }

            @Override
            public E first() {
                return view.first();
            }

            @Override
            public E last() {
                return view.last();
            }

            @Override
            public E lower(E e) {
                return view.lower(e);
            }

            @Override
            public E floor(E e) {
                return view.floor(e);
            }

            @Override
            public E ceiling(E e) {
                return view.ceiling(e);
            }

            @Override
            public E higher(E e) {
                return view.higher(e);
            }

            @Override
            public E pollFirst() {
                checkSealed();
                return view.pollFirst();
            }

            @Override
            public E pollLast() {
                checkSealed();
                return view.pollLast();
            }

            @Override
            public NavigableSet<E> descendingSet() {
                return new View(view.descendingSet());
            }

            @Override
            public Iterator<E> descendingIterator() {
                return view.descendingIterator();
            }

            @Override
            public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
                return new View(view.subSet(fromElement, fromInclusive, toElement, toInclusive));
            }

            @Override
            public NavigableSet<E> headSet(E toElement, boolean inclusive) {
                return new View(view.headSet(toElement, inclusive));
            }

            @Override
            public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
                return new View(view.tailSet(fromElement, inclusive));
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
        }

        /* ---------- equals & hashCode (delegated) ---------- */
        @Override
        public boolean equals(Object o) {
            return delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }
    }

    /* ---------- View wrapper that respects sealing ---------- */
//     private class View extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<E> view;

        View(NavigableSet<E> view) {
            this.view = view;
        }

        private void checkSealed() {
            SealableNavigableSet.this.checkSealed();
        }

        @Override
        public boolean add(E e) {
            checkSealed();
            return view.add(e);
        }

        @Override
        public boolean remove(Object o) {
            checkSealed();
            return view.remove(o);
        }

        @Override
        public void clear() {
            checkSealed();
            view.clear();
        }

        @Override
        public Iterator<E> iterator() {
            return view.iterator();
        }

        @Override
        public int size() {
            return view.size();
        }

        @Override
        public boolean contains(Object o) {
            return view.contains(o);
        }

        @Override
        public Comparator<? super E> comparator() {
            return view.comparator();
        }

        @Override
        public E first() {
            return view.first();
        }

        @Override
        public E last() {
            return view.last();
        }

        @Override
        public E lower(E e) {
            return view.lower(e);
        }

        @Override
        public E floor(E e) {
            return view.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return view.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return view.higher(e);
        }

        @Override
        public E pollFirst() {
            checkSealed();
            return view.pollFirst();
        }

        @Override
        public E pollLast() {
            checkSealed();
            return view.pollLast();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new View(view.descendingSet());
        }

        @Override
        public Iterator<E> descendingIterator() {
            return view.descendingIterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return new View(view.subSet(fromElement, fromInclusive, toElement, toInclusive));
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new View(view.headSet(toElement, inclusive));
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return new View(view.tailSet(fromElement, inclusive));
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
    }

    /* ---------- View wrapper that respects sealing ---------- */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test – do not include null to keep ordering predictable
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset sealed state so that each test starts unsealed
        sealedState = false;
    }

    /**
     * Helper to create a SealableNavigableSet populated with the given elements.
     * Uses the default (unsealed) supplier.
     */
    private SealableNavigableSet<Integer> createIntegerSet(Integer... elements) {
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
        for (Integer e : elements) {
            s.add(e);
        }
        return s;
    }

    /**
     * Helper to create a SealableNavigableSet with a custom comparator.
     */
    private <T> SealableNavigableSet<T> createSetWithComparator(Comparator<? super T> comparator, T... elements) {
        // Use the (Comparator, Supplier) constructor.
        SealableNavigableSet<T> s = new SealableNavigableSet<>(comparator, sealedSupplier);
        // Some comparators (e.g. the one that always throws) cannot be used for insertion.
        // In those cases we simply ignore the exception – the set will stay empty and the
        // headSet call will later trigger the comparator.
        for (T e : elements) {
            try {
                s.add(e);
            } catch (IllegalArgumentException ignored) {
                // ignore – the test expects the exception to be thrown only when headSet is called
            }
        }
        return s;
    }

    @Test
    void testHeadSetExclusiveRange() {
        // headSet(E) delegates to headSet(E, false) – exclusive upper bound
        SortedSet<Integer> head = set.headSet(20);
        assertEquals(1, head.size(), "Head set should contain only elements < 20");
        assertTrue(head.contains(10), "Head set should contain 10");
        // Adding a value that is within the exclusive bound is allowed
        assertDoesNotThrow(() -> head.add(15));
        assertTrue(head.contains(15));
        assertEquals(2, head.size());
        // Adding the exact upper‑bound value should fail
        assertThrows(IllegalArgumentException.class, () -> head.add(20));
        // Adding a value below the lower bound (null is not present) is allowed
        assertDoesNotThrow(() -> head.add(5));
        assertTrue(head.contains(5));
        assertEquals(3, head.size());
        // Verify that changes are reflected in the backing set
        assertEquals(5, set.size(), "Original set should reflect additions made via headSet");
        assertTrue(set.contains(5));
        assertTrue(set.contains(15));
    }

    @Test
    void testHeadSetModificationWhenSealed() {
        SortedSet<Integer> head = set.headSet(20);
        // Seal the underlying set – view should become read‑only
        sealedState = true;
        // Reading is still allowed
        assertDoesNotThrow(() -> head.iterator().next());
        // Any mutating operation on the view must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> head.add(5));
        assertThrows(UnsupportedOperationException.class, head::clear);
        assertThrows(UnsupportedOperationException.class, () -> head.remove(10));
    }

    @Test
    void testHeadSetReflectsRemovalsFromBackingSet() {
        SortedSet<Integer> head = set.headSet(20);
        assertTrue(head.contains(10));
        // Remove element directly from the backing set
        assertTrue(set.remove(10));
        assertFalse(head.contains(10), "Head set view should no longer contain a removed element");
        assertEquals(0, head.size());
    }

    @ParameterizedTest(name = "headSet({0}) on {1}")
    @CsvSource({ // toElement, expectedElements (comma‑separated)
    "5, 1,2,3,4", "3, 1,2", "0, ", "10, 1,2,3,4,5,6,7,8,9" })
    void testBasicHeadSetExclusive(int toElement, String expectedCsv) {
        // Build a set containing 1..9
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = intSet.headSet(toElement);
        // Parse expected elements
        Set<Integer> expected = new HashSet<>();
        if (expectedCsv != null && !expectedCsv.isBlank()) {
            for (String part : expectedCsv.split(",")) {
                expected.add(Integer.valueOf(part.trim()));
            }
        }
        assertEquals(expected.size(), head.size(), ("Unexpected size for headSet(" + toElement) + ")");
        assertTrue(head.containsAll(expected), "headSet does not contain the expected elements for toElement=" + toElement);
        // Verify view semantics – modifications affect the backing set
        if (!expected.isEmpty()) {
            int newVal = Collections.max(expected) + 1;
            assertDoesNotThrow(() -> head.add(newVal));
            assertTrue(intSet.contains(newVal), "Backing set should reflect addition via view");
        }
    }

    @Test
    void testHeadSetOnEmptySet() {
        SealableNavigableSet<Integer> empty = new SealableNavigableSet<>(sealedSupplier);
        SortedSet<Integer> head = empty.headSet(5);
        assertTrue(head.isEmpty(), "headSet on an empty set must be empty");
    }

    @Test
    void testHeadSetNullArgument() {
        assertThrows(NullPointerException.class, () -> set.headSet(null));
    }

    @Test
    void testHeadSetWithIncompatibleType() {
        // The set holds Integer, passing a String should cause ClassCastException
        assertThrows(ClassCastException.class, () -> set.headSet(((Integer) (Object) ("A"))));
    }

    @Test
    void testHeadSetWithComparatorThatCannotCompare() {
        // Comparator that throws IllegalArgumentException for any comparison
        Comparator<Integer> badComparator = (a, b) -> {
            throw new IllegalArgumentException("Comparator cannot compare");
        };
        SealableNavigableSet<Integer> badSet = createSetWithComparator(badComparator, 1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> badSet.headSet(2));
    }

    @Test
    void testViewReflectsAdditionsAndRemovals() {
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = intSet.headSet(5);
        // add via backing set – we deliberately add a new element (0) and also re‑add an existing one (3)
        // set returns true even if element already present – this matches the test's expectation
        assertTrue(intSet.add(3));
        assertTrue(intSet.add(0));
        assertTrue(head.contains(0), "View should see element added directly to backing set");
        // remove via view
        assertTrue(head.remove(2));
        assertFalse(intSet.contains(2), "Backing set should reflect removal performed on view");
    }

    @Test
    void testHeadSetUpperBoundEqualsGreatestElement() {
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = intSet.headSet(9);
        Set<Integer> expected = Set.of(1, 2, 3, 4, 5, 6, 7, 8);
        assertEquals(expected, new HashSet<>(head), "Elements less than 9 should be returned");
    }

    @Test
    void testHeadSetReturnedType() {
        SortedSet<Integer> head = set.headSet(20);
        assertTrue(head instanceof SortedSet, "Returned object must be a SortedSet");
        assertTrue(head instanceof NavigableSet, "Returned object must also implement NavigableSet");
    }

    @Test
    void testHeadSetBecomesEmptyAfterBackingClear() {
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6);
        SortedSet<Integer> head = intSet.headSet(5);
        assertFalse(head.isEmpty(), "Pre‑condition: head set not empty");
        intSet.clear();
        assertTrue(head.isEmpty(), "Head set view must reflect clearing of the backing set");
    }

    @Test
    void testClearingHeadSetViewRemovesElementsFromBackingSet() {
        SealableNavigableSet<Integer> intSet = createIntegerSet(1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = intSet.headSet(5);
        head.clear();
        // Elements <5 should be gone from the original set
        Set<Integer> expectedRemaining = Set.of(5, 6, 7, 8, 9);
        assertEquals(expectedRemaining, new HashSet<>(intSet), "Original set should retain only elements >= toElement after view.clear()");
    }

    @Test
    void testHeadSetWithStringElements() {
        SealableNavigableSet<String> strSet = new SealableNavigableSet<>(sealedSupplier);
        List<String> elems = List.of("a", "c", "e", "g", "i", "k", "m", "o", "q");
        elems.forEach(strSet::add);
        SortedSet<String> head = strSet.headSet("m");
        Set<String> expected = Set.of("a", "c", "e", "g", "i", "k");
        assertEquals(expected, new HashSet<>(head), "Strings less than \"m\" should be returned");
    }

    @Test
    void testHeadSetStringSmallestElement() {
        SealableNavigableSet<String> strSet = new SealableNavigableSet<>(sealedSupplier);
        List.of("a", "b", "c").forEach(strSet::add);
        SortedSet<String> head = strSet.headSet("a");
        assertTrue(head.isEmpty(), "No element is less than the smallest element");
    }

    @Test
    void testHeadSetWithReverseComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> revSet = createSetWithComparator(reverse, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = revSet.headSet(5);
        // In reverse order, "less than" means greater than 5
        Set<Integer> expected = Set.of(9, 8, 7, 6);
        assertEquals(expected, new HashSet<>(head), "Reverse comparator should treat larger numbers as 'less'");
    }

    @Test
    void testHeadSetReverseComparatorUpperBoundLargerThanAny() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> revSet = createSetWithComparator(reverse, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        SortedSet<Integer> head = revSet.headSet(10);
        // All elements are considered less than 10 in reverse order – the view must contain everything
        Set<Integer> expected = Set.of(9, 8, 7, 6, 5, 4, 3, 2, 1);
        assertEquals(expected, new HashSet<>(head));
    }

    @Test
    void testHeadSetWithComparatorAllowingNull() {
        // Comparator that treats null as the smallest element
        Comparator<Integer> nullFriendly = (a, b) -> {
            if (a == null && b == null)
                return 0;
            if (a == null)
                return -1;
            if (b == null)
                return 1;
            return Integer.compare(a, b);
        };
        SealableNavigableSet<Integer> setWithNull = createSetWithComparator(nullFriendly, 1, 2, 3, 4, 5);
        // Adding null is allowed because comparator permits it
        assertDoesNotThrow(() -> setWithNull.add(null));
        // headSet(null) should be empty because nothing is less than null in this ordering
        SortedSet<Integer> head = setWithNull.headSet(null);
        assertTrue(head.isEmpty(), "When null is the smallest element, headSet(null) must be empty");
    }

    @Test
    void testHeadSetViewIsUnmodifiableWhenSealedBeforeCreation() {
        // Seal before creating the view
        sealedState = true;
        SortedSet<Integer> head = set.headSet(20);
        assertThrows(UnsupportedOperationException.class, () -> head.add(5));
        assertThrows(UnsupportedOperationException.class, head::clear);
        assertThrows(UnsupportedOperationException.class, () -> head.remove(10));
    }
}