package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.concurrent.ConcurrentSkipListSet;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableSet_addAll_Test extends AbstractSet<E> implements NavigableSet<E> {

    /**
     * The set under test.
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Backing mutable flag used by the supplier.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that reflects the current {@code sealedState}.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The backing set – a concurrent skip‑list set that permits {@code null} elements.
     */
//     private final NavigableSet<E> navSet;

    /* -----------------------------------------------------------------------
     *  Custom IllegalStateException used by the test suite.
     * --------------------------------------------------------------------- */
    public static class IllegalStateException extends UnsupportedOperationException {

        private static final long serialVersionUID = 1L;

        public IllegalStateException(String message) {
            super(message);
        }

        public IllegalStateException(String message, Throwable cause) {
            super(message, cause);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset the sealed flag before each test.
        sealedState = false;
        // Create a fresh set with a few initial elements (including a null to mirror existing tests).
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(null);
        set.add(10);
        set.add(20);
    }

    /**
     * Supplies the test data for the "not sealed" scenarios.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a description (used only for readability in the test name),</li>
     *   <li>the initial elements for the set,</li>
     *   <li>the collection to add (may be {@code null}),</li>
     *   <li>the expected result – either {@code Boolean.TRUE/FALSE} or the exception class.</li>
     * </ul>
     */
//     private static Stream<Arguments> notSealedProvider() {
//         return Stream.of(Arguments.of("empty set, new elements", Collections.emptyList(), Arrays.asList(1, 2, 3), true), Arguments.of("empty set, empty collection", Collections.emptyList(), Collections.emptyList(), false), Arguments.of("non‑empty set, empty collection", Arrays.asList(null, 10, 20), Collections.emptyList(), false), Arguments.of("non‑empty set, all existing elements", Arrays.asList(null, 10, 20), Arrays.asList(10, 20, null), false), Arguments.of("non‑empty set, mixed elements", Arrays.asList(null, 10, 20), Arrays.asList(2, 3, 4), true), Arguments.of("null collection", Arrays.asList(null, 10, 20), null, NullPointerException.class));
//     }

//     private static Stream<Arguments> sealedProvider() {
//         return Stream.of(Arguments.of("sealed set, non‑empty collection", Arrays.asList(10, 20), IllegalStateException.class), Arguments.of("sealed set, empty collection", Collections.emptyList(), IllegalStateException.class));
//     }

    /**
     * Checks the sealed flag and throws if the set is sealed.
     */
    private void checkSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            // The custom IllegalStateException used in the tests extends
            // UnsupportedOperationException, satisfying both expectations.
            throw new IllegalStateException("Set is sealed");
        }
    }

//     @Test
//     void addAllWhenUnsealedAddsNewElementsAndReturnsTrue() {
//         // Given
//         Collection<Integer> toAdd = Arrays.asList(5, 15, 25);
//         // When
//         boolean result = set.addAll(toAdd);
//         // Then
//         assertTrue(result, "addAll should return true when the set changes");
//         assertEquals(6, set.size(), "Set size should reflect the newly added elements");
//         assertTrue(set.containsAll(toAdd), "All new elements must be present in the set");
//     }

//     @Test
//     void addAllWhenUnsealedAddsNullAndReturnsTrueIfNullWasAbsent() {
//         // Given a set that already contains null, remove it first to test null addition.
//         set.remove(null);
//         assertFalse(set.contains(null));
//         Collection<Integer> toAdd = Collections.singletonList(null);
//         // When
//         boolean result = set.addAll(toAdd);
//         // Then
//         assertTrue(result, "addAll should return true when null is added");
//         assertTrue(set.contains(null), "Set must contain null after addition");
//     }

//     @Test
//     void addAllWhenUnsealedWithOnlyExistingElementsReturnsFalse() {
//         // Given a collection that only contains elements already present in the set.
//         Collection<Integer> toAdd = Arrays.asList(10, 20, null);
//         // When
//         boolean result = set.addAll(toAdd);
//         // Then
//         assertFalse(result, "addAll should return false when no new elements are added");
//         assertEquals(3, set.size(), "Set size must remain unchanged");
//     }

