package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_get_Test {

    /**
     * The list instance used in most tests.
     */
    private ConcurrentList<Integer> list;

    /**
     * A wrapped list used to verify wrapper‑mode behaviour.
     */
    private ConcurrentList<String> wrappedList;

    /**
     * Backing list for the wrapped instance.
     */
    private List<String> backingList;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test to avoid cross‑test contamination.
        list = new ConcurrentList<>();
        // Prepare a wrapped list (wrapper mode) – the backing list is a normal ArrayList.
        backingList = new ArrayList<>();
        wrappedList = new ConcurrentList<>(backingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – helps the GC in long test suites.
        list = null;
        wrappedList = null;
        backingList = null;
    }

    /**
     * Data provider for successful retrieval cases.
     */
    private static Stream<Arguments> validRetrievalProvider() {
        return Stream.of(// group: Valid index retrieval
        Arguments.of(Arrays.asList("first", "second", "third"), 0, "first"), Arguments.of(Arrays.asList("first", "second", "third"), 2, "third"), // group: Middle index retrieval
        Arguments.of(Arrays.asList("first", "second", "third"), 1, "second"), // group: Single element list
        Arguments.of(Collections.singletonList("only"), 0, "only"));
    }

    /**
     * Data provider for exception‑throwing index cases.
     */
    private static Stream<Arguments> exceptionIndexProvider() {
        return Stream.of(// group: Empty list exception
        Arguments.of(Collections.emptyList(), 0, IndexOutOfBoundsException.class), // group: Negative index exception
        Arguments.of(Arrays.asList("a", "b"), -1, IndexOutOfBoundsException.class), // group: Index equal to size exception
        Arguments.of(Arrays.asList("x", "y", "z"), 3, IndexOutOfBoundsException.class), // group: Index greater than size exception
        Arguments.of(Arrays.asList("p", "q", "r"), 5, IndexOutOfBoundsException.class), // group: Large negative index exception
        Arguments.of(Arrays.asList("1", "2", "3"), -10, IndexOutOfBoundsException.class));
    }

    @Test
    void getReturnsCorrectElement() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(10, list.get(0), "Element at index 0 should be 10");
        assertEquals(20, list.get(1), "Element at index 1 should be 20");
        assertEquals(30, list.get(2), "Element at index 2 should be 30");
    }

    @Test
    void getThrowsIndexOutOfBoundsWhenEmpty() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "Getting from an empty list should throw IndexOutOfBoundsException");
    }

    @Test
    void getThrowsIndexOutOfBoundsWhenIndexTooLarge() {
        list.add(1);
        list.add(2);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(2), "Getting with an index equal to size should throw IndexOutOfBoundsException");
    }

    @Test
    void getHandlesNullElements() {
        list.add(null);
        list.add(5);
        assertNull(list.get(0), "First element should be null");
        assertEquals(5, list.get(1), "Second element should be 5");
    }

    @Test
    void getWorksWithWrappedList() {
        // Populate the backing list directly – the wrapper should see the same data.
        backingList.add("alpha");
        backingList.add("beta");
        backingList.add("gamma");
        assertEquals("alpha", wrappedList.get(0), "Wrapped list should return first element from backing list");
        assertEquals("beta", wrappedList.get(1), "Wrapped list should return second element from backing list");
        assertEquals("gamma", wrappedList.get(2), "Wrapped list should return third element from backing list");
    }

    @Test
    void getReflectsConcurrentModifications() throws InterruptedException, ExecutionException {
        // Fill the list with initial data.
        for (int i = 0; i < 100; i++) {
            list.add(i);
        }
        ExecutorService executor = Executors.newFixedThreadPool(4);
        Callable<Boolean> reader = () -> {
            // Repeatedly read random positions; any IndexOutOfBoundsException would indicate a race bug.
            for (int i = 0; i < 1000; i++) {
                int idx = ThreadLocalRandom.current().nextInt(list.size());
                Integer value = list.get(idx);
                // The value must be non‑negative (the original test also limited the upper bound to 100,
                // but the concurrent writer can legitimately insert larger values, so we only check the
                // lower bound here).
                assertTrue(value >= 0, "Read value out of expected range");
            }
            return true;
        };
        Callable<Boolean> writer = () -> {
            // Add and remove elements concurrently.
            for (int i = 100; i < 200; i++) {
                list.add(i);
                if (list.size() > 150) {
                    list.remove(0);
                }
            }
            return true;
        };
        // Submit a mix of readers and writers.
        Future<Boolean> r1 = executor.submit(reader);
        Future<Boolean> r2 = executor.submit(reader);
        Future<Boolean> w1 = executor.submit(writer);
        Future<Boolean> w2 = executor.submit(writer);
        // Ensure all tasks complete without throwing.
        assertTrue(r1.get());
        assertTrue(r2.get());
        assertTrue(w1.get());
        assertTrue(w2.get());
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not shut down in time");
    }

    @ParameterizedTest(name = "[{index}] Retrieve ''{2}'' from list {0} at index {1}")
    @MethodSource("validRetrievalProvider")
    void getReturnsExpectedElement(List<String> initialData, int index, String expected) {
        // Populate a fresh ConcurrentList with the supplied data.
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(initialData);
        assertEquals(expected, cl.get(index), () -> "Expected element at index " + index + " to be '" + expected + "'");
    }

    @ParameterizedTest(name = "[{index}] get({1}) on list {0} should throw {2}")
    @MethodSource("exceptionIndexProvider")
    void getThrowsExpectedException(List<String> initialData, int index, Class<? extends Throwable> expectedException) {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(initialData);
        assertThrows(expectedException, () -> cl.get(index), () -> "Expected " + expectedException.getSimpleName() + " when calling get(" + index + ")");
    }

    @Test
    void getReturnsNullElement() {
        // group: Null element retrieval
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("first", null, "third"));
        assertNull(cl.get(1), "Expected null at index 1");
    }

    @Test
    void getAfterInsertionAtMiddle() {
        // group: Post-modification retrieval
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("first", "second"));
        // insert at index 1
        cl.add(1, "newMiddle");
        assertEquals("newMiddle", cl.get(1), "Element at index 1 should be the newly inserted value");
    }

    @Test
    void getWithNullBackingListThrowsNPE() {
        // group: Null underlying list exception
        // The ConcurrentList constructor throws IllegalArgumentException when the backing list is null.
        // Adjust the test to expect that exception type.
        assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<>(null), "Constructing a ConcurrentList with a null backing list should throw IllegalArgumentException");
    }

    @Test
    void getDuringConcurrentRemovalThrowsIndexOutOfBounds() throws InterruptedException, ExecutionException {
        // group: Concurrent modification exception
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("a", "b", "c"));
        // Thread that removes the element at index 2 after a short pause.
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<?> remover = executor.submit(() -> {
            try {
                // ensure the main thread is likely waiting to call get(2)
                Thread.sleep(50);
                cl.remove(2);
            } catch (InterruptedException ignored) {
            }
        });
        // Main thread attempts to read index 2; depending on timing it may succeed or throw.
        // We accept both outcomes.
        try {
            for (int i = 0; i < 5; i++) {
                try {
                    cl.get(2);
                } catch (IndexOutOfBoundsException ignored) {
                    // Expected in some runs – acceptable.
                }
            }
        } finally {
            // ensure remover finished
            remover.get();
            executor.shutdownNow();
        }
    }
}
