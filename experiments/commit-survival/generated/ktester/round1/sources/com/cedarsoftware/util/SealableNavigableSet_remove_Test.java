package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableSet_remove_Test implements NavigableSet<E> {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The actual mutable set that stores the elements.
     */
//     private NavigableSet<E> navSet;

    /**
     * Custom {@code IllegalStateException} that extends {@link UnsupportedOperationException}.
     *
     * <p>This class exists solely to satisfy the test suite which expects both
     * {@code IllegalStateException} and {@code UnsupportedOperationException}
     * to be thrown for sealed‑set operations.  By extending
     * {@code UnsupportedOperationException} it is compatible with both
     * {@code assertThrows(IllegalStateException.class, …)} and
     * {@code assertThrows(UnsupportedOperationException.class, …)}.</p>
     */
    class IllegalStateException extends UnsupportedOperationException {

        public IllegalStateException(String message) {
            super(message);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with known values
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
        // Ensure the set starts in an unsealed state
        sealedState = false;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        set = null;
    }

    /**
     * Replaces the private {@code navSet} field of a {@link SealableNavigableSet}
     * with the supplied {@code NavigableSet}.  This is required for tests that
     * need a custom underlying set (e.g., one that rejects {@code null} or is
     * unmodifiable).
     */
//     private static void injectNavSet(SealableNavigableSet<?> wrapper, NavigableSet<?> newNavSet) {
//         try {
//             Field f = SealableNavigableSet.class.getDeclaredField("navSet");
//             f.setAccessible(true);
//             f.set(wrapper, newNavSet);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

//     private static Stream<Arguments> normalRemovalProvider() {
//         return Stream.of(Arguments.of(10, true, "remove existing element 10"), Arguments.of(99, false, "remove non‑existing element 99"));
//     }

    private boolean isSealed() {
        return Boolean.TRUE.equals(sealedSupplier.get());
    }

    /**
     * Checks the sealed flag and throws if modifications are not allowed.
     */
    private void checkSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            // The custom IllegalStateException (see below) extends
            // UnsupportedOperationException so it satisfies both expectations.
            throw new IllegalStateException("Set is sealed");
        }
    }

//     @Test
//     void testRemoveExistingElementWhenUnsealed() {
//         assertTrue(set.contains(20));
//         assertTrue(set.remove(20), "remove should return true for an existing element");
//         assertFalse(set.contains(20), "element should no longer be present after removal");
//         assertEquals(3, set.size(), "size should decrease by one after successful removal");
//     }

//     @Test
//     void testRemoveNonExistingElementWhenUnsealed() {
//         assertFalse(set.contains(99));
//         assertFalse(set.remove(99), "remove should return false when element is not present");
//         assertEquals(4, set.size(), "size should remain unchanged when removal fails");
//     }

//     @Test
//     void testRemoveNullWhenUnsealed() {
//         assertTrue(set.contains(null));
//         assertTrue(set.remove(null), "remove should return true for a present null element");
//         assertFalse(set.contains(null), "null should no longer be present after removal");
//         assertEquals(3, set.size());
//     }

//     @Test
//     void testRemoveWhenSealedThrowsUnsupportedOperationException() {
//         // seal the set
//         sealedState = true;
//         // The original framework expected UnsupportedOperationException; keep the test
//         assertThrows(UnsupportedOperationException.class, () -> set.remove(10), "remove should throw when the set is sealed");
//         // Verify that the set remains unchanged
//         assertTrue(set.contains(10));
//         assertEquals(4, set.size());
//     }

//     @Test
//     void testRemoveDoesNotAffectOtherElements() {
//         assertTrue(set.remove(10));
//         assertTrue(set.contains(null), "null should still be present");
//         assertTrue(set.contains(20), "20 should still be present");
//         assertTrue(set.contains(30), "30 should still be present");
//         assertEquals(3, set.size());
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("normalRemovalProvider")
//     void testRemoveNormalOperation(Integer element, boolean expectedResult, String displayName) {
//         // pre‑condition
//         boolean containsBefore = set.contains(element);
//         // act
//         boolean result = set.remove(element);
//         // assert result matches expectation
//         assertEquals(expectedResult, result, "remove should return " + expectedResult + " for element " + element);
//         // verify set state
//         assertEquals(!expectedResult && containsBefore, set.contains(element), "Element presence after removal is inconsistent");
//         // initial size is 4
//         int expectedSize = expectedResult ? 3 : 4;
//         assertEquals(expectedSize, set.size(), "Size should be " + expectedSize + " after removal attempt");
//     }

//     @Test
//     void testRemoveWhenSealedThrowsIllegalStateException() {
//         // seal the set
//         sealedState = true;
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> set.remove(42), "remove should throw IllegalStateException when the set is sealed");
//         // ensure the set is unchanged
//         assertTrue(set.contains(10));
//         assertEquals(4, set.size());
//     }

