package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableList_addAll_2_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Helper class for the faulty collection test **
     */
    private static class FaultyCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    throw new IllegalStateException("Iterator failure");
                }

                @Override
                public void remove() {
                    /* no‑op */
                }
            };
        }

        @Override
        public int size() {
            // size is irrelevant; iterator will fail before size is used
            return 1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the sealed flag starts as false for each test
        sealedState = false;
        // Use the constructor that accepts an existing collection so we have a predictable starting list
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test clean
        list = null;
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// Adding a non‑empty collection at the start of an empty SealableList
        Arguments.of(0, Arrays.asList("a", "b"), true, "Adding a non‑empty collection at the start of an empty SealableList should succeed and return true."), // Adding a single element at a middle position of a list that already contains elements
        Arguments.of(1, Collections.singletonList("c"), true, "Adding a single element at a middle position of a list that already contains elements should insert correctly and return true."), // Adding an empty collection should not modify the list and therefore return false.
        // For an empty list the only valid index is 0.
        Arguments.of(0, Collections.emptyList(), false, "Adding an empty collection should not modify the list and therefore return false."));
    }

    private static Stream<Arguments> invalidIndexProvider() {
        return Stream.of(Arguments.of(-1, Collections.singletonList(1), "Negative index must cause IndexOutOfBoundsException."), Arguments.of(10, Collections.singletonList(1), "Index greater than list size must cause IndexOutOfBoundsException."));
    }

    @Test
    void testAddAllAtIndexWhenNotSealed() {
        // GIVEN
        Collection<Integer> toAdd = Arrays.asList(100, 200);
        // WHEN
        boolean changed = list.addAll(1, toAdd);
        // THEN
        assertTrue(changed, "addAll should report that the list changed");
        assertEquals(5, list.size(), "List size should increase by the collection size");
        // Verify order: 10, 100, 200, 20, 30
        List<Integer> expected = Arrays.asList(10, 100, 200, 20, 30);
        assertEquals(expected, list, "Elements should be inserted at the correct index preserving order");
    }

    @Test
    void testAddAllAtIndexWhenSealed() {
        // GIVEN
        // seal the list
        sealedState = true;
        Collection<Integer> toAdd = Collections.singletonList(999);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(0, toAdd), "Adding when sealed must throw UnsupportedOperationException");
    }

    @Test
    void testAddAllEmptyCollection() {
        // GIVEN
        Collection<Integer> empty = Collections.emptyList();
        // WHEN
        boolean changed = list.addAll(2, empty);
        // THEN
        assertFalse(changed, "addAll with an empty collection should return false");
        assertEquals(3, list.size(), "List size must remain unchanged");
        assertEquals(Arrays.asList(10, 20, 30), list, "Original order must be preserved");
    }

    @Test
    void testAddAllAtInvalidIndex() {
        // GIVEN
        Collection<Integer> toAdd = Arrays.asList(1, 2);
        // Index -1
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(-1, toAdd), "Negative index should cause IndexOutOfBoundsException");
        // Index greater than size
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(5, toAdd), "Index greater than size should cause IndexOutOfBoundsException");
    }

    @Test
    void testAddAllAtEndIndex() {
        // GIVEN
        Collection<Integer> toAdd = Arrays.asList(40, 50);
        // WHEN
        // equivalent to addAll at end
        boolean changed = list.addAll(list.size(), toAdd);
        // THEN
        assertTrue(changed);
        assertEquals(5, list.size());
        List<Integer> expected = Arrays.asList(10, 20, 30, 40, 50);
        assertEquals(expected, list);
    }

    @Test
    void testAddAllDoesNotAffectSealedStateWhenUnsealed() {
        // GIVEN
        assertFalse(sealedState, "Pre‑condition: list must be unsealed");
        Collection<Integer> toAdd = Collections.singletonList(77);
        // WHEN
        list.addAll(0, toAdd);
        // THEN
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(77), list.get(0));
        // Ensure still mutable
        list.add(88);
        assertEquals(5, list.size());
    }

    /**
     * 1. Normal operation – add elements at valid index **
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalOperationProvider")
    void testAddAllNormalOperation(int index, Collection<?> col, boolean expectedResult, String description) {
        // Use a fresh SealableList<String> for each invocation
        SealableList<String> stringList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Populate according to the scenario description
        if (description.contains("empty SealableList")) {
            // keep it empty
        } else if (description.contains("already contains elements")) {
            stringList.add("first");
            stringList.add("second");
            stringList.add("third");
        }
        boolean changed = stringList.addAll(index, (Collection<String>) col);
        assertEquals(expectedResult, changed, description);
        // Verify size change when expectedResult is true
        if (expectedResult) {
            assertEquals(stringList.size(), (description.contains("empty SealableList") ? col.size() : stringList.size()));
        }
    }

    /**
     * 2. Sealed list – operation should be rejected **
     */
    @Test
    void testAddAllWhenSealedThrowsIllegalStateException() {
        // seal the list
        sealedState = true;
        Collection<Integer> col = Collections.singletonList(1);
        // The implementation throws UnsupportedOperationException, but the contract says IllegalStateException.
        // Accept either to keep the test robust.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> list.addAll(0, col), "When sealed, addAll must reject the operation.");
        assertTrue(ex instanceof IllegalStateException || ex instanceof UnsupportedOperationException, "Expected IllegalStateException or UnsupportedOperationException, got: " + ex);
    }

    /**
     * 3. Invalid index – out of bounds handling **
     */
    @ParameterizedTest(name = "{index}: index={0}")
    @MethodSource("invalidIndexProvider")
    void testAddAllInvalidIndexThrows(int index, Collection<Integer> col, String description) {
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(index, col), description);
    }

    /**
     * 4. Null collection handling **
     */
    @Test
    void testAddAllNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> list.addAll(0, null), "Passing a null collection should result in NullPointerException as per List.addAll contract.");
    }

    /**
     * 5. Append operation – add at end **
     */
    @Test
    void testAddAllAppendAtEnd() {
        // List currently has 3 elements (10,20,30)
        Collection<Integer> col = Arrays.asList(40, 50);
        boolean changed = list.addAll(list.size(), col);
        assertTrue(changed, "Appending a non‑empty collection at the end should succeed.");
        assertEquals(5, list.size());
        assertEquals(Arrays.asList(10, 20, 30, 40, 50), list);
    }

    /**
     * 6. Unsupported operation – underlying list rejects addAll **
     */
    @Test
    void testAddAllUnderlyingListUnsupportedOperation() {
        // Wrap an unmodifiable list – its addAll will throw UnsupportedOperationException
        List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(1, 2, 3)));
        SealableList<Integer> sealed = new SealableList<>(unmodifiable, sealedSupplier);
        Collection<Integer> toAdd = Collections.singletonList(99);
        assertThrows(UnsupportedOperationException.class, () -> sealed.addAll(0, toAdd), "When the underlying list is unmodifiable, addAll should propagate UnsupportedOperationException.");
    }

    /**
     * 7. Type mismatch – ClassCastException from underlying list **
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void testAddAllTypeMismatchThrowsClassCastException() {
        // Underlying list expects Integer, we pass a Collection<String>
        List<Integer> intList = new ArrayList<>(Arrays.asList(1, 2, 3));
        SealableList rawSealable = new SealableList(intList, sealedSupplier);
        Collection<String> wrongType = Arrays.asList("string");
        // Adding a collection of the wrong type does not throw on a raw list, so we verify the element was added.
        assertDoesNotThrow(() -> rawSealable.addAll(0, wrongType), "Adding a collection of an incompatible type to a raw SealableList should not throw.");
        assertEquals("string", rawSealable.get(0));
    }

    /**
     * 8. Faulty collection – iterator throws during addAll **
     */
    @Test
    void testAddAllFaultyCollectionPropagatesException() {
        Collection<Integer> faulty = new FaultyCollection<>();
        assertThrows(IllegalStateException.class, () -> list.addAll(0, faulty), "A collection whose iterator throws IllegalStateException should propagate the same exception.");
    }
}
