package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_clear_Test {

    /**
     * Instance created for the default‑constructor tests
     */
    private ConcurrentList<Integer> defaultList;

    /**
     * Instance created for the constructor that wraps an existing list
     */
    private ConcurrentList<Integer> wrappedList;

    // the list that will be wrapped
    private List<Integer> backingList;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instances for every test method
        defaultList = new ConcurrentList<>();
        backingList = new ArrayList<>();
        wrappedList = new ConcurrentList<>(backingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        defaultList = null;
        wrappedList = null;
        backingList = null;
    }

    @Test
    void clearOnEmptyDefaultListDoesNotThrowAndLeavesListEmpty() {
        assertTrue(defaultList.isEmpty(), "List should start empty");
        assertDoesNotThrow(() -> defaultList.clear(), "clear() on an empty list should not throw");
        assertTrue(defaultList.isEmpty(), "List should remain empty after clear()");
        assertEquals(0, defaultList.size(), "Size must be 0 after clear()");
    }

    @Test
    void clearRemovesAllElementsFromDefaultList() {
        // Populate the list
        defaultList.add(1);
        defaultList.add(2);
        defaultList.add(3);
        assertEquals(3, defaultList.size(), "Pre‑condition: list should contain 3 elements");
        // Perform clear
        defaultList.clear();
        // Verify state
        assertTrue(defaultList.isEmpty(), "List must be empty after clear()");
        assertEquals(0, defaultList.size(), "Size must be 0 after clear()");
        assertFalse(defaultList.contains(1), "Element 1 must not be present after clear()");
        assertFalse(defaultList.contains(2), "Element 2 must not be present after clear()");
        assertFalse(defaultList.contains(3), "Element 3 must not be present after clear()");
    }

    @Test
    void clearOnWrappedListEmptiesBackingList() {
        // Fill the backing list before it is wrapped
        backingList.add(10);
        backingList.add(20);
        backingList.add(30);
        assertEquals(3, wrappedList.size(), "Wrapped list should reflect 3 elements initially");
        // Clear through the ConcurrentList wrapper
        wrappedList.clear();
        // Both the wrapper and the original backing list must be empty
        assertTrue(wrappedList.isEmpty(), "Wrapped ConcurrentList must be empty after clear()");
        assertEquals(0, wrappedList.size(), "Wrapped ConcurrentList size must be 0 after clear()");
        assertTrue(backingList.isEmpty(), "Underlying backing list must also be empty after clear()");
    }

    @Test
    void clearAfterConcurrentAddsLeavesListEmpty() throws InterruptedException {
        // Populate the list concurrently
        int threadCount = 5;
        int addsPerThread = 200;
        Thread[] workers = new Thread[threadCount];
        for (int t = 0; t < threadCount; t++) {
            workers[t] = new Thread(() -> {
                for (int i = 0; i < addsPerThread; i++) {
                    defaultList.add(i);
                }
            });
            workers[t].start();
        }
        // Wait for all threads to finish
        for (Thread w : workers) {
            w.join();
        }
        // Verify that something was added
        assertTrue(defaultList.size() > 0, "List should contain elements after concurrent adds");
        // Now clear
        defaultList.clear();
        // Verify final state
        assertTrue(defaultList.isEmpty(), "List must be empty after clear() following concurrent adds");
        assertEquals(0, defaultList.size(), "Size must be 0 after clear()");
    }

    @Test
    void clearAfterRetainAllLeavesListEmpty() {
        defaultList.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // Keep only 1 and 2
        defaultList.retainAll(Arrays.asList(1, 2));
        assertEquals(2, defaultList.size(), "Pre‑condition: retainAll should leave 2 elements");
        defaultList.clear();
        assertTrue(defaultList.isEmpty(), "List must be empty after clear() following retainAll");
        assertEquals(0, defaultList.size());
    }

    @Test
    void clearAfterRemoveAllLeavesListEmpty() {
        defaultList.addAll(Arrays.asList(10, 20, 30, 40));
        // Remove 20 and 30
        defaultList.removeAll(Arrays.asList(20, 30));
        assertEquals(2, defaultList.size(), "Pre‑condition: removeAll should leave 2 elements");
        defaultList.clear();
        assertTrue(defaultList.isEmpty(), "List must be empty after clear() following removeAll");
        assertEquals(0, defaultList.size());
    }

    @Test
    void clearDuringIterationInvalidatesIterator() {
        defaultList.addAll(Arrays.asList(7, 8, 9));
        Iterator<Integer> it = defaultList.iterator();
        assertTrue(it.hasNext(), "Iterator should have elements before clear");
        // clear while iterator is alive
        defaultList.clear();
        assertFalse(it.hasNext(), "Iterator must report no further elements after clear");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on exhausted iterator should throw NoSuchElementException");
    }

    @Test
    void clearHandlesNullElementsGracefully() {
        defaultList.add(null);
        defaultList.add(42);
        assertEquals(2, defaultList.size(), "Pre‑condition: list contains null and a value");
        defaultList.clear();
        assertTrue(defaultList.isEmpty(), "List must be empty after clear() with null elements");
        assertEquals(0, defaultList.size());
    }

    @Test
    void clearThenAddWorksAsFreshList() {
        defaultList.addAll(Arrays.asList(1, 2, 3));
        defaultList.clear();
        defaultList.add(99);
        assertEquals(1, defaultList.size(), "Size should be 1 after adding post‑clear");
        assertTrue(defaultList.contains(99), "List must contain the newly added element");
    }

    @Test
    void clearResultsInEmptyArrayFromToArray() {
        defaultList.addAll(Arrays.asList(5, 6));
        defaultList.clear();
        Object[] arr = defaultList.toArray();
        assertEquals(0, arr.length, "toArray() must return an empty array after clear");
    }

    @Test
    void clearDoesNotThrowWhenInvokedConcurrentlyByTwoThreads() throws InterruptedException {
        defaultList.addAll(Arrays.asList(1, 2, 3, 4, 5));
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        AtomicReference<Exception> exceptionRef = new AtomicReference<>();
        Runnable clearTask = () -> {
            try {
                // wait for both threads to be ready
                startLatch.await();
                defaultList.clear();
            } catch (Exception e) {
                exceptionRef.set(e);
            } finally {
                doneLatch.countDown();
            }
        };
        Thread t1 = new Thread(clearTask);
        Thread t2 = new Thread(clearTask);
        t1.start();
        t2.start();
        // Release both threads simultaneously
        startLatch.countDown();
        doneLatch.await();
        assertNull(exceptionRef.get(), "No exception should be thrown from concurrent clear calls");
        assertTrue(defaultList.isEmpty(), "List must be empty after concurrent clears");
        assertEquals(0, defaultList.size());
    }

    @Test
    void clearAfterListIsEmptyStillThrowsNoException() {
        // list is already empty
        assertDoesNotThrow(() -> defaultList.clear(), "Calling clear() on an already empty list must not throw");
    }

    @Test
    void clearPropagatesUnsupportedOperationExceptionFromUnderlyingList() {
        List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(1, 2)));
        ConcurrentList<Integer> list = new ConcurrentList<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, list::clear, "clear() should propagate UnsupportedOperationException from an unmodifiable backing list");
    }

    @Test
    void clearPropagatesNullPointerExceptionWhenUnderlyingListIsNull() throws Exception {
        // Create a normal instance then inject null into the private field via reflection
        ConcurrentList<Integer> list = new ConcurrentList<>();
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(list, null);
        assertThrows(NullPointerException.class, list::clear, "clear() should throw NullPointerException when the underlying list reference is null");
    }

    @Test
    void clearPropagatesRuntimeExceptionFromUnderlyingListClear() throws Exception {
        // Custom List whose clear() throws a RuntimeException
        List<Integer> explodingList = new ArrayList<Integer>() {

            @Override
            public void clear() {
                throw new RuntimeException("boom");
            }
        };
        ConcurrentList<Integer> list = new ConcurrentList<>(explodingList);
        RuntimeException ex = assertThrows(RuntimeException.class, list::clear, "clear() must propagate RuntimeException thrown by underlying list");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void clearAfterGetThrowsIndexOutOfBounds() {
        defaultList.addAll(Arrays.asList(11, 22));
        defaultList.clear();
        assertThrows(IndexOutOfBoundsException.class, () -> defaultList.get(0), "After clear(), get(0) must throw IndexOutOfBoundsException");
    }

    @Test
    void clearMakesListEqualToAnotherEmptyConcurrentList() {
        defaultList.addAll(Arrays.asList(100, 200));
        defaultList.clear();
        ConcurrentList<Integer> other = new ConcurrentList<>(new ArrayList<>());
        assertTrue(defaultList.equals(other), "Two empty ConcurrentLists must be equal");
    }

    @Test
    void clearResultsInHashCodeEqualToEmptyArrayList() {
        defaultList.addAll(Arrays.asList(1, 2, 3));
        defaultList.clear();
        int expectedHash = new ArrayList<>().hashCode();
        assertEquals(expectedHash, defaultList.hashCode(), "Hash code of an empty ConcurrentList must match that of an empty ArrayList");
    }
}
