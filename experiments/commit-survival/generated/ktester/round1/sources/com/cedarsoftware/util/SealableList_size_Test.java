package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableList_size_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the list starts in an un‑sealed, known state
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Populate with a few elements to exercise size() in a non‑empty scenario
        list.add(1);
        list.add(2);
        list.add(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination
        list = null;
    }

    private static Stream<Arguments> basicSizeProvider() {
        return Stream.of(Arguments.of("Empty list → size 0", Collections.emptyList(), 0), Arguments.of("Three elements → size 3", Arrays.asList(1, 2, 3), 3), Arguments.of("Five elements (including duplicates) → size 5", Arrays.asList(1, 2, 2, 3, 3), 5), Arguments.of("Four elements with two nulls → size 4", Arrays.asList(null, 1, null, 2), 4));
    }

    @Test
    void sizeOnInitializedList() {
        assertEquals(3, list.size(), "Size should reflect the number of elements added in setUp");
    }

    @Test
    void sizeAfterAddingElements() {
        list.add(4);
        list.add(5);
        assertEquals(5, list.size(), "Size must increase as elements are added");
    }

    @Test
    void sizeAfterRemovingElements() {
        assertTrue(list.remove(Integer.valueOf(2)), "Pre‑condition: element 2 must be removable");
        assertEquals(2, list.size(), "Size must decrease after a successful removal");
    }

    @Test
    void sizeWhenListIsEmpty() {
        // Create a fresh empty list to verify size == 0
        SealableList<Integer> empty = new SealableList<>(new ArrayList<>(), sealedSupplier);
        assertEquals(0, empty.size(), "An empty SealableList should report size 0");
    }

    @Test
    void sizeRemainsAccurateWhenSealed() {
        // Size should still be readable even when the list is sealed
        sealedState = true;
        assertEquals(3, list.size(), "Size must be readable regardless of sealed state");
        // Adding while sealed must fail, but size must stay unchanged
        assertThrows(UnsupportedOperationException.class, () -> list.add(99));
        assertEquals(3, list.size(), "Size must stay the same after a failed add attempt while sealed");
    }

    @Test
    void sizeReflectsNestedSubListChanges() {
        // Sub‑list should share the underlying list; modifications affect size()
        var sub = list.subList(0, list.size());
        sub.add(4);
        assertEquals(4, list.size(), "Adding via a sub‑list must update the parent list's size");
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> sub.add(5), "When sealed, sub‑list modifications must be prohibited");
        sealedState = false;
        sub.add(5);
        assertEquals(5, list.size(), "After un‑sealing, sub‑list additions must be reflected in size()");
    }

    @Test
    @DisplayName("size() on an empty backing list returns 0")
    void sizeEmptyBackingList() {
        SealableList<Integer> empty = new SealableList<>(new ArrayList<>(), sealedSupplier);
        assertEquals(0, empty.size(), "When the wrapped list is empty, size() should return 0.");
    }

    @Test
    @DisplayName("size() on a list with three elements returns 3")
    void sizeThreeElements() {
        // list is already populated with three elements by @BeforeEach
        assertEquals(3, list.size(), "When the wrapped list contains three elements, size() should return 3.");
    }

    @Test
    @DisplayName("size() after adding five elements")
    void sizeAfterAddingFiveElements() {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(), sealedSupplier);
        for (int i = 0; i < 5; i++) {
            l.add(i);
        }
        assertEquals(5, l.size(), "After adding five elements to the wrapped list via add(T), size() should reflect the new count of 5.");
    }

    @Test
    @DisplayName("size() after removing two elements from a four‑element list")
    void sizeAfterRemovingTwoFromFour() {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(), sealedSupplier);
        l.add(10);
        l.add(20);
        l.add(30);
        l.add(40);
        l.remove(Integer.valueOf(10));
        l.remove(Integer.valueOf(20));
        assertEquals(2, l.size(), "After removing two elements from a list that originally had four elements, size() should return 2.");
    }

    @Test
    @DisplayName("size() counts null entries")
    void sizeCountsNullElements() {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(), sealedSupplier);
        l.add(null);
        l.add(1);
        l.add(null);
        l.add(2);
        assertEquals(4, l.size(), "A list that contains four entries, two of which are null, should still report size() as 4 because null values are counted as elements.");
    }

    @Test
    @DisplayName("size() after clear()")
    void sizeAfterClear() {
        list.clear();
        assertEquals(0, list.size(), "A list initially containing several elements is cleared via clear(); size() must return 0.");
    }

    @Test
    @DisplayName("size() after add(int, T) at index 1")
    void sizeAfterAddAtIndex() {
        // list currently has three elements from @BeforeEach
        list.add(1, 99);
        assertEquals(4, list.size(), "Starting with a list of three elements, add(T) at index 1 inserts a new element; size() should become 4.");
    }

    @Test
    @DisplayName("size() after addAll(Collection) of five elements")
    void sizeAfterAddAll() {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(), sealedSupplier);
        l.add(1);
        l.add(2);
        List<Integer> toAdd = Arrays.asList(3, 4, 5, 6, 7);
        l.addAll(toAdd);
        assertEquals(7, l.size(), "A list with two elements receives addAll of a collection containing five elements; size() must be 7.");
    }

    @Test
    @DisplayName("size() after removeAll matching collection")
    void sizeAfterRemoveAll() {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(), sealedSupplier);
        l.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> toRemove = Arrays.asList(2, 4, 5);
        l.removeAll(toRemove);
        assertEquals(2, l.size(), "A list of five elements removes all elements that are present in a collection of three matching items; remaining size is 2.");
    }

    @Test
    @DisplayName("size() after retainAll collection")
    void sizeAfterRetainAll() {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(), sealedSupplier);
        l.addAll(Arrays.asList(10, 20, 30, 40, 50, 60));
        Collection<Integer> toRetain = Arrays.asList(20, 40, 60);
        l.retainAll(toRetain);
        assertEquals(3, l.size(), "A list of six elements retains only the three elements that exist in the supplied collection; size() becomes 3.");
    }

    @Test
    @DisplayName("size() after subList removal and addition")
    void sizeAfterSubListModification() {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // size 5
        l.addAll(Arrays.asList(0, 1, 2, 3, 4));
        // view of elements [1,2,3]
        List<Integer> sub = l.subList(1, 4);
        // remove element '2' via subList
        sub.remove(Integer.valueOf(2));
        assertEquals(4, l.size(), "Parent size should be 4 after removing one element via subList.");
        // add via subList
        sub.add(99);
        assertEquals(5, l.size(), "Parent size should be 5 after adding an element via subList.");
    }

    @Test
    @DisplayName("size() after set operation does not change")
    void sizeAfterSetNoChange() {
        // list already has three elements
        Integer previous = list.set(0, 42);
        assertNotNull(previous);
        assertEquals(3, list.size(), "A list of three elements replaces the element at index 0 with a new value using set(); size() must remain 3.");
    }

    @Test
    @DisplayName("size() after iterator.remove()")
    void sizeAfterIteratorRemove() {
        Iterator<Integer> it = list.iterator();
        // points to first element
        it.next();
        it.remove();
        assertEquals(2, list.size(), "A list of three elements obtains an iterator, calls next() once and then remove(); size() should be reduced to 2.");
    }

    @Test
    @DisplayName("size() after constructing with a pre‑filled backing list")
    void sizeAfterConstructionWithPrefilledList() {
        List<Integer> backing = new ArrayList<>(Arrays.asList(5, 6, 7, 8, 9, 10));
        SealableList<Integer> prefilled = new SealableList<>(backing, sealedSupplier);
        assertEquals(6, prefilled.size(), "SealableList is instantiated with an existing ArrayList containing six elements; size() must report 6 immediately.");
    }

    @Test
    @DisplayName("size() counts duplicate insertions")
    void sizeAfterAddingDuplicates() {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(), sealedSupplier);
        l.add(1);
        l.add(2);
        l.add(2);
        l.add(3);
        l.add(3);
        assertEquals(5, l.size(), "A list initially empty receives five add(T) calls, three of which are duplicates; size() counts each insertion, so the result is 5.");
    }

    @Test
    @DisplayName("size() throws NullPointerException when backing list is null")
    void sizeWhenBackingListIsNull() {
        SealableList<Integer> nullBacked = new SealableList<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, nullBacked::size, "Construct SealableList with a null backing list; invoking size() should throw NullPointerException because the internal list reference is null.");
    }

    @Test
    @DisplayName("size() propagates exception thrown by underlying list")
    void sizePropagatesExceptionFromBackingList() {
        // Custom List implementation that throws on size()
        List<Integer> badList = new AbstractList<Integer>() {

            @Override
            public Integer get(int index) {
                return null;
            }

            @Override
            public int size() {
                throw new IllegalStateException("size broken");
            }
        };
        SealableList<Integer> wrapper = new SealableList<>(badList, sealedSupplier);
        IllegalStateException ex = assertThrows(IllegalStateException.class, wrapper::size, "SealableList.size() must propagate IllegalStateException from the backing list.");
        assertEquals("size broken", ex.getMessage());
    }

    /**
     * Demonstrates a compact parameterized approach for the simple
     * size expectations defined in the JSON matrix.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicSizeProvider")
    @DisplayName("Parameterized basic size scenarios")
    void parameterizedBasicSize(String description, List<Integer> initial, int expectedSize) {
        SealableList<Integer> l = new SealableList<>(new ArrayList<>(initial), sealedSupplier);
        assertEquals(expectedSize, l.size(), description);
    }
}