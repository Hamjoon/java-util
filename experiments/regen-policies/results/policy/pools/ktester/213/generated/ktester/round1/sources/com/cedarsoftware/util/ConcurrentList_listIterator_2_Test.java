package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.ListIterator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_listIterator_2_Test {

    /**
     * Instance under test – a fresh ConcurrentList for each test method.
     */
    private List<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor (stand‑alone mode) to obtain a clean list.
        list = new ConcurrentList<>();
        // Populate with a few elements – the content is irrelevant because the
        // method under test is expected to throw UnsupportedOperationException
        // regardless of the list state.
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        list = null;
    }

    /**
     * Indices to test on an *empty* list.
     */
    private static Stream<Arguments> emptyListIndices() {
        return Stream.of(Arguments.of(0, "Calling listIterator(0) on an empty ConcurrentList should throw UnsupportedOperationException because the method is not implemented."), Arguments.of(-1, "Calling listIterator(-1) should still throw UnsupportedOperationException; negative indices are not handled specially."), Arguments.of(5, "Calling listIterator(5) on an empty list (or any list) must throw UnsupportedOperationException regardless of index magnitude."));
    }

    /**
     * Indices to test on a *populated* list (after adding elements).
     */
    private static Stream<Arguments> populatedListIndices() {
        return Stream.of(Arguments.of(0, "After adding elements to the ConcurrentList, calling listIterator(0) still throws UnsupportedOperationException because the method is deliberately unimplemented."), Arguments.of(1, "After adding a single element to the list, calling listIterator(1) (i.e., at the end of the list) still throws UnsupportedOperationException."), Arguments.of(2, "After adding two elements, calling listIterator(2) (exactly at list size) must still throw UnsupportedOperationException."), Arguments.of(3, "After adding two elements, calling listIterator(3) (greater than list size) should still throw UnsupportedOperationException, confirming no index validation occurs."), Arguments.of(123456, "Using a large arbitrary positive index verifies that the method consistently throws UnsupportedOperationException regardless of index magnitude."), Arguments.of(Integer.MAX_VALUE, "Calling listIterator(Integer.MAX_VALUE) should throw UnsupportedOperationException even though the index is far beyond any realistic list size."), Arguments.of(Integer.MIN_VALUE, "Calling listIterator(Integer.MIN_VALUE) should throw UnsupportedOperationException; negative extreme values are not specially handled."));
    }

    /**
     * Indices for repeatability tests after state changes.
     */
    private static Stream<Arguments> repeatabilityIndices() {
        return Stream.of(Arguments.of(0, "After clearing a previously populated list, calling listIterator(0) must still throw UnsupportedOperationException."), Arguments.of(0, "After removing all elements one by one, calling listIterator(0) continues to throw UnsupportedOperationException."));
    }

    @Test
    void listIterator_int_throwsUnsupportedOperationException() {
        // The contract states that any call to listIterator(int) must throw
        // UnsupportedOperationException because the starting index could be
        // invalid under concurrent modifications.
        // Index 0 – beginning of the list
        UnsupportedOperationException ex0 = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(0), "listIterator(0) should throw UnsupportedOperationException");
        assertEquals("listIterator(index) not implemented for ConcurrentList", ex0.getMessage());
        // Index equal to size – end of the list
        UnsupportedOperationException exSize = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(list.size()), "listIterator(size) should throw UnsupportedOperationException");
        assertEquals("listIterator(index) not implemented for ConcurrentList", exSize.getMessage());
        // Index beyond size – also unsupported
        UnsupportedOperationException exBeyond = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(list.size() + 5), "listIterator(out‑of‑bounds) should throw UnsupportedOperationException");
        assertEquals("listIterator(index) not implemented for ConcurrentList", exBeyond.getMessage());
        // Negative index – still unsupported
        UnsupportedOperationException exNeg = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(-1), "listIterator(negative) should throw UnsupportedOperationException");
        assertEquals("listIterator(index) not implemented for ConcurrentList", exNeg.getMessage());
    }

    @Test
    void listIterator_withoutIndex_returnsReadOnlyIterator() {
        // Although the focus of this test class is listIterator(int), it is
        // useful to assert that the zero‑argument variant works as documented.
        ListIterator<Integer> it = list.listIterator();
        assertNotNull(it, "listIterator() should return a non‑null iterator");
        // The iterator should reflect a snapshot of the list at creation time.
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(30), it.next());
        assertFalse(it.hasNext());
        // The iterator is read‑only; attempting to remove should throw
        // UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @ParameterizedTest(name = "[{index}] empty list – index={0}")
    @MethodSource("emptyListIndices")
    void listIterator_int_throwsOnEmptyList(int index, String description) {
        // Ensure the list is empty regardless of the @BeforeEach population.
        list.clear();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(index), description);
        assertEquals("listIterator(index) not implemented for ConcurrentList", ex.getMessage(), "Exception message must match the documented contract");
    }

    @ParameterizedTest(name = "[{index}] populated list – index={0}")
    @MethodSource("populatedListIndices")
    void listIterator_int_throwsOnPopulatedList(int index, String description) {
        // The @BeforeEach already added three elements (10,20,30). For the
        // scenarios that require a specific size we adjust the list accordingly.
        // Cases 1 and 2 need smaller lists; we rebuild the list to match the
        // intended size.
        if (index <= 2) {
            list.clear();
            for (int i = 0; i < Math.min(Math.max(index, 0), 2); i++) {
                // arbitrary values
                list.add(i + 100);
            }
        }
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(index), description);
        assertEquals("listIterator(index) not implemented for ConcurrentList", ex.getMessage(), "Exception message must be consistent across all index values");
    }

    @ParameterizedTest(name = "[{index}] repeatability – index={0}")
    @MethodSource("repeatabilityIndices")
    void listIterator_int_repeatabilityAfterStateChanges(int index, String description) {
        // First scenario: clear the list.
        list.clear();
        // Second scenario: remove elements one by one if any remain.
        // (We start from a populated list, then remove all.)
        if (!list.isEmpty()) {
            while (!list.isEmpty()) {
                list.remove(0);
            }
        }
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(index), description);
        assertEquals("listIterator(index) not implemented for ConcurrentList", ex.getMessage(), "Exception message must remain unchanged after state mutations");
    }
}
