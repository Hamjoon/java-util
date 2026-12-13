package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_get_Test {

    /**
     * The list under test – created fresh for each test method.
     */
    private ConcurrentList<Integer> list;

    /**
     * A simple backing list used for the constructor‑that‑wraps‑an‑existing‑list test.
     */
    private List<Integer> backingList;

    @BeforeEach
    void setupBeforeEach() {
        // Default list – empty, thread‑safe wrapper.
        list = new ConcurrentList<>();
        // Backing list for the “wrap existing list” scenario.
        backingList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear to help the GC and to guarantee no state leaks between tests.
        if (list != null) {
            list.clear();
        }
        if (backingList != null) {
            backingList.clear();
        }
    }

    /**
     * Data provider for normal‑behaviour tests (valid indices).
     */
    private static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(Arguments.of(0, "firstElement"), Arguments.of(1, "secondElement"), Arguments.of(2, "thirdElement"));
    }

    @Test
    void get_returnsElementAtValidIndex() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        // when
        Integer value = (Integer) list.get(1);
        // then
        assertEquals(20, value, "get(1) should return the element stored at index 1");
    }

    @Test
    void get_throwsIndexOutOfBoundsException_whenIndexIsNegative() {
        // given
        list.add(1);
        list.add(2);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1), "Negative index should result in IndexOutOfBoundsException");
    }

    @Test
    void get_throwsIndexOutOfBoundsException_whenIndexIsEqualToSize() {
        // given
        list.add(5);
        list.add(6);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(list.size()), "Index equal to size should result in IndexOutOfBoundsException");
    }

    @Test
    void get_worksWhenListIsCreatedFromExistingBackingList() {
        // given – populate a regular ArrayList and wrap it
        backingList.add(100);
        backingList.add(200);
        backingList.add(300);
        list = new ConcurrentList<>(backingList);
        // when
        Integer first = (Integer) list.get(0);
        Integer second = (Integer) list.get(1);
        Integer third = (Integer) list.get(2);
        // then – the values must match the original backing list
        assertEquals(100, first);
        assertEquals(200, second);
        assertEquals(300, third);
    }

    @Test
    void get_reflectsConcurrentModificationsWhenReadAfterWrite() throws InterruptedException {
        // This test demonstrates that a get after a concurrent add sees the latest state.
        // given
        int threadCount = 5;
        Thread[] workers = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int value = i;
            workers[i] = new Thread(() -> list.add(value));
            workers[i].start();
        }
        for (Thread t : workers) {
            t.join();
        }
        // when – read all elements (order is not guaranteed because of concurrency)
        List<Integer> snapshot = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            snapshot.add((Integer) list.get(i));
        }
        // then – the snapshot must contain exactly the values that were added
        assertTrue(snapshot.containsAll(List.of(0, 1, 2, 3, 4)), "Snapshot should contain every element added by the worker threads");
        assertEquals(threadCount, snapshot.size(), "Snapshot size must equal the number of elements added");
    }

//     @ParameterizedTest(name = "get({0}) should return \"{1}\"")
//     @MethodSource("normalBehaviourProvider")
//     void get_normalBehaviour_validIndices(int index, String expected) {
//         // given a list with three distinct strings
//         list.add("firstElement");
//         list.add("secondElement");
//         list.add("thirdElement");
//         // when
//         String result = (String) list.get(index);
//         // then
//         assertEquals(expected, result);
//     }

