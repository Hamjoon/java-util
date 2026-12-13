package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_isEmpty_Test {

    /**
     * Instance used for the “stand‑alone” mode tests
     */
    private ConcurrentList<Integer> standAloneList;

    /**
     * Backing list used for the “wrapper” mode tests
     */
    private List<Integer> backingList;

    private ConcurrentList<Integer> wrapperList;

    @BeforeEach
    void setupBeforeEach() {
        // fresh stand‑alone list for each test
        standAloneList = new ConcurrentList<>();
        // fresh backing list and wrapper for wrapper‑mode tests
        backingList = new ArrayList<>();
        wrapperList = new ConcurrentList<>(backingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern clean.
        standAloneList = null;
        wrapperList = null;
        backingList = null;
    }

    @Test
    void givenNewStandAloneList_whenIsEmpty_thenTrue() {
        // GIVEN a freshly created ConcurrentList (stand‑alone mode)
        // WHEN we query isEmpty()
        boolean result = standAloneList.isEmpty();
        // THEN it must report true
        assertTrue(result, "A newly created list should be empty");
    }

    @Test
    void givenStandAloneListWithElements_whenIsEmpty_thenFalse() {
        // GIVEN a list with a single element
        standAloneList.add(42);
        // WHEN we query isEmpty()
        boolean result = standAloneList.isEmpty();
        // THEN it must report false
        assertFalse(result, "List containing elements should not be empty");
    }

    @Test
    void givenStandAloneList_whenCleared_thenIsEmptyReturnsTrue() {
        // GIVEN a non‑empty list
        standAloneList.add(1);
        standAloneList.add(2);
        assertFalse(standAloneList.isEmpty(), "Pre‑condition: list should not be empty");
        // WHEN we clear it
        standAloneList.clear();
        // THEN isEmpty() must return true
        assertTrue(standAloneList.isEmpty(), "List should be empty after clear()");
    }

    @Test
    void givenWrapperListWhenBackingListIsEmpty_thenIsEmptyReturnsTrue() {
        // GIVEN a wrapper around an empty backing list
        assertTrue(backingList.isEmpty(), "Pre‑condition: backing list is empty");
        // WHEN we call isEmpty on the wrapper
        boolean result = wrapperList.isEmpty();
        // THEN it should reflect the empty state
        assertTrue(result, "Wrapper list should be empty when backing list is empty");
    }

    @Test
    void givenWrapperListWhenBackingListHasElements_thenIsEmptyReturnsFalse() {
        // GIVEN a backing list populated with elements
        backingList.add(7);
        backingList.add(8);
        // The wrapper sees the same data
        assertFalse(wrapperList.isEmpty(), "Wrapper list should not be empty when backing list has elements");
    }

    @Test
    void givenWrapperListWhenBackingListIsCleared_thenIsEmptyUpdatesCorrectly() {
        // GIVEN a populated backing list
        backingList.add(10);
        backingList.add(20);
        assertFalse(wrapperList.isEmpty(), "Pre‑condition: wrapper should not be empty");
        // WHEN we clear the backing list directly
        backingList.clear();
        // THEN the wrapper must now report empty
        assertTrue(wrapperList.isEmpty(), "Wrapper list should reflect cleared backing list");
    }

    @Test
    void givenNullBackingList_whenConstructed_thenConstructorThrows() {
        // The constructor validates its argument; this is not a direct test of isEmpty,
        // but it guarantees that a wrapper cannot be created with a null list,
        // which would otherwise cause NPEs inside isEmpty().
        assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<Integer>(null), "Constructor should reject a null backing list");
    }

    @Test
    void givenWrapperConstructedWithPrepopulatedBackingList_whenIsEmpty_thenFalse() {
        // JSON group: "ConcurrentList.isEmpty() - non‑empty underlying list"
        List<Integer> prepopulated = new ArrayList<>(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(prepopulated);
        assertFalse(wrapped.isEmpty(), "Wrapper constructed with a non‑empty backing list must report false");
    }

    @Test
    void givenStandAloneListAfterAddingSingleElement_whenIsEmpty_thenFalse() {
        // JSON group: "ConcurrentList.isEmpty() - after adding a single element"
        standAloneList.add(99);
        assertFalse(standAloneList.isEmpty(), "After adding one element, isEmpty() must return false");
    }

    @Test
    void givenStandAloneListAfterRemovingSoleElement_whenIsEmpty_thenTrue() {
        // JSON group: "ConcurrentList.isEmpty() - after removing the sole element"
        standAloneList.add(123);
        standAloneList.remove(0);
        assertTrue(standAloneList.isEmpty(), "Removing the only element should make the list empty");
    }

    @Test
    void givenStandAloneListAfterAddAll_whenIsEmpty_thenFalse() {
        // JSON group: "ConcurrentList.isEmpty() - after addAll(Collection) on an empty list"
        Collection<Integer> toAdd = Arrays.asList(5, 6, 7);
        standAloneList.addAll(toAdd);
        assertFalse(standAloneList.isEmpty(), "addAll on an empty list must cause isEmpty() to return false");
    }

    @Test
    void givenStandAloneListAfterAddAllThenClear_whenIsEmpty_thenTrue() {
        // JSON group: "ConcurrentList.isEmpty() - after addAll followed by clear()"
        standAloneList.addAll(Arrays.asList(10, 20, 30));
        standAloneList.clear();
        assertTrue(standAloneList.isEmpty(), "After addAll and then clear, the list must be empty");
    }

    @Test
    void givenConcurrentAdd_whenIsEmpty_thenFalse() throws Exception {
        // JSON group: "ConcurrentList.isEmpty() - concurrent add and check"
        ConcurrentList<Integer> list = new ConcurrentList<>();
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch addedLatch = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        // Thread that adds an element
        exec.submit(() -> {
            try {
                // wait for the checker to be ready
                startLatch.await();
                list.add(42);
                // signal that add is done
                addedLatch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        // Thread that checks isEmpty after the add
        Future<Boolean> result = exec.submit(() -> {
            // let the adder start
            startLatch.countDown();
            // wait until add completes
            addedLatch.await();
            // should be false
            return list.isEmpty();
        });
        exec.shutdown();
        assertTrue(exec.awaitTermination(2, TimeUnit.SECONDS), "Executor should terminate in time");
        assertFalse(result.get(), "Concurrent add must be observed; isEmpty() should be false");
    }

    @Test
    void givenConcurrentRemove_whenIsEmpty_thenTrue() throws Exception {
        // JSON group: "ConcurrentList.isEmpty() - concurrent remove and check"
        ConcurrentList<Integer> list = new ConcurrentList<>();
        // start with a single element
        list.add(777);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch removedLatch = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        // Thread that removes the element
        exec.submit(() -> {
            try {
                // wait for the checker to be ready
                startLatch.await();
                list.remove(0);
                // signal that removal is done
                removedLatch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        // Thread that checks isEmpty after removal
        Future<Boolean> result = exec.submit(() -> {
            // let the remover start
            startLatch.countDown();
            // wait until removal completes
            removedLatch.await();
            // should be true
            return list.isEmpty();
        });
        exec.shutdown();
        assertTrue(exec.awaitTermination(2, TimeUnit.SECONDS), "Executor should terminate in time");
        assertTrue(result.get(), "After concurrent removal, isEmpty() must return true");
    }

    @Test
    void givenWrapperWithNullBackingListViaReflection_whenIsEmpty_thenNPE() throws Exception {
        // JSON group: "ConcurrentList.isEmpty() - null backing list"
        // Construct a valid wrapper first, then force the internal list to null.
        ConcurrentList<Integer> list = new ConcurrentList<>(new ArrayList<>());
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        // corrupt internal state
        listField.set(list, null);
        assertThrows(NullPointerException.class, list::isEmpty, "Calling isEmpty() on a wrapper with a null backing list must throw NPE");
    }
}
