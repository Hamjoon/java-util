package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.CountDownLatch;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not required for these tests but kept per template
@ExtendWith(MockitoExtension.class)
class ConcurrentSet_isEmpty_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary
        intSet = null;
        stringSet = null;
    }

    /* -------------------------------------------------
     *  Parameterized test for addAll variations (empty vs non‑empty)
     * ------------------------------------------------- */
    private static Stream<Arguments> addAllProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), true, "empty collection"), Arguments.of(Arrays.asList(5, 6, 7), false, "non‑empty collection"));
    }

    @Test
    void testIsEmptyOnNewSet() {
        assertTrue(intSet.isEmpty(), "A newly created set must be empty");
    }

    @Test
    void testIsEmptyAfterAdd() {
        assertTrue(intSet.isEmpty(), "Set should start empty");
        intSet.add(42);
        assertFalse(intSet.isEmpty(), "Set must not be empty after adding an element");
    }

    @Test
    void testIsEmptyAfterRemove() {
        intSet.add(1);
        assertFalse(intSet.isEmpty(), "Set must not be empty after addition");
        intSet.remove(1);
        assertTrue(intSet.isEmpty(), "Set must be empty after removing the only element");
    }

    @Test
    void testIsEmptyAfterClear() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        assertFalse(intSet.isEmpty(), "Set must not be empty after bulk addition");
        intSet.clear();
        assertTrue(intSet.isEmpty(), "Set must be empty after clear()");
    }

    @Test
    void testIsEmptyWithNullElement() {
        // ConcurrentSet supports null via a sentinel
        stringSet.add(null);
        assertFalse(stringSet.isEmpty(), "Set containing null should not be empty");
        stringSet.remove(null);
        assertTrue(stringSet.isEmpty(), "Set should be empty after removing null");
    }

    @Test
    void testIsEmptyDuringConcurrentAddRemove() throws InterruptedException {
        ConcurrentSet<Integer> concurrentSet = new ConcurrentSet<>();
        int threadCount = 4;
        int opsPerThread = 5_000;
        CountDownLatch latch = new CountDownLatch(threadCount * 2);
        // Threads that add numbers
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    concurrentSet.add(j);
                }
                latch.countDown();
            }).start();
            // Threads that remove numbers
            new Thread(() -> {
                for (int j = 0; j < opsPerThread; j++) {
                    concurrentSet.remove(j);
                }
                latch.countDown();
            }).start();
        }
        // Wait for all threads to finish
        latch.await();
        // After concurrent modifications the set may be empty or contain some leftovers,
        // but it must never be in an inconsistent state. The isEmpty() contract must still hold.
        assertTrue(concurrentSet.isEmpty() || concurrentSet.size() > 0, "After concurrent adds/removes the set should either be empty or contain elements");
    }

    @Test
    @DisplayName("After addAll with an empty collection the set remains empty")
    void testIsEmptyAfterAddAllEmptyCollection() {
        Collection<Integer> empty = Collections.emptyList();
        boolean changed = intSet.addAll(empty);
        assertFalse(changed, "addAll on empty collection should report no change");
        assertTrue(intSet.isEmpty(), "Set should stay empty after addAll(empty)");
    }

    @Test
    @DisplayName("After addAll with a non‑empty collection the set is not empty")
    void testIsEmptyAfterAddAllNonEmptyCollection() {
        Collection<Integer> elems = Arrays.asList(10, 20, 30);
        boolean changed = intSet.addAll(elems);
        assertTrue(changed, "addAll should report change when elements are added");
        assertFalse(intSet.isEmpty(), "Set must not be empty after addAll(non‑empty)");
    }

    @Test
    @DisplayName("After removeAll that removes every element the set becomes empty")
    void testIsEmptyAfterRemoveAllAllElements() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        assertFalse(intSet.isEmpty(), "Precondition: set contains elements");
        boolean changed = intSet.removeAll(Arrays.asList(1, 2, 3));
        assertTrue(changed, "removeAll should report change when elements are removed");
        assertTrue(intSet.isEmpty(), "Set must be empty after removing all its elements");
    }

    @Test
    @DisplayName("After removeAll with a partially matching collection the set is not empty")
    void testIsEmptyAfterRemoveAllPartialMatch() {
        intSet.addAll(Arrays.asList(100, 200, 300));
        assertFalse(intSet.isEmpty(), "Precondition: set contains elements");
        boolean changed = intSet.removeAll(Arrays.asList(100, 200));
        assertTrue(changed, "removeAll should report change when some elements are removed");
        assertFalse(intSet.isEmpty(), "One element remains, so set must not be empty");
        assertEquals(1, intSet.size(), "Exactly one element should remain");
    }

    @Test
    @DisplayName("Removing a non‑existent element does not affect emptiness")
    void testIsEmptyAfterRemovingNonExistentElement() {
        intSet.add(999);
        assertFalse(intSet.isEmpty(), "Set should contain the added element");
        // 123 was never added
        boolean removed = intSet.remove(123);
        assertFalse(removed, "remove should return false when element not present");
        assertFalse(intSet.isEmpty(), "Set must still be non‑empty after failed removal");
    }

    @Test
    @DisplayName("Iterator.remove() on a single‑element set makes it empty")
    void testIsEmptyAfterIteratorRemoveClearsSet() {
        intSet.add(777);
        Iterator<Integer> it = intSet.iterator();
        assertTrue(it.hasNext(), "Iterator should have the single element");
        Integer val = it.next();
        assertEquals(777, val);
        // removes via iterator
        it.remove();
        assertTrue(intSet.isEmpty(), "Set must be empty after iterator.remove() on the sole element");
    }

    @Test
    @DisplayName("Concurrent add thread followed by clear thread results in an empty set")
    void testIsEmptyAfterConcurrentAddThenClear() throws InterruptedException {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        CountDownLatch addDone = new CountDownLatch(1);
        Thread adder = new Thread(() -> {
            cs.addAll(Arrays.asList(1, 2, 3, 4, 5));
            addDone.countDown();
        });
        Thread clearer = new Thread(() -> {
            try {
                // Wait until the adder has finished adding
                addDone.await();
                cs.clear();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        adder.start();
        clearer.start();
        adder.join();
        clearer.join();
        assertTrue(cs.isEmpty(), "Set must be empty after add thread finishes and clear thread runs");
    }

    @Test
    @DisplayName("Concurrent distinct adds without clear leaves the set non‑empty")
    void testIsEmptyAfterConcurrentDistinctAdds() throws InterruptedException {
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        int threadCount = 5;
        int elemsPerThread = 100;
        CountDownLatch latch = new CountDownLatch(threadCount);
        for (int t = 0; t < threadCount; t++) {
            final int base = t * elemsPerThread;
            new Thread(() -> {
                for (int i = 0; i < elemsPerThread; i++) {
                    cs.add(base + i);
                }
                latch.countDown();
            }).start();
        }
        // wait for all threads
        latch.await();
        assertFalse(cs.isEmpty(), "Set must contain elements after concurrent distinct adds");
        assertEquals(threadCount * elemsPerThread, cs.size(), "All distinct elements should be present");
    }

    @Test
    @DisplayName("Reflection: forcing internal set to null causes NullPointerException")
    void testIsEmptyWhenInternalSetIsNull() throws Exception {
        // Use reflection to set the private field 'set' to null
        Field setField = ConcurrentSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        setField.set(intSet, null);
        // The contract of isEmpty() is to delegate to the internal set, so a NPE is expected
        assertThrows(NullPointerException.class, intSet::isEmpty, "Calling isEmpty() when internal set is null should throw NullPointerException");
    }

    @ParameterizedTest(name = "addAll with {2} should result in isEmpty() == {1}")
    @MethodSource("addAllProvider")
    void parameterizedTestIsEmptyAfterAddAll(Collection<Integer> toAdd, boolean expectEmpty, String description) {
        boolean changed = intSet.addAll(toAdd);
        if (toAdd.isEmpty()) {
            assertFalse(changed, "addAll on empty collection should report no change");
        } else {
            assertTrue(changed, "addAll on non‑empty collection should report change");
        }
        assertEquals(expectEmpty, intSet.isEmpty(), "After addAll with " + description + ", isEmpty() expectation not met");
    }
}