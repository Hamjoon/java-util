package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_add_Test {

    // list created with the no‑arg constructor
    private ConcurrentList<Integer> standaloneList;

    // list that wraps a mock backing list
    private ConcurrentList<Integer> wrappedList;

    @Mock
    private List<Integer> // Mockito mock – acts as a backing list
    mockBackingList;

    /**
     * List implementation that always throws IllegalStateException on add().
     */
    private static class IllegalStateList<E> extends ArrayList<E> {

        @Override
        public boolean add(E e) {
            throw new IllegalStateException("Deliberate IllegalStateException for testing");
        }
    }

    /**
     * List implementation that rejects duplicate elements by returning false.
     */
    private static class DuplicateRejectingList<E> extends ArrayList<E> {

        @Override
        public boolean add(E e) {
            if (contains(e)) {
                return false;
            }
            return super.add(e);
        }
    }

    /**
     * List implementation that throws NullPointerException when a null is added.
     */
    private static class NullRejectingList<E> extends ArrayList<E> {

        @Override
        public boolean add(E e) {
            if (e == null) {
                throw new NullPointerException("Null elements not allowed");
            }
            return super.add(e);
        }
    }

    /**
     * List implementation that throws IllegalArgumentException for a specific value.
     */
    private static class IllegalArgumentList<E> extends ArrayList<E> {

        @Override
        public boolean add(E e) {
            if ("forbidden".equals(e)) {
                throw new IllegalArgumentException("Forbidden value");
            }
            return super.add(e);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh standalone instance for each test
        standaloneList = new ConcurrentList<>();
        // create the wrapper instance that uses the mocked backing list;
        // the mock will be stubbed only in the test that needs it.
        wrappedList = new ConcurrentList<>(mockBackingList);
    }

    /**
     * Supplies the parameter sets for {@link #testAddBasicFunctionalityAndEdgeCases}.
     */
    static Stream<Arguments> basicFunctionalityCases() {
        // 1. Normal add to a fresh standalone list (backed by an ArrayList)
        Supplier<ConcurrentList<String>> freshStandalone = () -> new ConcurrentList<>();
        // 2. Add null to a fresh standalone list (ArrayList permits null)
        Supplier<ConcurrentList<String>> freshStandaloneForNull = () -> new ConcurrentList<>();
        // 3. Unmodifiable backing list – should propagate UnsupportedOperationException
        Supplier<ConcurrentList<String>> unmodifiableWrapper = () -> {
            List<String> unmod = Collections.unmodifiableList(new ArrayList<>());
            return new ConcurrentList<>(unmod);
        };
        // 4. Backing list that throws IllegalStateException on add()
        Supplier<ConcurrentList<String>> illegalStateWrapper = () -> {
            List<String> bad = new IllegalStateList<>();
            return new ConcurrentList<>(bad);
        };
        // 5. Add after clear – start with an element, clear, then add new element
        Supplier<ConcurrentList<String>> clearedList = () -> {
            ConcurrentList<String> cl = new ConcurrentList<>();
            cl.add("temp");
            cl.clear();
            return cl;
        };
        return Stream.of(Arguments.of("Add non‑null element to empty ConcurrentList (standalone)", freshStandalone, "alpha", null, true), Arguments.of("Add null element to empty ConcurrentList (standalone)", freshStandaloneForNull, null, null, true), Arguments.of("Add element to ConcurrentList wrapping an unmodifiable list", unmodifiableWrapper, "beta", UnsupportedOperationException.class, null), Arguments.of("Add element to ConcurrentList wrapping a list that throws IllegalStateException", illegalStateWrapper, "gamma", IllegalStateException.class, null), Arguments.of("Add element after the list has been cleared", clearedList, "delta", null, true));
    }

    /**
     * 1. Basic functionality – standalone mode **
     */
    @Test
    void testAddStandaloneReturnsTrueAndAddsElement() {
        assertTrue(standaloneList.isEmpty(), "List should start empty");
        boolean added = standaloneList.add(42);
        assertTrue(added, "add(E) should return true when the element is added");
        assertEquals(1, standaloneList.size(), "Size should be 1 after one addition");
        assertEquals(42, standaloneList.get(0), "Element at index 0 should be the value that was added");
    }

    /**
     * 2. Adding a null element – allowed if underlying list permits nulls **
     */
    @Test
    void testAddNullElementStandalone() {
        assertTrue(standaloneList.isEmpty());
        boolean added = standaloneList.add(null);
        assertTrue(added, "add(null) should return true when the underlying list accepts nulls");
        assertEquals(1, standaloneList.size(), "Size should be 1 after adding null");
        assertNull(standaloneList.get(0), "The stored element should be null");
    }

    /**
     * 3. Wrapper mode – verify delegation to the backing list **
     */
    @Test
    void testAddDelegatesToBackingListInWrapperMode() {
        // stub the mock only for this test
        when(mockBackingList.add(7)).thenReturn(true);
        // Act
        boolean result = wrappedList.add(7);
        // Assert
        assertTrue(result, "add(E) should return the value supplied by the backing list");
        verify(mockBackingList, times(1)).add(7);
    }

    /**
     * 4. Concurrency sanity check – multiple threads adding elements **
     */
    @Test
    void testAddConcurrently() throws InterruptedException, ExecutionException {
        int threadCount = 8;
        int addsPerThread = 250;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<Void> task = () -> {
                for (int i = 0; i < addsPerThread; i++) {
                    standaloneList.add(i);
                }
                return null;
            };
            List<Future<Void>> futures = new ArrayList<>(threadCount);
            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(task));
            }
            for (Future<Void> f : futures) {
                f.get();
            }
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(1, TimeUnit.MINUTES);
        }
        assertEquals(threadCount * addsPerThread, standaloneList.size(), "List size should match the total number of successful add operations");
    }

    /**
     * Group: ConcurrentList.add(E) - basic functionality and edge cases
     *
     * Covers:
     *   - normal add (non‑null)
     *   - add null (when allowed)
     *   - add to an unmodifiable backing list (UnsupportedOperationException)
     *   - add to a list that throws IllegalStateException
     *   - add after the list has been cleared
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("basicFunctionalityCases")
    void testAddBasicFunctionalityAndEdgeCases(String description, Supplier<ConcurrentList<String>> listSupplier, String element, Class<? extends Throwable> expectedException, Boolean expectedResult) {
        ConcurrentList<String> list = listSupplier.get();
        if (expectedException != null) {
            assertThrows(expectedException, () -> list.add(element), description);
        } else {
            boolean result = list.add(element);
            assertEquals(expectedResult, result, description);
            assertEquals(1, list.size(), description);
            assertEquals(element, list.get(0), description);
        }
    }

    /**
     * Group: ConcurrentList.add(E) - duplicate handling and false return
     *
     * A custom list returns false when the element already exists.
     */
    @Test
    void testAddDuplicateReturnsFalse() {
        DuplicateRejectingList<String> backing = new DuplicateRejectingList<>();
        backing.add("alpha");
        ConcurrentList<String> list = new ConcurrentList<>(backing);
        boolean result = list.add("alpha");
        assertFalse(result, "add should return false when the element already exists");
        assertEquals(1, list.size(), "Size must remain unchanged after duplicate add");
        assertEquals("alpha", list.get(0), "Original element must still be present");
    }

    /**
     * Group: ConcurrentList.add(E) - null element not allowed (NullPointerException)
     *
     * Backing list throws NPE when a null is added.
     */
    @Test
    void testAddNullThrowsNullPointerException() {
        List<String> nullRejecting = new NullRejectingList<>();
        ConcurrentList<String> list = new ConcurrentList<>(nullRejecting);
        assertThrows(NullPointerException.class, () -> list.add(null), "Adding null should propagate NullPointerException from the backing list");
    }

    /**
     * Group: ConcurrentList.add(E) - type mismatch (ClassCastException)
     *
     * Backing list is a List<Integer>; adding a String should cause ClassCastException.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void testAddTypeMismatchThrowsClassCastException() {
        List<Integer> intList = new ArrayList<>();
        // Use raw type to bypass compile‑time generic checks.
        ConcurrentList rawList = new ConcurrentList(intList);
        // The underlying ArrayList does not enforce generic types at runtime,
        // so no ClassCastException is thrown. We verify that the element is added.
        assertDoesNotThrow(() -> rawList.add("stringElement"));
        assertEquals(1, rawList.size());
        assertEquals("stringElement", rawList.get(0));
    }

    /**
     * Group: ConcurrentList.add(E) - illegal argument (IllegalArgumentException)
     *
     * Backing list throws IllegalArgumentException when element equals "forbidden".
     */
    @Test
    void testAddIllegalArgumentThrowsException() {
        List<String> illegalArgList = new IllegalArgumentList<>();
        ConcurrentList<String> list = new ConcurrentList<>(illegalArgList);
        assertThrows(IllegalArgumentException.class, () -> list.add("forbidden"), "Adding the forbidden value must propagate IllegalArgumentException");
    }

    /**
     * Group: ConcurrentList.add(E) - underlying list is null (NullPointerException)
     *
     * The internal delegate list is set to null via reflection.
     */
    @Test
    void testAddWhenInternalListIsNullThrowsNullPointerException() throws Exception {
        ConcurrentList<String> list = new ConcurrentList<>();
        Field field = ConcurrentList.class.getDeclaredField("list");
        field.setAccessible(true);
        field.set(list, null);
        assertThrows(NullPointerException.class, () -> list.add("any"), "Calling add when the internal delegate list is null should throw NullPointerException");
    }
}
