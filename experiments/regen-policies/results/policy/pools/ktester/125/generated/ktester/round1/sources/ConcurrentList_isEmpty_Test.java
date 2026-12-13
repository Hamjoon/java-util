package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_isEmpty_Test {

    /**
     * List created with the no‑arg constructor (stand‑alone mode).
     */
    private ConcurrentList<Integer> standaloneList;

    /**
     * List created by wrapping a mocked List (wrapper mode).
     */
    private ConcurrentList<Integer> wrapperList;

    /**
     * Mocked backing list used for wrapper‑mode tests.
     */
    @Mock
    private List<Integer> mockBackingList;

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone instance – starts empty.
        standaloneList = new ConcurrentList<>();
        // Wrapper instance – uses the mocked backing list.
        // The mock is injected by Mockito; it will be reset automatically between tests.
        wrapperList = new ConcurrentList<>(mockBackingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests isolated.
        reset(mockBackingList);
    }

    /**
     * The newly created stand‑alone list must be empty.
     */
    @Test
    void standaloneList_isInitiallyEmpty() {
        assertTrue(standaloneList.isEmpty(), "A freshly constructed ConcurrentList should report empty");
    }

    /**
     * Adding an element makes the stand‑alone list non‑empty.
     */
    @Test
    void standaloneList_isEmptyAfterAdd() {
        standaloneList.add(42);
        assertFalse(standaloneList.isEmpty(), "After adding an element the list should no longer be empty");
    }

    /**
     * When the wrapped list reports empty, ConcurrentList should also report empty.
     */
    @Test
    void wrapperList_delegatesIsEmpty_true() {
        when(mockBackingList.isEmpty()).thenReturn(true);
        assertTrue(wrapperList.isEmpty(), "ConcurrentList should return true when the backing list is empty");
        verify(mockBackingList, times(1)).isEmpty();
    }

    /**
     * When the wrapped list reports non‑empty, ConcurrentList should also report non‑empty.
     */
    @Test
    void wrapperList_delegatesIsEmpty_false() {
        when(mockBackingList.isEmpty()).thenReturn(false);
        assertFalse(wrapperList.isEmpty(), "ConcurrentList should return false when the backing list is not empty");
        verify(mockBackingList, times(1)).isEmpty();
    }

    /**
     * Exceptions from the backing list must propagate unchanged.
     */
    @Test
    void wrapperList_isEmpty_propagatesException() {
        RuntimeException boom = new RuntimeException("boom");
        when(mockBackingList.isEmpty()).thenThrow(boom);
        RuntimeException thrown = assertThrows(RuntimeException.class, wrapperList::isEmpty, "Exception from the backing list should be propagated");
        assertSame(boom, thrown, "The same exception instance should be re‑thrown");
        verify(mockBackingList, times(1)).isEmpty();
    }

    /**
     * A list that contains a single null element is still non‑empty.
     */
    @Test
    void standaloneList_isEmptyWithNullElement() {
        standaloneList.add(null);
        assertFalse(standaloneList.isEmpty(), "A list containing a null element must be reported as non‑empty");
    }

    /**
     * After adding several elements and calling clear(), the list must be empty again.
     */
    @Test
    void standaloneList_isEmptyAfterClear() {
        standaloneList.add(1);
        standaloneList.add(2);
        standaloneList.add(3);
        standaloneList.clear();
        assertTrue(standaloneList.isEmpty(), "After clear() the list should be empty");
    }

    /**
     * Adding an element and then removing it by index returns the list to the empty state.
     */
    @Test
    void standaloneList_isEmptyAfterAddAndRemoveSameElement() {
        standaloneList.add(99);
        standaloneList.remove(0);
        assertTrue(standaloneList.isEmpty(), "List should be empty after adding and then removing the same element");
    }

    /**
     * Exceptions from the backing list must propagate unchanged (generic RuntimeException).
     */
    @Test
    void wrapperList_isEmpty_propagatesRuntimeException() {
        RuntimeException boom = new RuntimeException("boom");
        when(mockBackingList.isEmpty()).thenThrow(boom);
        RuntimeException thrown = assertThrows(RuntimeException.class, wrapperList::isEmpty, "Exception from the backing list should be propagated");
        assertSame(boom, thrown, "The same exception instance should be re‑thrown");
        verify(mockBackingList, times(1)).isEmpty();
    }

    /**
     * Underlying list throws IllegalStateException – it must be propagated.
     */
    @Test
    void wrapperList_isEmpty_propagatesIllegalStateException() {
        IllegalStateException ise = new IllegalStateException("illegal state");
        when(mockBackingList.isEmpty()).thenThrow(ise);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, wrapperList::isEmpty, "IllegalStateException from backing list should be propagated");
        assertSame(ise, thrown, "The same IllegalStateException instance should be re‑thrown");
        verify(mockBackingList, times(1)).isEmpty();
    }

    /**
     * If the internal backing list reference is null, invoking isEmpty() should throw NPE.
     */
    @Test
    void wrapperList_withNullBackingList_throwsNullPointerException() {
        // Create a ConcurrentList that wraps a null list.
        ConcurrentList<Integer> listWithNullBacking = new ConcurrentList<>(null);
        NullPointerException npe = assertThrows(NullPointerException.class, listWithNullBacking::isEmpty, "Calling isEmpty() when internal list is null must throw NPE");
        assertNotNull(npe);
    }

    /**
     * Concurrent modification: one thread adds then removes the same element; final state empty.
     */
    @Test
    void concurrentModifications_addThenRemove_resultsInEmpty() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            // Thread 1: add then remove
            Callable<Void> adderRemover = () -> {
                standaloneList.add(10);
                // small pause to increase chance of overlap
                Thread.sleep(10);
                standaloneList.remove(Integer.valueOf(10));
                return null;
            };
            // Thread 2: no‑op (just wait)
            Callable<Void> waiter = () -> {
                Thread.sleep(30);
                return null;
            };
            Future<Void> f1 = executor.submit(adderRemover);
            Future<Void> f2 = executor.submit(waiter);
            f1.get();
            f2.get();
            assertTrue(standaloneList.isEmpty(), "After concurrent add‑then‑remove, the list should be empty");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Concurrent modification: two threads add distinct elements; final state non‑empty.
     */
    @Test
    void concurrentModifications_twoAdds_resultsInNonEmpty() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<Void> addFirst = () -> {
                standaloneList.add(1);
                return null;
            };
            Callable<Void> addSecond = () -> {
                standaloneList.add(2);
                return null;
            };
            Future<Void> f1 = executor.submit(addFirst);
            Future<Void> f2 = executor.submit(addSecond);
            f1.get();
            f2.get();
            assertFalse(standaloneList.isEmpty(), "After two concurrent adds, the list should contain elements");
            // Verify that both elements are present (order not guaranteed)
            assertTrue(standaloneList.contains(1) && standaloneList.contains(2), "Both added elements should be present in the list");
        } finally {
            executor.shutdownNow();
        }
    }
}