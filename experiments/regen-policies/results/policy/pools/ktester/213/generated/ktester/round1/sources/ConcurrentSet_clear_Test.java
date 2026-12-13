package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_clear_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> set;

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise a new, empty ConcurrentSet for every test.
        set = new ConcurrentSet<>();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC in long test suites.
        set = null;
    }

    /**
     * Verifies that {@code clear()} removes all elements from the set and
     * leaves it in a consistent empty state.
     */
    @Test
    void testClearRemovesAllElements() {
        // given – a set populated with a few elements
        set.addAll(Arrays.asList(1, 2, 3));
        assertFalse(set.isEmpty(), "Pre‑condition: set should not be empty");
        assertEquals(3, set.size(), "Pre‑condition: set size should be 3");
        // when – clear is invoked
        set.clear();
        // then – the set must be empty and size must be zero
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertEquals(0, set.size(), "Set size should be 0 after clear");
    }

    /**
     * Ensures that invoking {@code clear()} on an already empty set does not
     * cause any side effects or exceptions.
     */
    @Test
    void testClearOnEmptySetIsNoOp() {
        // given – an empty set
        assertTrue(set.isEmpty(), "Pre‑condition: set is empty");
        assertEquals(0, set.size(), "Pre‑condition: size is 0");
        // when – clear is called
        set.clear();
        // then – the set remains empty and size stays zero
        assertTrue(set.isEmpty(), "Set should remain empty after clear");
        assertEquals(0, set.size(), "Set size should remain 0 after clear");
    }

    /**
     * After a clear, the set must remain fully functional – subsequent adds
     * should behave normally.
     */
    @Test
    void testClearThenAddWorks() {
        // given – a non‑empty set
        set.addAll(Arrays.asList(1, 2, 3));
        assertEquals(3, set.size());
        // when – clear is called and then a new element is added
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        set.add(42);
        // then – the set contains exactly the newly added element
        assertEquals(1, set.size(), "Size should be 1 after adding one element");
        assertTrue(set.contains(42), "Set should contain the newly added element");
    }

    /**
     * Validates that {@code clear()} is thread‑safe. Multiple threads invoke
     * clear concurrently; the final state must be empty and no
     * {@link ConcurrentModificationException} should be thrown.
     */
    @Test
    void testClearConcurrently() throws Exception {
        // given – a set populated with several elements
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal that this thread is ready
                ready.countDown();
                try {
                    // wait for the go‑signal
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                // each thread attempts to clear the set
                set.clear();
                // signal completion
                done.countDown();
                return null;
            });
        }
        // wait until all threads are ready, then fire the start signal
        ready.await();
        start.countDown();
        // wait for all threads to finish
        done.await();
        executor.shutdownNow();
        // then – the set must be empty and size zero
        assertTrue(set.isEmpty(), "Set should be empty after concurrent clears");
        assertEquals(0, set.size(), "Size should be 0 after concurrent clears");
    }

    /**
     * Verifies that an iterator obtained **before** a clear reflects the cleared
     * state: {@code hasNext()} returns {@code false} and no
     * {@link ConcurrentModificationException} is thrown.
     */
    @Test
    void testIteratorBeforeClearReflectsClearedState() {
        // given – a set with elements and an iterator captured beforehand
        set.addAll(Arrays.asList(10, 20, 30));
        Iterator<Integer> iterator = set.iterator();
        assertTrue(iterator.hasNext(), "Pre‑condition: iterator should have elements");
        // when – the set is cleared
        set.clear();
        // then – iterator reports no further elements and behaves safely
        assertFalse(iterator.hasNext(), "Iterator should report no elements after clear");
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on exhausted iterator should throw NoSuchElementException");
    }

    /**
     * Using reflection, replaces the private {@code set} field with {@code null}
     * and invokes {@code clear()}. The expected outcome is a
     * {@link NullPointerException} because the implementation attempts to call
     * {@code clear()} on a null reference.
     */
    @Test
    void testClearWhenInternalSetIsNullThrowsNPE() throws Exception {
        // given – replace the internal Set with null via reflection
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(set, null);
        // when / then – invoking clear should throw NPE
        assertThrows(NullPointerException.class, set::clear, "clear() should throw NullPointerException when internal set is null");
    }
}
