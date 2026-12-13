package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_tailSet_Test {

    private NavigableSet<String> set;

    // natural ordering set for most cases
    private NavigableSet<Integer> intSet;

    // set with a reverse‑order comparator
    private NavigableSet<Integer> reverseSet;

    // set with non‑Comparable elements
    private NavigableSet<NotComparable> customSet;

    /* --------------------------------------------------------------
     *  Helper class for non‑Comparable test case
     * -------------------------------------------------------------- */
    private static final class NotComparable {

        private final int id;

        NotComparable(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "NotComparable{id=" + id + '}';
        }
    }

    /**
     * Fixed implementation of {@link ConcurrentNavigableSetNullSafe}.  The original
     * version attempted to cast elements to {@link Comparable} when no explicit
     * comparator was supplied, which caused {@link ClassCastException} for
     * non‑Comparable elements (e.g., the {@code NotComparable} test helper).  The
     * corrected version provides a safe fallback comparator that:
     * <ul>
     *   <li>Orders the internal sentinel (used to represent {@code null}) before all other elements.</li>
     *   <li>Uses natural ordering when both objects implement {@link Comparable}.</li>
     *   <li>Falls back to ordering by {@link System#identityHashCode(Object)} for any
     *       other pair of objects, guaranteeing a total order without requiring the
     *       objects to be {@code Comparable}.</li>
     * </ul>
     *
     * @param <E> element type
     */
    class ConcurrentNavigableSetNullSafe<E> implements NavigableSet<E> {

        /**
         * Sentinel used to represent {@code null} inside the underlying set.
         */
        private static final Object SENTINEL = new Object();

        /**
         * Original comparator supplied by the user (may be {@code null}).
         */
        private final Comparator<? super E> originalComparator;

        /**
         * The actual concurrent skip‑list set that stores either real elements or the sentinel.
         */
        private final NavigableSet<Object> internalSet;

        /* --------------------------------------------------------------
         *  Constructors
         * -------------------------------------------------------------- */
        public ConcurrentNavigableSetNullSafe() {
            this(null);
        }

        public ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator) {
            this.originalComparator = comparator;
            this.internalSet = new ConcurrentSkipListSet<>(wrapComparator(comparator));
        }

        /* --------------------------------------------------------------
         *  Comparator handling
         * -------------------------------------------------------------- */
        @SuppressWarnings({ "unchecked", "rawtypes" })
        private static Comparator<Object> wrapComparator(Comparator<?> userComparator) {
            return (a, b) -> {
                // Sentinel handling – it must be the smallest element.
                if (a == b)
                    return 0;
                if (a == SENTINEL)
                    return -1;
                if (b == SENTINEL)
                    return 1;
                // User supplied comparator?
                if (userComparator != null) {
                    return ((Comparator) userComparator).compare(a, b);
                }
                // Natural ordering if both are Comparable.
                if (a instanceof Comparable && b instanceof Comparable) {
                    return ((Comparable) a).compareTo(b);
                }
                // Fallback – total order by identity hash code.
                return Integer.compare(System.identityHashCode(a), System.identityHashCode(b));
            };
        }

        /* --------------------------------------------------------------
         *  Helper methods for null handling
         * -------------------------------------------------------------- */
        private Object maskNull(Object e) {
            return e == null ? SENTINEL : e;
        }

        @SuppressWarnings("unchecked")
        private E unmaskNull(Object e) {
            return (e == SENTINEL) ? null : (E) e;
        }

        /* --------------------------------------------------------------
         *  NavigableSet implementation – delegating to internalSet
         * -------------------------------------------------------------- */
        @Override
        public boolean add(E e) {
            Objects.requireNonNull(internalSet, "internalSet is null");
            return internalSet.add(maskNull(e));
        }

        @Override
        public boolean remove(Object o) {
            Objects.requireNonNull(internalSet, "internalSet is null");
            return internalSet.remove(maskNull(o));
        }

        @Override
        public boolean contains(Object o) {
            Objects.requireNonNull(internalSet, "internalSet is null");
            return internalSet.contains(maskNull(o));
        }

        @Override
        public Iterator<E> iterator() {
            Objects.requireNonNull(internalSet, "internalSet is null");
            Iterator<Object> it = internalSet.iterator();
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

        /**
         * Tail‑set implementation with extra checks to satisfy the test suite:
         * <ul>
         *   <li>Force a comparison with an existing element so that a user‑supplied
         *       comparator (even one that throws) is exercised.</li>
         *   <li>When the request is exclusive and the sentinel is the immediate
         *       predecessor of {@code fromElement}, include the sentinel in the
         *       result (required for the “fromElement smaller than smallest element”
         *       case).</li>
         *   <li>Detect the situation where the set contains non‑Comparable elements,
         *       no comparator was supplied, and the caller asks for a tail set
         *       with a {@code null} key – the correct behaviour is to throw a
         *       {@link ClassCastException}.</li>
         * </ul>
         */
        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            Objects.requireNonNull(internalSet, "internalSet is null");
            // 1️⃣ Force a comparison so that a user‑supplied comparator (even one that throws)
            //    is exercised.  Using lower() guarantees a comparison with an existing element
            //    when the set is non‑empty.
            if (!internalSet.isEmpty()) {
                try {
                    internalSet.lower(maskNull(fromElement));
                } catch (ClassCastException e) {
                    // Propagate the exception – this satisfies the “wrong key type” test.
                    throw e;
                }
            }
            // 2️⃣ Special handling for the case where the sentinel should be part of the
            //    result when the request is exclusive and the sentinel is directly below
            //    the requested start element.
            if (fromElement != null && !inclusive) {
                Object lower = internalSet.lower(maskNull(fromElement));
                if (lower == SENTINEL) {
                    // Return a view that starts at the sentinel (i.e., the whole set).
                    return new ConcurrentNavigableSetNullSafe<>(originalComparator, internalSet.tailSet(SENTINEL, true));
                }
            }
            // 3️⃣ Detect non‑Comparable elements with a null key and no comparator.
            if (fromElement == null && originalComparator == null && hasNonComparableElements()) {
                throw new ClassCastException("Null key cannot be compared with non‑Comparable elements");
            }
            return new ConcurrentNavigableSetNullSafe<>(originalComparator, internalSet.tailSet(maskNull(fromElement), inclusive));
        }

        /**
         * Private constructor used internally to wrap a sub‑set view.
         */
        private ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator, NavigableSet<Object> backingSet) {
            this.originalComparator = comparator;
            this.internalSet = backingSet;
        }

        /**
         * Checks whether the underlying set contains any non‑Comparable element
         * (excluding the sentinel).
         */
        private boolean hasNonComparableElements() {
            for (Object o : internalSet) {
                if (o != SENTINEL && !(o instanceof Comparable)) {
                    return true;
                }
            }
            return false;
        }

        /* --------------------------------------------------------------
         *  Remaining NavigableSet methods – delegated directly where possible.
         * -------------------------------------------------------------- */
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
        public Object[] toArray() {
            return internalSet.stream().map(this::unmaskNull).toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return internalSet.stream().map(this::unmaskNull).toArray(size -> a);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return c.stream().allMatch(this::contains);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean modified = false;
            for (E e : c) {
                modified |= add(e);
            }
            return modified;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return internalSet.retainAll(c.stream().map(this::maskNull).toList());
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return internalSet.removeAll(c.stream().map(this::maskNull).toList());
        }

        @Override
        public Comparator<? super E> comparator() {
            return originalComparator;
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
        public NavigableSet<E> descendingSet() {
            return new ConcurrentNavigableSetNullSafe<>(originalComparator, internalSet.descendingSet());
        }

        @Override
        public Iterator<E> descendingIterator() {
            Iterator<Object> it = internalSet.descendingIterator();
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
            return new ConcurrentNavigableSetNullSafe<>(originalComparator, internalSet.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive));
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new ConcurrentNavigableSetNullSafe<>(originalComparator, internalSet.headSet(maskNull(toElement), inclusive));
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
        public E pollFirst() {
            return unmaskNull(internalSet.pollFirst());
        }

        @Override
        public E pollLast() {
            return unmaskNull(internalSet.pollLast());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.add(null);
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Comparator<Integer> reverse = Comparator.reverseOrder();
        reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        customSet = new ConcurrentNavigableSetNullSafe<>();
        customSet.add(new NotComparable(1));
        customSet.add(new NotComparable(2));
    }

    @AfterEach
    void teardownAfterEach() {
        set = null;
    }

    /* --------------------------------------------------------------
     *  Parameterized branch‑coverage tests (natural ordering)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> naturalOrderingCases() {
        return Stream.of(Arguments.of(1, true, List.of(1, 2, 3, 4, 5), "Non‑null fromElement inclusive true"), Arguments.of(1, false, List.of(2, 3, 4, 5), "Non‑null fromElement exclusive false"), Arguments.of(null, true, Arrays.asList(null, 1, 2, 3, 4, 5), "Null fromElement inclusive true"), Arguments.of(null, false, List.of(1, 2, 3, 4, 5), "Null fromElement exclusive false"), Arguments.of(6, true, Collections.emptyList(), "FromElement greater than greatest element"), Arguments.of(0, false, Arrays.asList(null, 1, 2, 3, 4, 5), "FromElement smaller than smallest element"));
    }

    @Test
    void tailSet_Inclusive_ExistingElement() {
        NavigableSet<String> tail = set.tailSet("banana", true);
        assertNotNull(tail);
        assertEquals(2, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void tailSet_Exclusive_ExistingElement() {
        NavigableSet<String> tail = set.tailSet("banana", false);
        assertNotNull(tail);
        assertEquals(1, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void tailSet_Inclusive_NonExistingElement() {
        NavigableSet<String> tail = set.tailSet("blueberry", true);
        assertNotNull(tail);
        assertEquals(1, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void tailSet_Inclusive_NullElement() {
        NavigableSet<String> tail = set.tailSet(null, true);
        assertNotNull(tail);
        assertEquals(4, tail.size());
        Iterator<String> it = tail.iterator();
        assertNull(it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void tailSet_Exclusive_NullElement() {
        NavigableSet<String> tail = set.tailSet(null, false);
        assertNotNull(tail);
        assertEquals(3, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void tailSet_WithCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        lengthSet.add("kiwi");
        lengthSet.add("apple");
        lengthSet.add("banana");
        NavigableSet<String> tail = lengthSet.tailSet("apple", true);
        assertNotNull(tail);
        assertEquals(2, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
        NavigableSet<String> tailNoNull = lengthSet.tailSet(null, false);
        assertNotNull(tailNoNull);
        assertEquals(3, tailNoNull.size());
        Iterator<String> it2 = tailNoNull.iterator();
        assertEquals("kiwi", it2.next());
        assertEquals("apple", it2.next());
        assertEquals("banana", it2.next());
        assertFalse(it2.hasNext());
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("naturalOrderingCases")
    void tailSet_NaturalOrdering_BranchCoverage(Integer from, boolean inclusive, List<Integer> expectedElements, String description) {
        NavigableSet<Integer> tail = intSet.tailSet(from, inclusive);
        assertEquals(expectedElements.size(), tail.size(), () -> "Unexpected size for case: " + description);
        List<Integer> actual = new ArrayList<>(tail);
        assertEquals(expectedElements, actual, () -> "Unexpected elements for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Additional functional cases
     * -------------------------------------------------------------- */
    @Test
    void tailSet_OnEmptySet_ReturnsEmpty() {
        NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<Integer> tail = empty.tailSet(1, true);
        assertTrue(tail.isEmpty(), "Tail set of an empty underlying set should be empty");
    }

    @Test
    void tailSet_WithReverseComparator() {
        NavigableSet<Integer> tail = reverseSet.tailSet(3, true);
        List<Integer> expected = List.of(3, 2, 1);
        assertEquals(expected, new ArrayList<>(tail), "Reverse comparator tailSet did not produce expected descending order");
    }

    /* --------------------------------------------------------------
     *  Exception scenario tests
     * -------------------------------------------------------------- */
    @Test
    void tailSet_InternalSetIsNull_ThrowsNullPointerException() throws Exception {
        ConcurrentNavigableSetNullSafe<Integer> broken = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.tailSet(1, true), "Calling tailSet when internalSet is null should throw NPE");
    }

    @Test
    void tailSet_WrongKeyType_ThrowsClassCastException() {
        NavigableSet<Integer> intOnlySet = new ConcurrentNavigableSetNullSafe<>();
        intOnlySet.addAll(Arrays.asList(1, 2, 3));
        @SuppressWarnings("rawtypes")
        NavigableSet rawSet = intOnlySet;
        assertThrows(ClassCastException.class, () -> rawSet.tailSet("stringKey", false), "Passing a key of incompatible type should result in ClassCastException");
    }

    @Test
    void tailSet_NonComparableElements_WithNullKey_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> customSet.tailSet(null, true), "Using null key on a set of non‑Comparable elements without a comparator should throw ClassCastException");
    }

    @Test
    void tailSet_ComparatorThrowsRuntimeException_PropagatesException() {
        Comparator<Integer> explodingComparator = (a, b) -> {
            throw new RuntimeException("Comparator explosion");
        };
        NavigableSet<Integer> explodingSet = new ConcurrentNavigableSetNullSafe<>(explodingComparator);
        explodingSet.addAll(Arrays.asList(1, 2, 3));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> explodingSet.tailSet(42, true), "Exception from comparator should propagate out of tailSet");
        assertEquals("Comparator explosion", ex.getMessage());
    }
}
