package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_retainAll_Test {

    /**
     * The list under test – created in wrapper mode so we can also inspect the backing list directly.
     */
    private ConcurrentList<Integer> concurrentList;

    /**
     * Backing list used to verify that the wrapper really delegates to the underlying collection.
     */
    private List<Integer> backingList;

    /**
     * TreeSet that throws NPE when {@code contains(null)} is invoked.
     */
    private static class NullRejectingTreeSet<E> extends TreeSet<E> {

        NullRejectingTreeSet(Collection<? extends E> c) {
            super(c);
        }

        @Override
        public boolean contains(Object o) {
            if (o == null) {
                throw new NullPointerException("null not allowed");
            }
            return super.contains(o);
        }
    }

    /**
     * Collection that throws a RuntimeException from {@code contains}.
     */
    private static class RuntimeExceptionThrowingCollection<E> implements Collection<E> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            throw new RuntimeException("boom");
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * Collection that throws an IllegalArgumentException from {@code contains}.
     */
    private static class IllegalArgumentExceptionThrowingCollection<E> implements Collection<E> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            throw new IllegalArgumentException("illegal arg");
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default backing list – individual tests may replace it with a different one.
        backingList = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        concurrentList = new ConcurrentList<>(backingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test class tidy.
        concurrentList = null;
        backingList = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// case 1 – list ["a","b","c"], retain ["a","b"] → true, list becomes ["a","b"]
        Arguments.of(new ArrayList<>(Arrays.asList("a", "b", "c")), Arrays.asList("a", "b"), true, Arrays.asList("a", "b")), // case 2 – list ["a","b","c"], retain same collection → false, unchanged
        Arguments.of(new ArrayList<>(Arrays.asList("a", "b", "c")), Arrays.asList("a", "b", "c"), false, Arrays.asList("a", "b", "c")), // case 3 – list [1,2,3], retain empty → true, becomes empty
        Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3)), Collections.emptyList(), true, Collections.emptyList()), // case 4 – list already empty, retain empty → false, stays empty
        Arguments.of(new ArrayList<>(), Collections.emptyList(), false, Collections.emptyList()), // case 5 – list [null,"x"], retain [null] → true, becomes [null]
        Arguments.of(new ArrayList<>(Arrays.asList(null, "x")), Collections.singletonList(null), true, Collections.singletonList(null)), // case 6 – list [null], retain [null] → false, unchanged
        Arguments.of(new ArrayList<>(Collections.singletonList(null)), Collections.singletonList(null), false, Collections.singletonList(null)), // case 7 – list ["a","b"], retain ["z"] → true, becomes []
        Arguments.of(new ArrayList<>(Arrays.asList("a", "b")), Collections.singletonList("z"), true, Collections.emptyList()), // case 8 – list ["a","b"], retain ["a","a","b"] → false, unchanged
        Arguments.of(new ArrayList<>(Arrays.asList("a", "b")), Arrays.asList("a", "a", "b"), false, Arrays.asList("a", "b")));
    }

    @Test
    void retainAll_RemovesElementsNotInCollection_ReturnsTrue() {
        // GIVEN a list containing [1,2,3,4,5] and a collection that keeps only 2 and 4
        Collection<Integer> toKeep = Arrays.asList(2, 4);
        // WHEN retainAll is invoked
        boolean changed = concurrentList.retainAll(toKeep);
        // THEN the method reports a change and the list now contains only the kept elements
        assertTrue(changed, "retainAll should return true when the list is modified");
        assertEquals(Arrays.asList(2, 4), new ArrayList<>(concurrentList), "List should contain only the elements that were retained");
        // also verify that the backing list reflects the same state
        assertEquals(Arrays.asList(2, 4), backingList, "Backing list should be updated to the retained elements");
    }

    @Test
    void retainAll_NoChange_ReturnsFalse() {
        // GIVEN a collection that already matches the list contents
        Collection<Integer> same = Arrays.asList(1, 2, 3, 4, 5);
        // WHEN retainAll is called
        boolean changed = concurrentList.retainAll(same);
        // THEN no modification is reported and the list remains unchanged
        assertFalse(changed, "retainAll should return false when the list is not modified");
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), new ArrayList<>(concurrentList), "List contents should remain unchanged");
    }

    @Test
    void retainAll_EmptyCollection_ClearsList_ReturnsTrue() {
        // GIVEN an empty collection
        Collection<Integer> empty = Collections.emptyList();
        // WHEN retainAll is invoked
        boolean changed = concurrentList.retainAll(empty);
        // THEN the list becomes empty and the method reports a change
        assertTrue(changed, "retainAll should return true when the list is cleared");
        assertTrue(concurrentList.isEmpty(), "List should be empty after retaining an empty collection");
        assertTrue(backingList.isEmpty(), "Backing list should also be empty");
    }

    @Test
    void retainAll_NullCollection_ThrowsNullPointerException() {
        // GIVEN a null argument
        Collection<Integer> nullColl = null;
        // WHEN retainAll is called, THEN a NPE is thrown (behaviour mirrors ArrayList.retainAll)
        assertThrows(NullPointerException.class, () -> concurrentList.retainAll(nullColl), "retainAll should throw NullPointerException when passed a null collection");
    }

    @Test
    void retainAll_WithDuplicatesInArgument_IgnoresDuplicates() {
        // GIVEN a collection containing duplicates of elements that should be kept
        Collection<Integer> dup = Arrays.asList(2, 2, 4, 4);
        // WHEN retainAll is invoked
        boolean changed = concurrentList.retainAll(dup);
        // THEN the result is the same as retaining a set of those elements
        assertTrue(changed, "retainAll should return true when elements are removed");
        assertEquals(Arrays.asList(2, 4), new ArrayList<>(concurrentList), "List should contain each retained element only once, regardless of duplicates in the argument");
    }

