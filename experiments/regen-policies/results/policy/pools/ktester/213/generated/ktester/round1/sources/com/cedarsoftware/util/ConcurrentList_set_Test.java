package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_set_Test {

    /**
     * The list used in most tests – a fresh instance for each test method.
     */
    private ConcurrentList<Integer> list;

    /**
     * A backing list used for the “wrapper mode” test.
     */
    private List<Integer> backingList;

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone ConcurrentList (uses an internal ArrayList)
        list = new ConcurrentList<>();
        // Backing list for wrapper‑mode tests – a simple ArrayList we can inspect.
        backingList = new ArrayList<>(Arrays.asList(10, 20, 30, 40));
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern tidy.
        list = null;
        backingList = null;
    }

    private static Stream<Arguments> provideSuccessfulSetCases() {
        return Stream.of(// Normal operation
        Arguments.of(Arrays.asList("X", "A", "C"), 1, "B", "A", "Replace element at a valid middle index."), // Set at first index
        Arguments.of(Arrays.asList("X", "A", "C"), 0, "Z", "X", "Replace element at the first position of a three‑element list."), // Set at last index
        Arguments.of(Arrays.asList("X", "A", "C"), 2, "Y", "C", "Replace element at the last valid index of a three‑element list."), // Set with null element
        Arguments.of(Arrays.asList("X", "A", "C"), 1, null, "A", "Replace an element with null in a list that permits nulls."), // Single‑element list
        Arguments.of(Collections.singletonList("Only"), 0, "Q", "Only", "Replace the sole element of a list containing [\"Only\"]."));
    }

    private static Stream<Arguments> provideExceptionalSetCases() {
        return Stream.of(// Negative index
        Arguments.of(Arrays.asList("A", "B"), -1, "N", IndexOutOfBoundsException.class, "Attempt to set an element using a negative index."), // Index equal to size
        Arguments.of(Arrays.asList("A", "B", "C"), 3, "M", IndexOutOfBoundsException.class, "Attempt to set an element at index == list size (out of bounds)."), // Set on empty list
        Arguments.of(Collections.emptyList(), 0, "E", IndexOutOfBoundsException.class, "Calling set on an empty list should result in IndexOutOfBoundsException."));
    }

    @Test
    void set_ReplacesElementAndReturnsOldValue() {
        list.addAll(Arrays.asList(1, 2, 3));
        // replace element at index 1 (value 2) with 99
        Integer old = list.set(1, 99);
        assertEquals(2, old, "set should return the element that was replaced");
        assertEquals(99, list.get(1), "element at index 1 should be updated to the new value");
        assertEquals(Arrays.asList(1, 99, 3), list, "list content should reflect the replacement");
    }

    @Test
    void set_IndexOutOfBounds_ThrowsException() {
        list.addAll(Arrays.asList(5, 6));
        // negative index
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(-1, 0));
        // index equal to size (valid for add, not for set)
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(2, 0));
        // index greater than size
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(10, 0));
    }

    @Test
    void set_AllowsNullElementWhenUnderlyingListAllowsIt() {
        list.addAll(Arrays.asList(7, 8, 9));
        // ArrayList permits null, so the wrapper should as well.
        Integer old = list.set(0, null);
        assertEquals(7, old, "old value should be returned even when new value is null");
        assertNull(list.get(0), "the new value at index 0 should be null");
        assertEquals(Arrays.asList(null, 8, 9), list, "list should contain the null element");
    }

    @Test
    void set_WrapperModeUpdatesBackingList() {
        // Create a ConcurrentList that wraps the pre‑populated backingList.
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backingList);
        // Verify initial state matches the backing list.
        assertEquals(backingList, wrapped, "wrapped list should reflect the backing list initially");
        // Perform a set operation.
        Integer old = wrapped.set(2, 300);
        assertEquals(30, old, "set should return the element that was replaced in the backing list");
        assertEquals(300, wrapped.get(2), "wrapped list should show the new value");
        assertEquals(300, backingList.get(2), "backing list must also reflect the change");
    }

    @Test
    void set_ConcurrentUpdatesMaintainConsistency() throws InterruptedException, ExecutionException {
        // Prepare a list with 100 elements.
        int size = 100;
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Callable<Void>> tasks = new ArrayList<>();
        // Each task will replace a distinct index with its negative value.
        for (int i = 0; i < size; i++) {
            final int idx = i;
            tasks.add(() -> {
                list.set(idx, -idx);
                return null;
            });
        }
        // Run all tasks concurrently and wait for completion.
        List<Future<Void>> futures = executor.invokeAll(tasks);
        for (Future<Void> f : futures) {
            // propagate any exception
            f.get();
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "executor should terminate promptly");
        // Verify that every index now holds the expected negative value.
        for (int i = 0; i < size; i++) {
            assertEquals(-i, list.get(i), "element at index " + i + " should have been updated concurrently");
        }
    }

    /**
     * Successful set operations – verify returned old value and final list state.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideSuccessfulSetCases")
    void set_SuccessfulScenarios(List<String> initial, int index, String newElement, String expectedOld, String description) {
        // Build a fresh ConcurrentList<String> with the supplied initial data.
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(initial);
        String old = cl.set(index, newElement);
        assertEquals(expectedOld, old, "Returned old value should match expectation");
        List<String> expectedList = new ArrayList<>(initial);
        expectedList.set(index, newElement);
        assertEquals(expectedList, cl, "List content after set should match expected state");
    }

    /**
     * Exceptional set operations – verify the correct exception is thrown.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideExceptionalSetCases")
    void set_ExceptionalScenarios(List<String> initial, int index, String newElement, Class<? extends Throwable> expectedException, String description) {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(initial);
        assertThrows(expectedException, () -> cl.set(index, newElement), description);
    }

    @Test
    void set_UnmodifiableUnderlyingList_PropagatesUnsupportedOperationException() {
        List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(1, 2, 3)));
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> wrapped.set(0, 99), "Setting on an unmodifiable backing list should propagate UnsupportedOperationException");
    }

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void set_IncompatibleElementType_ThrowsClassCastException() {
        // Create a ConcurrentList<Integer> but use a raw reference to bypass compile‑time checks.
        ConcurrentList rawList = new ConcurrentList<Integer>();
        rawList.addAll(Arrays.asList(1, 2, 3));
        // Attempt to set a String into an Integer list – should cause ClassCastException.
        assertThrows(ClassCastException.class, () -> rawList.set(0, "string"), "Setting an element of incompatible type must result in ClassCastException");
    }

    @Test
    void set_NullUnderlyingList_ThrowsNullPointerException() throws Exception {
        // Build a normal ConcurrentList and then use reflection to nullify its private 'list' field.
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        // corrupt internal state
        listField.set(cl, null);
        assertThrows(NullPointerException.class, () -> cl.set(0, 42), "Invoking set when the internal list is null should throw NullPointerException");
    }
}