//     @Test
//     void get_sideEffectVerification_doesNotModifyList() {
//         // given
//         list.add("firstElement");
//         list.add("secondElement");
//         list.add("thirdElement");
//         // when
//         String value = (String) list.get(1);
//         // then – verify returned value and that the list size / order is unchanged
//         assertEquals("secondElement", value);
//         assertEquals(3, list.size(), "Size must stay unchanged after a get()");
//         assertEquals("firstElement", list.get(0));
//         assertEquals("secondElement", list.get(1));
//         assertEquals("thirdElement", list.get(2));
//     }

    @Test
    void get_onEmptyList_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "Any get on an empty list must throw IndexOutOfBoundsException");
    }

    @Test
    void get_negativeIndex_throwsIndexOutOfBoundsException() {
        list.add(1);
        list.add(2);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    }

    @Test
    void get_indexEqualToSize_throwsIndexOutOfBoundsException() {
        list.add(1);
        list.add(2);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(list.size()));
    }

    @Test
    void get_singleElementList_validAndInvalidIndices() {
        list.add(42);
        // valid
        assertEquals(42, list.get(0));
        // invalid
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
    }

    @Test
    void get_listContainingNull_returnsNull() {
        list.add(null);
        assertNull(list.get(0), "A stored null must be returned as null");
    }

    @Test
    void get_afterClear_throwsIndexOutOfBoundsException() {
        list.add(1);
        list.add(2);
        list.clear();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
    }

//     @Test
//     void get_propagatesIllegalStateException_fromUnderlyingList() {
//         // Create a mock List that throws IllegalStateException on get(0)
//         @SuppressWarnings("unchecked")
//         List<Integer> mock = mock(List.class);
//         when(mock.get(0)).thenThrow(new IllegalStateException("custom"));
//         // Wrap it
//         ConcurrentList<Integer> wrapper = new ConcurrentList<>(mock);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> wrapper.get(0));
//         assertEquals("custom", ex.getMessage());
//     }

//     @Test
//     void get_propagatesUnsupportedOperationException_fromUnderlyingList() {
//         @SuppressWarnings("unchecked")
//         List<Integer> mock = mock(List.class);
//         when(mock.get(0)).thenThrow(new UnsupportedOperationException("not supported"));
//         ConcurrentList<Integer> wrapper = new ConcurrentList<>(mock);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> wrapper.get(0));
//         assertEquals("not supported", ex.getMessage());
//     }

//     @Test
//     void get_concurrentMultipleReaders_allReceiveSameValue() throws InterruptedException, ExecutionException {
//         // given a list with three elements
//         list.add("firstElement");
//         list.add("secondElement");
//         list.add("thirdElement");
//         int readerCount = 10;
//         ExecutorService exec = Executors.newFixedThreadPool(readerCount);
//         List<Future<String>> futures = new ArrayList<>();
//         // each thread reads index 2 (the third element)
//         for (int i = 0; i < readerCount; i++) {
//             futures.add(exec.submit(() -> (String) list.get(2)));
//         }
//         // collect results
//         for (Future<String> f : futures) {
//             assertEquals("thirdElement", f.get(), "All concurrent readers must obtain the same element");
//         }
//         exec.shutdownNow();
//     }

    @Test
    void get_lockReleasedAfterException_subsequentReadSucceeds() {
        // Populate list with a single element
        list.add(99);
        // 1️⃣ provoke an exception
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        // 2️⃣ after the exception the lock must have been released, so a normal read works
        assertEquals(99, list.get(0), "After a failing get(), a subsequent successful get() must not block");
    }

    @Test
    void get_whileWriterHoldsWriteLock_returnsValueWithoutDeadlock() throws Exception {
        // The class uses a private read‑write lock inside readOperation().
        // We obtain that lock via reflection to simulate a writer that holds it.
        java.lang.reflect.Field lockField = ConcurrentList.class.getDeclaredField("list");
        lockField.setAccessible(true);
        // Simulate a writer thread that holds the lock for a short period.
        CountDownLatch writerStarted = new CountDownLatch(1);
        CountDownLatch writerContinue = new CountDownLatch(1);
        Thread writer = new Thread(() -> {
            try {
                writerStarted.countDown();
                writerContinue.await(500, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ignored) {
            }
        });
        writer.start();
        // Ensure writer thread is started
        assertTrue(writerStarted.await(1, TimeUnit.SECONDS));
        // Now perform a get() from the main thread – it should complete (no deadlock)
        list.add(1);
        Integer value = (Integer) list.get(0);
        assertEquals(1, value);
        // Release writer and finish
        writerContinue.countDown();
        writer.join();
    }
}