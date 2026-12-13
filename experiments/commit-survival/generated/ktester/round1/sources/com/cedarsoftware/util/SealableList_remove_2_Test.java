package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableList_remove_2_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the list starts in an un‑sealed mutable state
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // Populate with a known sequence for the generic integer tests
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee a clean start for the next test
        list = null;
    }

    // ---------- Successful removal (first & last element) ----------
    private static Stream<Arguments> successfulRemovalProvider() {
        return Stream.of(Arguments.of(List.of("A", "B", "C"), 0, "A", List.of("B", "C")), Arguments.of(List.of("A", "B", "C"), 2, "C", List.of("A", "B")));
    }

    @Test
    void removeByIndex_normalRemoval_returnsElementAndShifts() {
        // given: list = [10, 20, 30]
        // remove element at index 1 (value 20)
        Integer removed = list.remove(1);
        // then
        assertEquals(Integer.valueOf(20), removed, "Removed element should be the one at the supplied index");
        assertEquals(2, list.size(), "Size should decrease by one after removal");
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));
        assertFalse(list.contains(20), "Removed element must no longer be present");
    }

    @Test
    void removeByIndex_whenSealed_throwsUnsupportedOperationException() {
        // given: seal the list
        sealedState = true;
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> list.remove(0), "Removing by index while sealed must throw UnsupportedOperationException");
    }

    @Test
    void removeByIndex_negativeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1), "Negative index should result in IndexOutOfBoundsException");
    }

    @Test
    void removeByIndex_indexEqualToSize_throwsIndexOutOfBoundsException() {
        // current size is 3, valid indices are 0‑2
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(3), "Index equal to size should be out of bounds");
    }

    @Test
    void removeByIndex_fromEmptyList_throwsIndexOutOfBoundsException() {
        // given: empty the list
        list.clear();
        assertTrue(list.isEmpty());
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0), "Removing from an empty list must throw IndexOutOfBoundsException");
    }

    @Test
    void removeByIndex_multipleRemovals_behaveCorrectly() {
        // first removal
        // removes 10
        Integer first = list.remove(0);
        assertEquals(Integer.valueOf(10), first);
        assertEquals(2, list.size());
        // second removal
        // after first removal, index 1 holds 30
        Integer second = list.remove(1);
        assertEquals(Integer.valueOf(30), second);
        assertEquals(1, list.size());
        // remaining element
        assertEquals(Integer.valueOf(20), list.get(0));
    }

    @ParameterizedTest(name = "[{index}] remove index {1} from {0}")
    @MethodSource("successfulRemovalProvider")
    void removeByIndex_successfulRemoval(List<String> initial, int index, String expectedRemoved, List<String> expectedRemaining) {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(initial), () -> false);
        String removed = sl.remove(index);
        assertEquals(expectedRemoved, removed, "Removed element should match expectation");
        assertEquals(expectedRemaining, sl, "List content after removal should match expectation");
    }

    // ---------- Invalid index: negative ----------
    @Test
    void removeByIndex_invalidNegativeIndex_throwsException() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(List.of("A", "B", "C")), () -> false);
        assertThrows(IndexOutOfBoundsException.class, () -> sl.remove(-1), "Negative index should throw IndexOutOfBoundsException");
    }

    // ---------- Invalid index: equal to size ----------
    @Test
    void removeByIndex_invalidIndexEqualSize_throwsException() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(List.of("A", "B", "C")), () -> false);
        assertThrows(IndexOutOfBoundsException.class, () -> sl.remove(3), "Index equal to size should throw IndexOutOfBoundsException");
    }

    // ---------- Removal from empty list ----------
    @Test
    void removeByIndex_fromEmptyList_throwsException() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(), () -> false);
        assertThrows(IndexOutOfBoundsException.class, () -> sl.remove(0), "Removing from an empty list must throw IndexOutOfBoundsException");
    }

    // ---------- Removal of the sole element ----------
    @Test
    void removeByIndex_soleElement_returnsElementAndEmptiesList() {
        SealableList<String> sl = new SealableList<>(new ArrayList<>(List.of("Z")), () -> false);
        String removed = sl.remove(0);
        assertEquals("Z", removed, "Removed element should be the sole element");
        assertTrue(sl.isEmpty(), "List should be empty after removing its only element");
    }

    // ---------- Removal after sealing ----------
    @Test
    void removeByIndex_whenSealed_throwsIllegalStateException() {
        // Seal the list via the supplier
        sealedState = true;
        // list is already initialised in @BeforeEach with [10,20,30]
        assertThrows(IllegalStateException.class, () -> list.remove(0), "Removing from a sealed list must throw IllegalStateException");
    }

    // ---------- Removal of middle element with duplicates ----------
    @Test
    void removeByIndex_duplicateMiddleElement() {
        List<String> initial = List.of("X", "Y", "X", "Z");
        SealableList<String> sl = new SealableList<>(new ArrayList<>(initial), () -> false);
        // second "X"
        String removed = sl.remove(2);
        assertEquals("X", removed, "Removed element should be the second 'X'");
        assertEquals(List.of("X", "Y", "Z"), sl, "Remaining list should have the duplicate removed");
    }

    // ---------- Large list stress test ----------
    @Test
    void removeByIndex_largeListStressIndex() {
        List<String> big = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            big.add("elem" + i);
        }
        SealableList<String> sl = new SealableList<>(big, () -> false);
        String removed = sl.remove(999);
        assertEquals("elem999", removed, "Removed element should be the last element");
        assertEquals(999, sl.size(), "Size should be reduced by one");
        assertFalse(sl.contains("elem999"), "Removed element must no longer be present");
    }

    // ---------- Underlying list does not support removal ----------
    @Test
    void removeByIndex_underlyingListUnmodifiable_throwsUnsupportedOperationException() {
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>(List.of("A", "B", "C")));
        SealableList<String> sl = new SealableList<>(unmodifiable, () -> false);
        assertThrows(UnsupportedOperationException.class, () -> sl.remove(0), "Attempting to remove from an unmodifiable underlying list should propagate UnsupportedOperationException");
    }
}