//     @ParameterizedTest(name = "[{index}] retainAll on {0} with {1} → changed={2}")
//     @MethodSource("basicFunctionalityProvider")
//     void retainAll_BasicFunctionality_Tests(List<Object> initial, Collection<?> toRetain, boolean expectedChanged, List<Object> expectedResult) {
//         // Re‑initialise the wrapper with the test‑specific backing list
//         backingList = new ArrayList<>(initial);
//         concurrentList = new ConcurrentList<>(backingList);
//         boolean changed = concurrentList.retainAll(toRetain);
//         assertEquals(expectedChanged, changed, "Unexpected change flag");
//         assertEquals(expectedResult, new ArrayList<>(concurrentList), "List content mismatch");
//         assertEquals(expectedResult, backingList, "Backing list content mismatch");
//     }

//     @Test
//     void retainAll_WithDuplicatesInList_KeepsAllDuplicates() {
//         // List ["x","x","y"], retain ["x"] → true, result ["x","x"]
//         backingList = new ArrayList<>(Arrays.asList("x", "x", "y"));
//         concurrentList = new ConcurrentList<>(backingList);
//         boolean changed = concurrentList.retainAll(Collections.singleton("x"));
//         assertTrue(changed, "List should change when non‑matching elements are removed");
//         assertEquals(Arrays.asList("x", "x"), new ArrayList<>(concurrentList));
//     }

//     @Test
//     void retainAll_ListWithDuplicates_NoChange() {
//         // List ["x","x","y"], retain ["x","y"] → false, unchanged
//         backingList = new ArrayList<>(Arrays.asList("x", "x", "y"));
//         concurrentList = new ConcurrentList<>(backingList);
//         boolean changed = concurrentList.retainAll(Arrays.asList("x", "y"));
//         assertFalse(changed, "No elements should be removed");
//         assertEquals(Arrays.asList("x", "x", "y"), new ArrayList<>(concurrentList));
//     }

//     @Test
//     void retainAll_CollectionContainingNullAndOtherElements() {
//         // List [null,"a","b"], retain [null,"c"] → true, result [null]
//         backingList = new ArrayList<>(Arrays.asList(null, "a", "b"));
//         concurrentList = new ConcurrentList<>(backingList);
//         boolean changed = concurrentList.retainAll(Arrays.asList(null, "c"));
//         assertTrue(changed);
//         assertEquals(Collections.singletonList(null), new ArrayList<>(concurrentList));
//     }

