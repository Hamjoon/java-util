package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_contains_Test {

    /**
     * List used for the “stand‑alone” mode tests
     */
    private ConcurrentList<Integer> standAloneList;

    /**
     * Backing list used for the “wrapper” mode tests
     */
    private List<Integer> backingList;

    private ConcurrentList<Integer> wrappedList;

    /**
     * An object whose {@code equals()} method always throws {@link IllegalStateException}.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("BadEquals always fails");
        }
    }

    /**
     * An object whose {@code equals()} method attempts to cast the argument to {@link Integer},
     * causing a {@link ClassCastException} when the argument is not an {@code Integer}.
     */
    private static final class BadEqualsCasting {

        @Override
        public boolean equals(Object o) {
            // Force a ClassCastException for non‑Integer arguments
            // will throw ClassCastException if o is not Integer
            Integer i = (Integer) o;
            return i == 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instances for each test to avoid cross‑test interference
        standAloneList = new ConcurrentList<>();
        backingList = new ArrayList<>();
        wrappedList = new ConcurrentList<>(backingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the lists – not strictly necessary but keeps intent clear
        standAloneList.clear();
        backingList.clear();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// The list contains the string "apple"
        Arguments.of("List contains \"apple\" – should return true", (Consumer<ConcurrentList<Object>>) l -> l.add("apple"), "apple", true), // The list does NOT contain the string "banana"
        Arguments.of("List does not contain \"banana\" – should return false", (Consumer<ConcurrentList<Object>>) l -> {
            l.add("apple");
            l.add("cherry");
        }, "banana", false), // The list was populated with a null element; contains(null) should return true
        Arguments.of("List contains null element – contains(null) should be true", (Consumer<ConcurrentList<Object>>) l -> {
            l.add(null);
            l.add("foo");
        }, null, true), // The list has no null entries; contains(null) should return false
        Arguments.of("List without null – contains(null) should be false", (Consumer<ConcurrentList<Object>>) l -> {
            l.add("a");
            l.add("b");
        }, null, false), // The list is empty; any call to contains(Object) must return false
        Arguments.of("Empty list – contains(\"any\") should be false", (Consumer<ConcurrentList<Object>>) ConcurrentList::clear, "any", false), // List contains only strings; searching for an Integer should return false
        Arguments.of("List of strings – searching for Integer 123 should be false", (Consumer<ConcurrentList<Object>>) l -> {
            l.add("one");
            l.add("two");
        }, 123, false), // Case‑sensitivity test
        Arguments.of("Case‑sensitivity – list has \"apple\" but not \"APPLE\"", (Consumer<ConcurrentList<Object>>) l -> l.add("apple"), "APPLE", false));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// Internal list is forcibly set to null via reflection; NPE expected
        Arguments.of("Internal backing list is null – NullPointerException expected", (Consumer<ConcurrentList<Object>>) ConcurrentList_contains_Test::nullifyInternalList, "anyValue", NullPointerException.class), // BadEquals throws IllegalStateException from its equals()
        Arguments.of("BadEquals throws IllegalStateException – exception should propagate", (Consumer<ConcurrentList<Object>>) l -> {
            l.add("dummy");
        }, new BadEquals(), IllegalStateException.class), // BadEqualsCasting causes ClassCastException
        Arguments.of("BadEqualsCasting causes ClassCastException – exception should propagate", (Consumer<ConcurrentList<Object>>) l -> {
            l.add("stringElement");
        }, new BadEqualsCasting(), ClassCastException.class), // Internal list null and argument null – still NPE
        Arguments.of("Both internal list and argument are null – NullPointerException expected", (Consumer<ConcurrentList<Object>>) ConcurrentList_contains_Test::nullifyInternalList, null, NullPointerException.class));
    }

    /**
     * Helper that uses reflection to set the private {@code list} field of {@link ConcurrentList}
     * to {@code null}. This simulates a corrupted internal state.
     */
    private static void nullifyInternalList(ConcurrentList<Object> cl) {
        try {
            Field f = ConcurrentList.class.getDeclaredField("list");
            f.setAccessible(true);
            f.set(cl, null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to nullify internal list via reflection", e);
        }
    }

    @Test
    void containsReturnsFalseWhenListIsEmpty() {
        assertTrue(standAloneList.isEmpty(), "pre‑condition: list must be empty");
        assertFalse(standAloneList.contains(42), "empty list must not contain any element");
    }

    @Test
    void containsFindsExistingElement() {
        standAloneList.add(10);
        standAloneList.add(20);
        standAloneList.add(30);
        assertTrue(standAloneList.contains(20), "list should contain the added element");
        assertFalse(standAloneList.contains(99), "list should not contain a non‑added element");
    }

    @Test
    void containsHandlesNullElements() {
        // ArrayList (the default backing list) permits null values
        standAloneList.add(null);
        standAloneList.add(1);
        assertTrue(standAloneList.contains(null), "list should report containing null");
        assertTrue(standAloneList.contains(1), "list should report containing 1");
        assertFalse(standAloneList.contains(2), "list should not report containing 2");
    }

    @Test
    void containsWorksWhenWrappingExistingList() {
        // populate the backing list directly
        backingList.add(5);
        backingList.add(15);
        backingList.add(25);
        // wrappedList shares the same underlying storage
        assertTrue(wrappedList.contains(15), "wrapped list must see elements added to the backing list");
        assertFalse(wrappedList.contains(100), "wrapped list must correctly report missing elements");
    }

    @Test
    void containsIsThreadSafeUnderConcurrentModification() throws InterruptedException, ExecutionException {
        final int threadCount = 8;
        // total 2000 elements
        final int perThreadAdds = 250;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();
        // Each task adds a distinct range of numbers and then checks for a few of them
        for (int t = 0; t < threadCount; t++) {
            final int start = t * perThreadAdds;
            tasks.add(() -> {
                for (int i = start; i < start + perThreadAdds; i++) {
                    standAloneList.add(i);
                }
                // spot‑check a few values that should now be present
                assertTrue(standAloneList.contains(start), "value added by this thread must be visible");
                assertTrue(standAloneList.contains(start + perThreadAdds - 1), "last value added by this thread must be visible");
                return null;
            });
        }
        // Submit and await completion
        List<Future<Void>> futures = executor.invokeAll(tasks);
        for (Future<Void> f : futures) {
            // propagate any assertion failures
            f.get();
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "executor should terminate promptly");
        // Global verification after all threads finished
        int expectedSize = threadCount * perThreadAdds;
        assertEquals(expectedSize, standAloneList.size(), "list size must match total number of added elements");
        // Verify a few random elements from different threads
        assertTrue(standAloneList.contains(0), "first element must be present");
        assertTrue(standAloneList.contains(expectedSize - 1), "last element must be present");
        assertFalse(standAloneList.contains(-1), "negative value must not be present");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicFunctionalityProvider")
    void containsBasicFunctionality(String description, Consumer<ConcurrentList<Object>> setup, Object query, boolean expected) {
        ConcurrentList<Object> list = new ConcurrentList<>();
        setup.accept(list);
        assertEquals(expected, list.contains(query), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenariosProvider")
    void containsExceptionScenarios(String description, Consumer<ConcurrentList<Object>> setup, Object query, Class<? extends Throwable> expectedException) {
        ConcurrentList<Object> list = new ConcurrentList<>();
        setup.accept(list);
        assertThrows(expectedException, () -> list.contains(query), description);
    }
}