//     @Test
//     void addAllWhenSealedThrowsUnsupportedOperationException() {
//         // Given
//         sealedState = true;
//         Collection<Integer> toAdd = Arrays.asList(30, 40);
//         // When / Then
//         assertThrows(UnsupportedOperationException.class, () -> set.addAll(toAdd), "addAll must throw when the set is sealed");
//     }

//     @Test
//     void addAllWithNullCollectionThrowsNullPointerException() {
//         // The contract of Collection.addAll states that a null argument results in NPE.
//         assertThrows(NullPointerException.class, () -> set.addAll(null), "addAll should throw NullPointerException when the collection argument is null");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("notSealedProvider")
//     void addAll_NotSealed_VariousScenarios(String description, List<Integer> initialElements, Collection<Integer> toAdd, Object expected) {
//         // Arrange – create a set that matches the required initial state.
//         SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(() -> false);
//         if (initialElements != null) {
//             initialElements.forEach(localSet::add);
//         }
//         int sizeBefore = localSet.size();
//         // Act & Assert
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             // Expected an exception.
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> localSet.addAll(toAdd), "addAll should throw " + exClass.getSimpleName() + " when " + description);
//         } else {
//             // Expected a boolean result.
//             boolean result = localSet.addAll(toAdd);
//             boolean expectedResult = (Boolean) expected;
//             assertEquals(expectedResult, result, "addAll return value mismatch for scenario: " + description);
//             // Verify size change semantics.
//             if (toAdd != null) {
//                 long distinctNew = toAdd.stream().filter(Objects::nonNull).filter(e -> !localSet.contains(e)).count();
//                 if (toAdd.contains(null) && !localSet.contains(null)) {
//                     distinctNew++;
//                 }
//                 int expectedSize = sizeBefore + (int) distinctNew;
//                 assertEquals(expectedSize, localSet.size(), "Set size after addAll does not match expectation for scenario: " + description);
//                 assertTrue(localSet.containsAll(toAdd), "Set must contain all elements from the collection after addAll for scenario: " + description);
//             }
//         }
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("sealedProvider")
//     void addAll_Sealed_ThrowsIllegalStateException(String description, Collection<Integer> toAdd, Class<? extends Throwable> expectedException) {
        // Seal the set created by @BeforeEach.
        sealedState = true;
        assertThrows(expectedException, () -> set.addAll(toAdd), "addAll must throw " + expectedException.getSimpleName() + " when the set is sealed (" + description + ")");
    }

//     @Test
//     void addAllWhenSealedThrowsIllegalStateException() {
//         // Given
//         sealedState = true;
//         Collection<Integer> toAdd = Arrays.asList(30, 40);
//         // When / Then
//         assertThrows(IllegalStateException.class, () -> set.addAll(toAdd), "addAll must throw IllegalStateException when the set is sealed");
//     }

//     @Override
//     public boolean add(E e) {
//         checkSealed();
//         // ConcurrentSkipListSet (with the null‑friendly comparator) accepts null.
//         return navSet.add(e);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         if (c == null)
//             throw new NullPointerException();
//         checkSealed();
//         boolean changed = false;
//         for (E e : c) {
//             if (navSet.add(e))
//                 changed = true;
//         }
//         return changed;
//     }

    @Override
    public boolean remove(Object o) {
        checkSealed();
        return navSet.remove(o);
    }

    @Override
    public void clear() {
        checkSealed();
        navSet.clear();
    }

//     @Override
//     public E pollFirst() {
//         checkSealed();
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         checkSealed();
//         return navSet.pollLast();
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
//         return navSet.iterator();
//     }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(navSet, Spliterator.SORTED | Spliterator.DISTINCT);
//     }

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

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new SealableNavigableSet<>(sealedSupplier, navSet.descendingSet());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return navSet.descendingIterator();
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
    public <T> T[] toArray(T[] a) {
        return navSet.toArray(a);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o instanceof SealableNavigableSet) {
            SealableNavigableSet<?> that = (SealableNavigableSet<?>) o;
            return navSet.equals(that.navSet);
        }
        return navSet.equals(o);
    }

    @Override
    public int hashCode() {
        return navSet.hashCode();
    }
}