//     @Test
//     void retainAll_RemovesNullWhenNotInCollection() {
//         // List ["a",null], retain ["a"] → true, result ["a"]
//         backingList = new ArrayList<>(Arrays.asList("a", null));
//         concurrentList = new ConcurrentList<>(backingList);
//         boolean changed = concurrentList.retainAll(Collections.singleton("a"));
//         assertTrue(changed);
//         assertEquals(Collections.singletonList("a"), new ArrayList<>(concurrentList));
//     }

    @Test
    void retainAll_SelfReference_NoChange() {
        // Passing the list itself as the collection should not modify anything.
        boolean changed = concurrentList.retainAll(concurrentList);
        assertFalse(changed, "Self‑reference should result in no modification");
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), new ArrayList<>(concurrentList));
    }

    @Test
    void retainAll_HashSetArgument_ValidatesDifferentCollectionTypes() {
        // List [1,2,3], retain HashSet{2,3} → true, result [2,3]
        backingList = new ArrayList<>(Arrays.asList(1, 2, 3));
        concurrentList = new ConcurrentList<>(backingList);
        Set<Integer> set = new HashSet<>(Arrays.asList(2, 3));
        boolean changed = concurrentList.retainAll(set);
        assertTrue(changed);
        assertEquals(Arrays.asList(2, 3), new ArrayList<>(concurrentList));
    }

//     @Test
//     void retainAll_UnmodifiableSetArgument() {
//         // List ["alpha","beta"], retain unmodifiable set {"alpha"} → true, result ["alpha"]
//         backingList = new ArrayList<>(Arrays.asList("alpha", "beta"));
//         concurrentList = new ConcurrentList<>(backingList);
//         Set<String> unmod = Collections.unmodifiableSet(new HashSet<>(Collections.singleton("alpha")));
//         boolean changed = concurrentList.retainAll(unmod);
//         assertTrue(changed);
//         assertEquals(Collections.singletonList("alpha"), new ArrayList<>(concurrentList));
//     }

//     @Test
//     void retainAll_CollectionLargerThanListButAllElementsPresent_NoChange() {
//         // List ["a"], retain ["a","b","c"] → false, unchanged
//         backingList = new ArrayList<>(Collections.singletonList("a"));
//         concurrentList = new ConcurrentList<>(backingList);
//         Collection<String> larger = Arrays.asList("a", "b", "c");
//         boolean changed = concurrentList.retainAll(larger);
//         assertFalse(changed);
//         assertEquals(Collections.singletonList("a"), new ArrayList<>(concurrentList));
//     }

//     @Test
//     void retainAll_TreeSetRejectsNull_ThrowsNullPointerException() {
//         // List [null,"x"], retain a custom TreeSet that throws NPE on null contains
//         backingList = new ArrayList<>(Arrays.asList(null, "x"));
//         concurrentList = new ConcurrentList<>(backingList);
//         Collection<Object> rejectingSet = new NullRejectingTreeSet<>(Arrays.asList("x"));
//         assertThrows(NullPointerException.class, () -> concurrentList.retainAll(rejectingSet), "TreeSet that rejects null should cause NPE");
//     }

//     @Test
//     void retainAll_UnmodifiableBackingList_ThrowsUnsupportedOperationException() {
//         // Wrap an unmodifiable list; retainAll should propagate the UOE from the delegate.
//         List<String> unmod = Collections.unmodifiableList(Arrays.asList("a", "b"));
//         concurrentList = new ConcurrentList<>(unmod);
//         Collection<String> toRetain = Collections.singleton("a");
//         assertThrows(UnsupportedOperationException.class, () -> concurrentList.retainAll(toRetain), "Underlying unmodifiable list should cause UOE");
//     }

    @Test
    void retainAll_ClassCastExceptionWhenTypesMismatch() {
        // List<Integer>, retain collection of Strings → ClassCastException from contains()
        backingList = new ArrayList<>(Arrays.asList(1, 2, 3));
        concurrentList = new ConcurrentList<>(backingList);
        Collection<String> wrongType = Arrays.asList("a", "b");
        assertThrows(ClassCastException.class, () -> concurrentList.retainAll(wrongType), "Mismatched element types should result in ClassCastException");
    }

    @Test
    void retainAll_CollectionThrowsRuntimeException_Propagates() {
        // Custom collection whose contains() always throws RuntimeException
        backingList = new ArrayList<>(Arrays.asList(1, 2, 3));
        concurrentList = new ConcurrentList<>(backingList);
        Collection<Integer> badColl = new RuntimeExceptionThrowingCollection<>();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> concurrentList.retainAll(badColl), "RuntimeException from collection should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void retainAll_CollectionThrowsIllegalArgumentException_Propagates() {
        // Custom collection whose contains() always throws IllegalArgumentException
        backingList = new ArrayList<>(Arrays.asList(1, 2, 3));
        concurrentList = new ConcurrentList<>(backingList);
        Collection<Integer> badColl = new IllegalArgumentExceptionThrowingCollection<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> concurrentList.retainAll(badColl), "IllegalArgumentException from collection should propagate");
        assertEquals("illegal arg", ex.getMessage());
    }
}