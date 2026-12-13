package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_isEmpty_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @Test
    void shouldReportEmptyWhenCreated() {
        assertTrue(intSet.isEmpty(), "A newly constructed set must be empty");
        assertEquals(0, intSet.size(), "Size of a new set must be 0");
    }

    @Test
    void shouldReportNotEmptyAfterAddingElements() {
        assertTrue(intSet.add(42), "Adding a new element should return true");
        assertFalse(intSet.isEmpty(), "Set should not be empty after adding an element");
        assertEquals(1, intSet.size(), "Size should be 1 after one addition");
    }

    @Test
    void shouldReportEmptyAfterRemovingAllElements() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        assertFalse(intSet.isEmpty(), "Set should not be empty after bulk addition");
        intSet.removeAll(Arrays.asList(1, 2, 3));
        assertTrue(intSet.isEmpty(), "Set should be empty after removing all elements");
        assertEquals(0, intSet.size(), "Size must be 0 after removing all elements");
    }

    @Test
    void shouldReportEmptyAfterClear() {
        intSet.addAll(Arrays.asList(10, 20, 30));
        intSet.clear();
        assertTrue(intSet.isEmpty(), "clear() must leave the set empty");
        assertEquals(0, intSet.size(), "Size must be 0 after clear()");
    }

    @Test
    void shouldHandleNullElementsCorrectly() {
        // ConcurrentSet supports null via a sentinel value.
        assertTrue(stringSet.add(null), "Adding null should succeed");
        assertFalse(stringSet.isEmpty(), "Set containing null must not be empty");
        assertTrue(stringSet.contains(null), "Set must contain the null element");
        stringSet.remove(null);
        assertTrue(stringSet.isEmpty(), "Set should be empty after removing null");
    }

    @Test
    void concurrentAddAndRemoveShouldNeverLeaveSetInInconsistentState() throws InterruptedException {
        int threadCount = 4;
        int opsPerThread = 5_000;
        CountDownLatch latch = new CountDownLatch(threadCount * 2);
        // Launch adders
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.add(j);
                }
                latch.countDown();
            }).start();
            // Launch removers
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    intSet.remove(j);
                }
                latch.countDown();
            }).start();
        }
        // wait for all threads to finish
        latch.await();
        // The set may be empty or contain a subset of the added values,
        // but it must never be in a corrupted state.
        assertTrue(intSet.size() >= 0 && intSet.size() <= opsPerThread, "Size should be between 0 and " + opsPerThread);
        // The isEmpty() contract must still hold.
        if (intSet.size() == 0) {
            assertTrue(intSet.isEmpty(), "isEmpty() must return true when size is 0");
        } else {
            assertFalse(intSet.isEmpty(), "isEmpty() must return false when size > 0");
        }
    }

    @Test
    void shouldBeEmptyAfterAddingAndRemovingSameElement() {
        assertTrue(intSet.add(7), "Add should succeed");
        assertTrue(intSet.remove(7), "Remove should succeed");
        assertTrue(intSet.isEmpty(), "Set must be empty after adding and removing the same element");
        assertEquals(0, intSet.size(), "Size must be 0");
    }

    @Test
    void shouldReportNotEmptyAfterAddAll() {
        List<Integer> values = Arrays.asList(1, 2, 3, 4);
        assertTrue(intSet.addAll(values), "addAll should report change");
        assertFalse(intSet.isEmpty(), "Set must not be empty after addAll");
        assertEquals(values.size(), intSet.size(), "Size must match number of added elements");
    }

    @Test
    void shouldBeEmptyAfterRetainAllThatEmptiesSet() {
        intSet.addAll(Arrays.asList(10, 20, 30));
        // retain only elements that are NOT present -> empty set
        assertTrue(intSet.retainAll(Collections.emptyList()), "retainAll should modify the set");
        assertTrue(intSet.isEmpty(), "Set must be empty after retainAll with no matching elements");
        assertEquals(0, intSet.size(), "Size must be 0");
    }

    @Test
    void removingNonExistentElementDoesNotMakeSetEmpty() {
        intSet.add(99);
        assertFalse(intSet.remove(100), "Removing a non‑existent element should return false");
        assertFalse(intSet.isEmpty(), "Set must still be non‑empty");
        assertEquals(1, intSet.size(), "Size must remain 1");
    }

    @Test
    void clearOnAlreadyEmptySetIsIdempotent() {
        assertTrue(intSet.isEmpty(), "Pre‑condition: set is empty");
        // should be a no‑op
        intSet.clear();
        assertTrue(intSet.isEmpty(), "Set must remain empty after clear()");
        assertEquals(0, intSet.size(), "Size must stay 0");
    }

    @Test
    void iteratorRemoveMakesSetEmpty() {
        intSet.add(123);
        Iterator<Integer> it = intSet.iterator();
        assertTrue(it.hasNext(), "Iterator must have an element");
        assertEquals(123, it.next());
        // remove via iterator
        it.remove();
        assertTrue(intSet.isEmpty(), "Set must be empty after iterator.remove()");
        assertEquals(0, intSet.size(), "Size must be 0");
    }

    @Test
    void concurrentAddThenCheckIsEmptyReflectsNonEmptyState() throws InterruptedException {
        Thread adder = new Thread(() -> {
            for (int i = 0; i < 1_000; i++) {
                intSet.add(i);
            }
        });
        adder.start();
        // wait for addition to finish
        adder.join();
        assertFalse(intSet.isEmpty(), "After concurrent addition, set must not be empty");
        assertTrue(intSet.size() > 0, "Size must be greater than 0");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenBackingSetIsNull() throws Exception {
        // Use reflection to corrupt the internal 'set' field
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(intSet, null);
        assertThrows(NullPointerException.class, intSet::isEmpty, "Calling isEmpty() with a null backing set must throw NPE");
    }

    @Test
    void shouldThrowClassCastExceptionWhenBackingSetHasWrongType() throws Exception {
        // Replace the internal 'set' with an object that does not implement Set
        Field field = ConcurrentSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(intSet, new Object());
        assertThrows(ClassCastException.class, intSet::isEmpty, "Calling isEmpty() with an invalid backing type must throw CCE");
    }

    @Test
    void concurrentNullingOfBackingSetShouldResultInNPE() throws Exception {
        // Prepare a latch to start both threads at the same time
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        // Thread that nulls the backing set after a tiny pause
        Callable<Void> nuller = () -> {
            startLatch.await();
            // ensure the other thread is likely already inside isEmpty()
            Thread.sleep(10);
            Field f = ConcurrentSet.class.getDeclaredField("set");
            f.setAccessible(true);
            f.set(intSet, null);
            doneLatch.countDown();
            return null;
        };
        // Thread that calls isEmpty()
        Callable<Boolean> checker = () -> {
            startLatch.await();
            try {
                // may throw NPE
                boolean result = intSet.isEmpty();
                doneLatch.countDown();
                return result;
            } catch (NullPointerException npe) {
                doneLatch.countDown();
                throw npe;
            }
        };
        Future<Void> nullerFuture = executor.submit(nuller);
        Future<Boolean> checkerFuture = executor.submit(checker);
        // Release both threads
        startLatch.countDown();
        // Wait for both to finish
        doneLatch.await();
        // The checker should have thrown NPE
        assertThrows(ExecutionException.class, checkerFuture::get, "isEmpty() should throw NullPointerException when backing set becomes null");
        // unwrap to verify cause
        try {
            checkerFuture.get();
        } catch (ExecutionException ee) {
            assertTrue(ee.getCause() instanceof NullPointerException, "Root cause must be NullPointerException");
        }
        // Clean up executor
        executor.shutdownNow();
    }
}
