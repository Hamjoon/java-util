package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_remove_2_Test{

    /** Instance used for the majority of the tests (stand‑alone mode). */
    private ConcurrentList<Integer> list;

    /** Backing list used for wrapper‑mode tests. */
    private List<Integer> backingList;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list before each test to guarantee isolation.
        list = new ConcurrentList<>();
        backingList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        list = null;
        backingList = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    /* --------------------------------------------------------------------- *
     *  Basic functional tests for remove(Object)
     * --------------------------------------------------------------------- */

    @Test
    void removeExistingElement_returnsTrue_andUpdatesList() {
        list.add(10);
        list.add(20);
        list.add(30);

        assertTrue(list.remove(Integer.valueOf(20)), "remove should return true for existing element");
        assertEquals(2, list.size(), "size should decrease after successful removal");
        assertFalse(list.contains(20), "list must no longer contain the removed element");
        assertTrue(list.contains(10) && list.contains(30), "other elements must stay untouched");
    }

    @Test
    void removeNonExistingElement_returnsFalse_andLeavesListUnchanged() {
        list.add(1);
        list.add(2);
        list.add(3);

        assertFalse(list.remove(Integer.valueOf(99)), "remove should return false when element is absent");
        assertEquals(3, list.size(), "size must stay the same when removal fails");
        assertTrue(list.containsAll(List.of(1, 2, 3)), "original elements must remain");
    }

    @Test
    void removeNullElement_whenBackingListAllowsNull_returnsTrue() {
        // Use wrapper mode with a backing ArrayList that permits null values.
        backingList.add(null);
        backingList.add(1);
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(backingList);

        assertTrue(wrapper.remove(null), "remove should succeed for a null element present in the list");
        assertEquals(1, wrapper.size(), "size should reflect the removal of the null element");
        assertFalse(wrapper.contains(null), "list must no longer contain null");
        assertTrue(wrapper.contains(1));
    }

    @Test
    void removeFromEmptyList_returnsFalse() {
        assertFalse(list.remove(Integer.valueOf(5)), "remove on an empty list must return false");
        assertEquals(0, list.size(), "size must remain zero");
    }

    @Test
    void removeUsingWrapperMode_affectsUnderlyingList() {
        // Prepare a backing list with known content.
        backingList.addAll(List.of(5, 6, 7));
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(backingList);

        assertTrue(wrapper.remove(Integer.valueOf(6)), "wrapper should remove existing element");
        assertEquals(2, wrapper.size(), "wrapper size must be updated");
        assertEquals(List.of(5, 7), wrapper, "wrapper view must reflect the removal");

        // Verify that the original backing list has been mutated as well.
        assertEquals(List.of(5, 7), backingList, "underlying list must reflect the same change");
    }

    /* --------------------------------------------------------------------- *
     *  Simple concurrency test – multiple threads attempt to remove the same
     *  element. The method itself is already exercised by the existing
     *  ConcurrentListTest#testConcurrency, but we add a focused scenario here.
     * --------------------------------------------------------------------- */

    @Test
    void concurrentRemoveSameElement_onlyOneThreadSucceeds() throws InterruptedException, ExecutionException {
        // Populate the list with duplicate values.
        for (int i = 0; i < 10; i++) {
            list.add(42);
        }
        // Create a pool that will try to remove the value 42 concurrently.
        ExecutorService executor = Executors.newFixedThreadPool(5);
        Callable<Boolean> task = () -> list.remove(Integer.valueOf(42));

        // Submit several removal tasks.
        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            results.add(executor.submit(task));
        }

        executor.shutdown();
        assertTrue(executor.awaitTermination(1, TimeUnit.SECONDS), "tasks should finish quickly");

        // Exactly five removals must have succeeded because we submitted five tasks.
        long successes = results.stream().filter(r -> {
            try {
                return r.get();
            } catch (Exception e) {
                return false;
            }
        }).count();

        assertEquals(5, successes, "each task should remove one occurrence of 42");
        assertEquals(5, list.size(), "remaining size must be the original count minus successful removals");
        assertTrue(list.contains(42), "some 42 values should still be present");
    }
}