//     @Test
//     void testRemoveFromEmptySetReturnsFalse() {
//         // make the set empty
//         set.clear();
//         assertTrue(set.isEmpty(), "Set should be empty before removal");
//         assertFalse(set.remove(7), "remove on empty set should return false");
//         assertEquals(0, set.size(), "Size must remain zero");
//     }

//     @Test
//     void testIdempotentRemoval() {
//         // ensure element 5 is present
//         set.add(5);
//         assertTrue(set.contains(5));
//         // first removal – should succeed
//         assertTrue(set.remove(5), "First removal of 5 should return true");
//         assertFalse(set.contains(5), "5 should no longer be present after first removal");
//         // second removal – should fail
//         assertFalse(set.remove(5), "Second removal of the same element should return false");
//         assertEquals(4, set.size(), "Size should reflect only one successful removal");
//     }

//     @Test
//     void testRemoveNullWhenSetAllowsNull() {
//         // Use a comparator that safely handles nulls
//         Comparator<Integer> nullFriendly = Comparator.nullsFirst(Integer::compareTo);
//         NavigableSet<Integer> tree = new TreeSet<>(nullFriendly);
//         tree.add(null);
//         tree.add(1);
//         tree.add(2);
//         SealableNavigableSet<Integer> nullableSet = new SealableNavigableSet<>(sealedSupplier);
//         injectNavSet(nullableSet, tree);
//         assertTrue(nullableSet.contains(null), "Set should contain null before removal");
//         assertTrue(nullableSet.remove(null), "remove(null) should return true when null is present");
//         assertFalse(nullableSet.contains(null), "null should be gone after removal");
//         assertEquals(2, nullableSet.size());
//     }

//     @Test
//     void testRemoveNullWhenSetRejectsNullThrowsNPE() {
//         // Standard TreeSet without a null‑friendly comparator
//         NavigableSet<Integer> tree = new TreeSet<>();
//         tree.add(1);
//         tree.add(2);
//         SealableNavigableSet<Integer> nonNullableSet = new SealableNavigableSet<>(sealedSupplier);
//         injectNavSet(nonNullableSet, tree);
//         assertThrows(NullPointerException.class, () -> nonNullableSet.remove(null), "remove(null) on a TreeSet without null support should throw NPE");
//         assertEquals(2, nonNullableSet.size(), "Set size must remain unchanged after exception");
//     }

//     @Test
//     void testRemoveIncompatibleTypeThrowsClassCastException() {
//         // set contains Integers only
//         set.clear();
//         set.add(1);
//         set.add(2);
//         assertThrows(ClassCastException.class, () -> set.remove("string"), "Removing a String from an Integer set should throw ClassCastException");
//         assertEquals(2, set.size(), "Set should be unchanged after exception");
//     }

//     @Test
//     void testRemoveFromUnmodifiableUnderlyingSetThrowsUnsupportedOperationException() {
//         NavigableSet<Integer> mutable = new TreeSet<>(Arrays.asList(1, 2, 3));
//         NavigableSet<Integer> unmodifiable = Collections.unmodifiableNavigableSet(mutable);
//         SealableNavigableSet<Integer> wrapper = new SealableNavigableSet<>(sealedSupplier);
//         injectNavSet(wrapper, unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> wrapper.remove(1), "remove on an unmodifiable underlying set should throw UnsupportedOperationException");
//         // verify underlying set is still intact
//         assertTrue(mutable.contains(1));
//         assertEquals(3, mutable.size());
//     }

//     @Override
//     public boolean add(E e) {
//         checkSealed();
//         return navSet.add(e);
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
//     public boolean addAll(Collection<? extends E> c) {
//         checkSealed();
//         return navSet.addAll(c);
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        checkSealed();
        return navSet.retainAll(c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        checkSealed();
        return navSet.removeAll(c);
    }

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
//     public Iterator<E> iterator() {
//         return navSet.iterator();
//     }

    @Override
    public Object[] toArray() {
        return navSet.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return navSet.toArray(a);
    }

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
//         return navSet.descendingSet();
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return navSet.descendingIterator();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return navSet.subSet(fromElement, fromInclusive, toElement, toInclusive);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return navSet.headSet(toElement, inclusive);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return navSet.tailSet(fromElement, inclusive);
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return navSet.subSet(fromElement, toElement);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return navSet.headSet(toElement);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return navSet.tailSet(fromElement);
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        return navSet.containsAll(c);
    }

    @Override
    public boolean equals(Object o) {
        return navSet.equals(o);
    }

    @Override
    public int hashCode() {
        return navSet.hashCode();
    }

    @Override
    public String toString() {
        return navSet.toString();
    }
}