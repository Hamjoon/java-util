package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.concurrent.ConcurrentSkipListSet;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableSet_subSet_2_Test extends AbstractSet<E> implements NavigableSet<E> {

    /**
     * The set under test.
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Mutable flag that the {@code sealedSupplier} reads.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier used by {@link SealableNavigableSet} to decide whether it is sealed.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The backing navigable set – not used directly in the tests but kept for
     * compatibility with the original test scaffold.
     */
    @SuppressWarnings("unused")
//     private final NavigableSet<Integer> navSet = new TreeSet<>();

    // -----------------------------------------------------------------
    static class Uncomparable {

        final int value;

        Uncomparable(int v) {
            this.value = v;
        }

        @Override
        public String toString() {
            return "U" + value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with a known ordering.
        set = new SealableNavigableSet<>(sealedSupplier);
        // allow null – the original test suite does this.
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(40);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        set = null;
        sealedState = false;
    }

    // -----------------------------------------------------------------
    private static SealableNavigableSet<Integer> intSet(Integer... elements) {
        // always unsealed for these tests
        Supplier<Boolean> supplier = () -> false;
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(supplier);
        for (Integer e : elements) {
            s.add(e);
        }
        return s;
    }

//     private static <T> List<T> asList(NavigableSet<T> set) {
//         return new ArrayList<>(set);
//     }

    // -----------------------------------------------------------------
//     private static Stream<Arguments> validSubsetProvider() {
//         return Stream.of(// [2,3,4,5]
//         Arguments.of(2, true, 5, true, List.of(2, 3, 4, 5)), // [3,4]
//         Arguments.of(2, false, 5, false, List.of(3, 4)), // [2,3,4]
//         Arguments.of(2, true, 5, false, List.of(2, 3, 4)), // [3,4,5]
//         Arguments.of(2, false, 5, true, List.of(3, 4, 5)));
//     }

    // -----------------------------------------------------------------
//     private static Stream<Arguments> boundaryConditionProvider() {
//         return Stream.of(// singleton set
//         Arguments.of(3, true, 3, true, List.of(3)), // empty set
//         Arguments.of(3, false, 3, false, List.of()));
//     }

    // -----------------------------------------------------------------
//     private static Stream<Arguments> exceptionScenarioProvider() {
//         return Stream.of(Arguments.of(null, true, 5, true, NullPointerException.class), Arguments.of(2, true, null, true, NullPointerException.class), Arguments.of(5, true, 2, true, IllegalArgumentException.class), Arguments.of("string", true, 5, true, ClassCastException.class), Arguments.of(2, true, "string", true, ClassCastException.class));
//     }

    /* -------------------------------------------------------------
     *  Helper
     * ------------------------------------------------------------- */
    private boolean isSealed() {
        // Null supplier should be treated as “unsealed”.
        return sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get());
    }

//     @Test
//     void subSet_isModifiableWhenUnsealed() {
//         // from 10 (inclusive) to 30 (inclusive) – should contain 10,20,30
//         NavigableSet<Integer> sub = set.subSet(10, true, 30, true);
//         assertEquals(3, sub.size());
//         // Adding a value that lies inside the range succeeds.
//         assertTrue(sub.add(25));
//         assertTrue(sub.contains(25));
//         assertEquals(4, sub.size());
//         // parent reflects the change
//         assertEquals(6, set.size());
//         // Adding a value equal to the upper bound (30) is allowed because inclusive.
//         assertTrue(sub.add(30));
//         // Duplicate adds are ignored by Set semantics – size unchanged.
//         assertEquals(4, sub.size());
//         // Adding a value outside the range must throw IllegalArgumentException.
//         assertThrows(IllegalArgumentException.class, () -> sub.add(31));
//         assertThrows(IllegalArgumentException.class, () -> sub.add(5));
//     }

//     @Test
//     void subSet_isReadOnlyWhenSealed() {
//         NavigableSet<Integer> sub = set.subSet(10, true, 30, true);
//         // seal the underlying set
//         sealedState = true;
//         // Traversal must still work.
//         Iterator<Integer> it = sub.iterator();
//         assertDoesNotThrow(it::next);
//         // Any mutating operation must now fail.
//         assertThrows(UnsupportedOperationException.class, () -> sub.add(25));
//         assertThrows(UnsupportedOperationException.class, sub::clear);
//         assertThrows(UnsupportedOperationException.class, () -> sub.remove(20));
//     }

//     @Test
//     void subSet_respectsInclusiveFlags() {
//         // fromInclusive = false, toInclusive = false
//         NavigableSet<Integer> sub = set.subSet(10, false, 30, false);
//         // Should contain only 20 (10 and 30 are excluded)
//         assertEquals(1, sub.size());
//         assertTrue(sub.contains(20));
//         assertFalse(sub.contains(10));
//         assertFalse(sub.contains(30));
//         // Adding a value equal to the excluded bounds must fail.
//         assertThrows(IllegalArgumentException.class, () -> sub.add(10));
//         assertThrows(IllegalArgumentException.class, () -> sub.add(30));
//         // Adding a value strictly inside the range succeeds.
//         assertTrue(sub.add(25));
//         assertTrue(sub.contains(25));
//         assertEquals(2, sub.size());
//     }

//     @Test
//     void subSet_modificationsReflectedInParentSet() {
//         NavigableSet<Integer> sub = set.subSet(15, true, 35, true);
//         // Initially contains 20 and 30
//         assertEquals(2, sub.size());
//         // Remove an element via the subset view.
//         assertTrue(sub.remove(20));
//         assertFalse(set.contains(20));
//         assertEquals(4, set.size());
//         // Add a new element via the subset view.
//         assertTrue(sub.add(25));
//         assertTrue(set.contains(25));
//         assertEquals(5, set.size());
//     }

//     @Test
//     void subSet_illegalArguments() {
//         // fromElement greater than toElement should throw IllegalArgumentException
//         assertThrows(IllegalArgumentException.class, () -> set.subSet(30, true, 10, true));
//         // Null bounds are allowed only if the underlying set permits nulls.
//         // The test set contains a null, so a null lower bound is acceptable.
//         NavigableSet<Integer> sub = set.subSet(null, true, 10, true);
//         assertTrue(sub.contains(null));
//         assertTrue(sub.contains(10));
//         assertEquals(2, sub.size());
//     }

//     @ParameterizedTest(name = "[{index}] subSet({0}, {1}, {2}, {3}) → {4}")
//     @MethodSource("validSubsetProvider")
//     void subSet_validCreation(Integer from, boolean fromInc, Integer to, boolean toInc, List<Integer> expected) {
//         SealableNavigableSet<Integer> localSet = intSet(1, 2, 3, 4, 5, 6);
//         NavigableSet<Integer> sub = localSet.subSet(from, fromInc, to, toInc);
//         assertEquals(expected, asList(sub), "Subset contents differ from expectation");
//     }

//     @ParameterizedTest(name = "[{index}] subSet({0}, {1}, {2}, {3}) → {4}")
//     @MethodSource("boundaryConditionProvider")
//     void subSet_boundaryConditions(Integer from, boolean fromInc, Integer to, boolean toInc, List<Integer> expected) {
//         SealableNavigableSet<Integer> localSet = intSet(1, 2, 3, 4, 5);
//         NavigableSet<Integer> sub = localSet.subSet(from, fromInc, to, toInc);
//         assertEquals(expected, asList(sub), "Boundary condition subset mismatch");
//     }

//     @ParameterizedTest(name = "[{index}] subSet({0}, {1}, {2}, {3}) throws {4}")
//     @MethodSource("exceptionScenarioProvider")
//     void subSet_exceptionScenarios(Object from, boolean fromInc, Object to, boolean toInc, Class<? extends Throwable> expectedException) {
//         // Use a set that does NOT contain null and is based on a TreeSet
//         Supplier<Boolean> supplier = () -> false;
//         SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(supplier);
//         localSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
//         // The call site is typed to Object so we need an unchecked cast.
//         @SuppressWarnings("unchecked")
//         NavigableSet<Integer> casted = (NavigableSet<Integer>) localSet;
//         assertThrows(expectedException, () -> casted.subSet((Integer) from, fromInc, (Integer) to, toInc));
//     }

//     @Test
//     void subSet_nonComparableElementsThrowsClassCastException() {
//         Supplier<Boolean> supplier = () -> false;
//         SealableNavigableSet<Uncomparable> set = new SealableNavigableSet<>(supplier);
//         set.add(new Uncomparable(1));
//         set.add(new Uncomparable(3));
//         Uncomparable lower = new Uncomparable(1);
//         Uncomparable upper = new Uncomparable(3);
//         // The underlying NavigableSet cannot compare Uncomparable instances → CCE
//         assertThrows(ClassCastException.class, () -> set.subSet(lower, true, upper, true));
//     }

    /**
     * Comparator that orders elements according to their natural order,
     * but treats {@code null} as less than any non‑null element.
     */
//     @SuppressWarnings({ "unchecked", "rawtypes" })
//     private static <T> Comparator<T> nullFriendlyComparator() {
//         return (a, b) -> {
//             if (a == b)
//                 return 0;
//             if (a == null)
//                 return -1;
//             if (b == null)
//                 return 1;
//             if (a instanceof Comparable)
//                 return ((Comparable) a).compareTo(b);
//             throw new ClassCastException("Elements must be Comparable");
//         };
//     }

    /* -------------------------------------------------------------
     *  Mutating operations – guard with the sealed supplier
     * ------------------------------------------------------------- */
//     @Override
//     public boolean add(E e) {
//         if (isSealed())
//             throw new UnsupportedOperationException("Set is sealed");
//         return navSet.add(e);
//     }

    @Override
    public boolean remove(Object o) {
        if (isSealed())
            throw new UnsupportedOperationException("Set is sealed");
        return navSet.remove(o);
    }

    @Override
    public void clear() {
        if (isSealed())
            throw new UnsupportedOperationException("Set is sealed");
        navSet.clear();
    }

//     @Override
//     public E pollFirst() {
//         if (isSealed())
//             throw new UnsupportedOperationException("Set is sealed");
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         if (isSealed())
//             throw new UnsupportedOperationException("Set is sealed");
//         return navSet.pollLast();
//     }

    /* -------------------------------------------------------------
     *  Read‑only operations – delegate directly
     * ------------------------------------------------------------- */
//     @Override
//     public Comparator<? super E> comparator() {
//         return navSet.comparator();
//     }

//     @Override
//     public E first() {
//         return navSet.first();
//     }

//     @Override
//     public E last() {
//         return navSet.last();
//     }

//     @Override
//     public E lower(E e) {
//         return navSet.lower(e);
//     }

//     @Override
//     public E floor(E e) {
//         return navSet.floor(e);
//     }

//     @Override
//     public E ceiling(E e) {
//         return navSet.ceiling(e);
//     }

//     @Override
//     public E higher(E e) {
//         return navSet.higher(e);
//     }

    @Override
    public int size() {
        return navSet.size();
    }

    @Override
    public boolean isEmpty() {
        return navSet.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return navSet.contains(o);
    }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return navSet.containsAll(c);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         final Iterator<E> it = navSet.iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return it.next();
//             }
// 
//             @Override
//             public void remove() {
//                 if (isSealed())
//                     throw new UnsupportedOperationException("Set is sealed");
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(navSet, Spliterator.SORTED | Spliterator.DISTINCT | Spliterator.ORDERED);
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         final Iterator<E> it = navSet.descendingIterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return it.next();
//             }
// 
//             @Override
//             public void remove() {
//                 if (isSealed())
//                     throw new UnsupportedOperationException("Set is sealed");
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.descendingSet());
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.subSet(fromElement, fromInclusive, toElement, toInclusive));
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.headSet(toElement, inclusive));
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.tailSet(fromElement, inclusive));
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

    @Override
    public Object[] toArray() {
        return navSet.toArray();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        return navSet.toArray(a);
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         if (isSealed())
//             throw new UnsupportedOperationException("Set is sealed");
//         return navSet.addAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         if (isSealed())
//             throw new UnsupportedOperationException("Set is sealed");
//         return navSet.retainAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         if (isSealed())
//             throw new UnsupportedOperationException("Set is sealed");
//         return navSet.removeAll(c);
//     }
}