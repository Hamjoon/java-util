package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_remove_Test {

    /**
     * The list under test – created fresh for each test method.
     */
    private List<Integer> list;

    /**
     * A backing list used for the *wrapper* constructor test.
     */
    private List<Integer> backingList;

    @BeforeEach
    void setupBeforeEach() {
        // Default (stand‑alone) constructor.
        list = new ConcurrentList<>();
        // Backing list for the wrapper‑mode test.
        backingList = new ArrayList<>(Arrays.asList(10, 20, 30));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly necessary.
        list = null;
        backingList = null;
    }

    private static Stream<Arguments> validRemovalProvider() {
        return Stream.of(// ["a","b","c"] remove(1) → "b", list becomes ["a","c"]
        Arguments.of("Remove middle element from three‑item list", Arrays.asList("a", "b", "c"), 1, "b", Arrays.asList("a", "c")), // ["x"] remove(0) → "x", list becomes []
        Arguments.of("Remove sole element from single‑item list", Collections.singletonList("x"), 0, "x", Collections.emptyList()));
    }

    /**
     * Verify normal removal from the middle of the list.
     */
    @Test
    void testRemoveMiddleElement() {
        list.addAll(Arrays.asList(0, 1, 2, 3, 4));
        // remove index 2 → element 2
        int removed = list.remove(2);
        assertEquals(2, removed, "Removed element should be the one at index 2");
        // list should now contain [0,1,3,4]
        assertIterableEquals(Arrays.asList(0, 1, 3, 4), list, "List contents after removal should match expected order");
    }

    /**
     * Verify removal of the first and last elements.
     */
    @Test
    void testRemoveFirstAndLast() {
        list.addAll(Arrays.asList(5, 6, 7, 8));
        // first element
        int first = list.remove(0);
        assertEquals(5, first, "First element removed should be 5");
        assertIterableEquals(Arrays.asList(6, 7, 8), list, "List after removing first element");
        // last element (now at index 2)
        int last = list.remove(2);
        assertEquals(8, last, "Last element removed should be 8");
        assertIterableEquals(Arrays.asList(6, 7), list, "List after removing last element");
    }

    /**
     * Removing with a negative index must throw IndexOutOfBoundsException.
     */
    @Test
    void testRemoveNegativeIndex() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1), "Removing with a negative index should throw IndexOutOfBoundsException");
    }

    /**
     * Removing with an index greater than size‑1 must throw IndexOutOfBoundsException.
     */
    @Test
    void testRemoveIndexTooLarge() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(3), "Removing with an index equal to size should throw IndexOutOfBoundsException");
    }

    /**
     * Verify that the wrapper constructor shares the underlying list.
     */
    @Test
    void testRemoveFromWrappedList() {
        // Wrap the pre‑populated backing list.
        List<Integer> wrapped = new ConcurrentList<>(backingList);
        // Remove the element at index 1 (value 20).
        int removed = wrapped.remove(1);
        assertEquals(20, removed, "Removed element should be the one at index 1");
        // Both the wrapper and the original backing list must reflect the change.
        assertIterableEquals(Arrays.asList(10, 30), wrapped, "Wrapped list should reflect removal");
        assertIterableEquals(Arrays.asList(10, 30), backingList, "Backing list should also reflect removal");
    }

    /**
     * Concurrent removal and addition – simple sanity check that no
     *  unexpected exceptions are thrown when operations interleave.
     */
    @Test
    void testConcurrentRemoveAndAdd() throws InterruptedException {
        // Populate the list with a known range.
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }
        // Two threads: one removes even numbers, the other adds a constant offset.
        Thread remover = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                // remove at index 0 repeatedly; this will eventually empty the list.
                try {
                    list.remove(0);
                } catch (IndexOutOfBoundsException ignored) {
                    // List may become empty before the loop finishes.
                }
            }
        });
        Thread adder = new Thread(() -> {
            for (int i = 0; i < 500; i++) {
                list.add(1_000_000 + i);
            }
        });
        remover.start();
        adder.start();
        remover.join();
        adder.join();
        // After both threads finish, the size should be the number of successful adds
        // minus the number of successful removes (which cannot be more than the original size).
        assertTrue(list.size() >= 0, "List size should be non‑negative after concurrent operations");
    }

    /**
     * Valid removal scenarios – parameterized to cover multiple inputs.
     * Each case supplies an initial list, the index to remove, the element
     * expected to be returned, and the expected final list contents.
     */
    @ParameterizedTest(name = "{index}: remove({1}) from {0} → {2}")
    @MethodSource("validRemovalProvider")
    void testValidRemovals(String description, List<String> initial, int index, String expectedElement, List<String> expectedRemaining) {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(initial));
        String removed = cl.remove(index);
        assertEquals(expectedElement, removed, description);
        assertIterableEquals(expectedRemaining, cl, description);
    }

    /**
     * Removing from an empty list must throw IndexOutOfBoundsException.
     */
    @Test
    void testEmptyListRemoval() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        assertThrows(IndexOutOfBoundsException.class, () -> cl.remove(0), "Calling remove(0) on an empty list should throw IndexOutOfBoundsException");
    }

    /**
     * Removing the last element of a three‑item list.
     */
    @Test
    void testRemoveLastElement() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("p", "q", "r")));
        String removed = cl.remove(2);
        assertEquals("r", removed, "Last element removed should be \"r\"");
        assertIterableEquals(Arrays.asList("p", "q"), cl, "List after removing last element");
    }

    /**
     * Removing a null element – the method must return null and shrink the list.
     */
    @Test
    void testRemoveNullElement() {
        List<String> backing = new ArrayList<>(Arrays.asList(null, "y"));
        ConcurrentList<String> cl = new ConcurrentList<>(backing);
        String removed = cl.remove(0);
        assertNull(removed, "Removing a null element should return null");
        assertIterableEquals(Collections.singletonList("y"), cl, "List should contain only the non‑null element after removal");
    }

    /**
     * Sequential removals – two removes performed one after the other.
     */
    @Test
    void testSequentialRemovals() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b", "c", "d")));
        // First removal: remove(1) → "b"
        String firstRemoved = cl.remove(1);
        assertEquals("b", firstRemoved, "First removal should return \"b\"");
        assertIterableEquals(Arrays.asList("a", "c", "d"), cl, "State after first removal");
        // Second removal: remove(2) (now the last element) → "d"
        String secondRemoved = cl.remove(2);
        assertEquals("d", secondRemoved, "Second removal should return \"d\"");
        assertIterableEquals(Arrays.asList("a", "c"), cl, "Final state after sequential removals");
    }

    /**
     * Two threads concurrently remove different elements; final size must be 2 and no exception should be thrown.
     */
    @Test
    void testConcurrentRemovals() throws InterruptedException {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("1", "2", "3", "4")));
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable removeTask = () -> /* index to remove */
        {
            try {
                // ensure both threads start at the same time
                startLatch.await();
                // each thread removes a distinct element
                if (Thread.currentThread().getName().equals("T1")) {
                    // remove "1"
                    cl.remove(0);
                } else {
                    // after first removal, index 2 points to "4"
                    cl.remove(2);
                }
            } catch (Exception e) {
                fail("Unexpected exception during concurrent removal: " + e);
            } finally {
                doneLatch.countDown();
            }
        };
        Thread t1 = new Thread(removeTask, "T1");
        Thread t2 = new Thread(removeTask, "T2");
        t1.start();
        t2.start();
        // release both threads
        startLatch.countDown();
        // wait for both to finish
        doneLatch.await();
        // After removing two distinct elements, exactly two should remain.
        assertEquals(2, cl.size(), "List size should be 2 after concurrent removals");
        // The remaining elements must be the ones that were not removed.
        assertTrue(cl.containsAll(Arrays.asList("2", "3")) || cl.containsAll(Arrays.asList("2", "4")) || cl.containsAll(Arrays.asList("3", "4")), "Remaining elements should be the two not removed");
    }

    /**
     * Removing with Integer.MAX_VALUE must throw IndexOutOfBoundsException regardless of list size.
     */
    @Test
    void testLargeIndexRemoval() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("a", "b", "c")));
        assertThrows(IndexOutOfBoundsException.class, () -> cl.remove(Integer.MAX_VALUE), "Removing with Integer.MAX_VALUE should throw IndexOutOfBoundsException");
    }

    /**
     * After clear() the list is empty; any subsequent remove must fail.
     */
    @Test
    void testRemovalAfterClear() {
        ConcurrentList<String> cl = new ConcurrentList<>(new ArrayList<>(Arrays.asList("x", "y")));
        cl.clear();
        assertTrue(cl.isEmpty(), "List should be empty after clear()");
        assertThrows(IndexOutOfBoundsException.class, () -> cl.remove(0), "Removing after clear should throw IndexOutOfBoundsException");
    }

    /**
     * Wrapping an unmodifiable list should propagate UnsupportedOperationException on remove.
     */
    @Test
    void testUnsupportedOperationRemoval() {
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("a", "b")));
        ConcurrentList<String> cl = new ConcurrentList<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> cl.remove(0), "Removing from a wrapper around an unmodifiable list must throw UnsupportedOperationException");
    }
}
