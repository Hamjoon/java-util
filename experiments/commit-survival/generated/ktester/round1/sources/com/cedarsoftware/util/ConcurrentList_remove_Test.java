package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import static com.cedarsoftware.util.DeepEquals.deepEquals;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_remove_Test {

    /**
     * The list instance used in each test.
     */
    private ConcurrentList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for every test to guarantee isolation.
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        list = null;
    }

    private static Stream<Arguments> validRemovalProvider() {
        return Stream.of(// middle element
        Arguments.of(Arrays.asList("A", "B", "C"), 1, "B", Arrays.asList("A", "C")), // first element
        Arguments.of(Arrays.asList("A", "B", "C"), 0, "A", Arrays.asList("B", "C")), // last element
        Arguments.of(Arrays.asList("A", "B", "C"), 2, "C", Arrays.asList("A", "B")), // single‑element list
        Arguments.of(Collections.singletonList("X"), 0, "X", Collections.emptyList()), // null element handling
        Arguments.of(Arrays.asList("A", null, "C"), 1, null, Arrays.asList("A", "C")), // duplicate elements
        Arguments.of(Arrays.asList("X", "Y", "X", "Z"), 2, "X", Arrays.asList("X", "Y", "Z")), // integer list size & order check
        Arguments.of(Arrays.asList(0, 1, 2, 3, 4), 3, 3, Arrays.asList(0, 1, 2, 4)));
    }

    private static Stream<Arguments> exceptionRemovalProvider() {
        return Stream.of(// negative index
        Arguments.of(Arrays.asList("A", "B", "C"), -1, IndexOutOfBoundsException.class), // index equal to size
        Arguments.of(Arrays.asList("A", "B", "C"), 3, IndexOutOfBoundsException.class), // index greater than size
        Arguments.of(Arrays.asList("A", "B", "C"), 5, IndexOutOfBoundsException.class), // removal from empty list
        Arguments.of(Collections.emptyList(), 0, IndexOutOfBoundsException.class));
    }

    @Test
    void removeAtMiddleIndex() {
        // given
        list.addAll(Arrays.asList(0, 1, 2, 3, 4));
        // when
        // removes the element '2'
        Integer removed = (Integer) list.remove(2);
        // then
        assertEquals(2, removed);
        deepEquals(Arrays.asList(0, 1, 3, 4), list);
    }

    @Test
    void removeAtFirstAndLastIndex() {
        // given
        list.addAll(Arrays.asList(10, 20, 30, 40));
        // when – first element
        Integer firstRemoved = (Integer) list.remove(0);
        // then
        assertEquals(10, firstRemoved);
        deepEquals(Arrays.asList(20, 30, 40), list);
        // when – last element (now index 2)
        Integer lastRemoved = (Integer) list.remove(2);
        // then
        assertEquals(40, lastRemoved);
        deepEquals(Arrays.asList(20, 30), list);
    }

    @Test
    void removeWithNegativeIndexThrows() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1));
    }

    @Test
    void removeWithIndexEqualToSizeThrows() {
        list.addAll(Arrays.asList(5, 6, 7));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(list.size()));
    }

    @Test
    void removeFromEmptyListThrows() {
        assertTrue(list.isEmpty(), "Pre‑condition: list must be empty");
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
    }

    @Test
    void concurrentRemovalsDoNotCorruptList() throws InterruptedException, ExecutionException {
        // given – populate list with 0..99
        int elementCount = 100;
        for (int i = 0; i < elementCount; i++) {
            list.add(i);
        }
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch startLatch = new CountDownLatch(1);
        Callable<Void> remover = () -> {
            // synchronize start
            startLatch.await();
            for (int i = 0; i < elementCount; i++) {
                try {
                    // always try to remove the first element
                    list.remove(0);
                } catch (IndexOutOfBoundsException ignored) {
                    // May happen when another thread already removed the element
                }
            }
            return null;
        };
        // launch several remover tasks
        int threadCount = 5;
        List<Future<Void>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(remover));
        }
        // let all threads run
        startLatch.countDown();
        // wait for completion
        for (Future<Void> f : futures) {
            // propagate any unexpected exception
            f.get();
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(1, TimeUnit.MINUTES));
        // then – the list must be empty and no ConcurrentModificationException should have been thrown
        assertTrue(list.isEmpty(), "All elements should have been removed concurrently");
    }

    /**
     * Valid removal scenarios covering normal elements, nulls and duplicates.
     */
//     @ParameterizedTest(name = "{index}: remove index {1} from {0}")
//     @MethodSource("validRemovalProvider")
//     void removeValidScenarios(List<Object> initial, int index, Object expectedRemoved, List<Object> expectedRemaining) {
//         // given
//         list.addAll(initial);
//         // when
//         Object removed = list.remove(index);
//         // then
//         assertEquals(expectedRemoved, removed);
//         deepEquals(expectedRemaining, list);
//     }

    /**
     * Exception handling scenarios – all should throw IndexOutOfBoundsException.
     */
//     @ParameterizedTest(name = "{index}: remove index {1} from {0} → throws {2}")
//     @MethodSource("exceptionRemovalProvider")
//     void removeExceptionScenarios(List<Object> initial, int index, Class<? extends Throwable> expectedException) {
//         // given
//         list.addAll(initial);
//         // when / then
//         assertThrows(expectedException, () -> list.remove(index));
//     }

    /**
     * Unsupported operation scenario – the underlying list is unmodifiable.
     */
    @Test
    void removeFromUnmodifiableUnderlyingListThrowsUnsupportedOperationException() {
        // given – wrap an unmodifiable list
        List<String> backing = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("alpha", "beta")));
        ConcurrentList<String> unmodifiableConcurrentList = new ConcurrentList<>(backing);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableConcurrentList.remove(0));
    }
}