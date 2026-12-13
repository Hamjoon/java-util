package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.ListIterator;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_listIterator_2_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor (stand‑alone mode) for simplicity.
        list = new ConcurrentList<>();
        // Populate with a few elements so that a valid index exists
        // (even though the method should still reject the call).
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        list = null;
    }

    /**
     * Indices to test against an empty {@link ConcurrentList}.
     */
    private static Stream<Integer> emptyListIndexProvider() {
        return Stream.of(// start of list
        0, // negative index
        -1, // beyond typical size
        5, // extreme positive value
        Integer.MAX_VALUE);
    }

    /**
     * Indices to test against a list that already contains three elements.
     */
    private static Stream<Integer> populatedListIndexProvider() {
        return Stream.of(// first element
        0, // middle element
        1, // last valid index (size‑1)
        2, // index equal to size (end position)
        3, // extreme negative value
        Integer.MIN_VALUE, // far beyond size
        999_999_999);
    }

    /**
     * Indices used for verifying the exception message is constant.
     */
    private static Stream<Integer> messageVerificationIndexProvider() {
        return Stream.of(0, -5, 123_456);
    }

    @Test
    @DisplayName("listIterator(int) should always throw UnsupportedOperationException")
    void listIteratorWithIndexThrows() {
        // Verify that calling listIterator with a valid index throws the expected exception.
        assertThrows(UnsupportedOperationException.class, () -> list.listIterator(0), "Calling listIterator(0) must throw UnsupportedOperationException");
        // Verify that calling listIterator with a middle index also throws.
        assertThrows(UnsupportedOperationException.class, () -> list.listIterator(1), "Calling listIterator(1) must throw UnsupportedOperationException");
        // Verify that calling listIterator with an out‑of‑bounds index still throws
        // the same exception (the method does not attempt index validation).
        assertThrows(UnsupportedOperationException.class, () -> list.listIterator(5), "Calling listIterator(5) must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("listIterator() (no index) returns a functional read‑only iterator")
    void listIteratorNoIndexWorks() {
        // The no‑arg listIterator is supported and should return a snapshot iterator.
        // We only verify that it can be obtained and traversed without throwing.
        ListIterator<Integer> it = list.listIterator();
        assertNotNull(it, "listIterator() should not return null");
        // The iterator should reflect the state at the time of creation.
        assertTrue(it.hasNext(), "Iterator should have elements");
        assertEquals(10, it.next(), "First element should be 10");
        assertEquals(20, it.next(), "Second element should be 20");
        assertEquals(30, it.next(), "Third element should be 30");
        assertFalse(it.hasNext(), "Iterator should be exhausted after three elements");
    }

    /**
     * Covers scenarios where the list is empty.  The {@code listIterator(int)} method must
     * still throw {@link UnsupportedOperationException} regardless of the index.
     */
    @ParameterizedTest(name = "[{index}] Empty list – index={0}")
    @MethodSource("emptyListIndexProvider")
    void listIteratorEmptyListThrows(int index) {
        // Create a brand‑new empty list (ignore the one populated in @BeforeEach).
        list = new ConcurrentList<>();
        assertTrue(list.isEmpty(), "List should be empty for this test");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(index), () -> "listIterator(" + index + ") must throw UnsupportedOperationException on empty list");
        assertEquals("listIterator(index) not implemented for ConcurrentList", ex.getMessage(), "Exception message must match the specification");
    }

    /**
     * Covers scenarios where the list already contains elements (the default state from @BeforeEach).
     */
    @ParameterizedTest(name = "[{index}] Populated list – index={0}")
    @MethodSource("populatedListIndexProvider")
    void listIteratorPopulatedListThrows(int index) {
        // The list is already populated by @BeforeEach.
        assertFalse(list.isEmpty(), "List should contain elements for this test");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(index), () -> "listIterator(" + index + ") must throw UnsupportedOperationException on populated list");
        assertEquals("listIterator(index) not implemented for ConcurrentList", ex.getMessage(), "Exception message must match the specification");
    }

    /**
     * Verifies that the exception message is exactly the one defined in the implementation,
     * even for extreme index values.
     */
    @ParameterizedTest(name = "[{index}] Message verification – index={0}")
    @MethodSource("messageVerificationIndexProvider")
    void listIteratorMessageVerification(int index) {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(index), () -> "listIterator(" + index + ") must throw UnsupportedOperationException");
        assertEquals("listIterator(index) not implemented for ConcurrentList", ex.getMessage(), "The message should be constant for all indices");
    }

    /**
     * Simulates a concurrent modification (another thread adding or removing elements)
     * while the main thread invokes {@code listIterator(int)}.  The method must still
     * throw {@link UnsupportedOperationException} immediately, without dead‑locking.
     */
    @Test
    @DisplayName("listIterator(int) throws even when another thread modifies the list concurrently")
    void listIteratorConcurrentModificationThrows() throws Exception {
        // Latch ensures the modifier thread runs before we call listIterator.
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        Thread modifier = new Thread(() -> {
            try {
                // wait until main thread is ready
                startLatch.await();
                // Perform a series of modifications.
                for (int i = 0; i < 100; i++) {
                    list.add(i);
                    if (i % 2 == 0) {
                        list.remove(Integer.valueOf(i));
                    }
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });
        modifier.start();
        // Trigger the modification thread.
        startLatch.countDown();
        // The call must still throw UnsupportedOperationException immediately.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.listIterator(0), "listIterator(0) must throw UnsupportedOperationException even during concurrent modifications");
        assertEquals("listIterator(index) not implemented for ConcurrentList", ex.getMessage(), "Exception message must be as defined");
        // Ensure the modifier thread finishes before the test ends.
        doneLatch.await();
        modifier.join();
    }
}