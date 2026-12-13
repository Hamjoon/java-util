package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_indexOf_Test {

    /**
     * The list under test – a fresh instance for every test method.
     */
    private List<Integer> list;

    /**
     * A list that is wrapped by {@link ConcurrentList} to verify the constructor that receives a List.
     */
    private List<String> wrappedStringList;

    /**
     * Simple value object used in the custom‑object test case.
     * Equality is based solely on the {@code id} field.
     */
    private static final class TestKey {

        private final int id;

        TestKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof TestKey))
                return false;
            TestKey other = (TestKey) o;
            return this.id == other.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "TestKey{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default empty list for the integer tests.
        list = new ConcurrentList<>();
        // Prepare a pre‑populated list that will be wrapped by the second constructor.
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        wrappedStringList = new ConcurrentList<>(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy.
        list = null;
        wrappedStringList = null;
    }

    /**
     * Provides arguments for {@link #indexOf_branchCoverage(String, List, Object, int)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>description – used only for readability in the test name</li>
     *   <li>initial list content</li>
     *   <li>search object</li>
     *   <li>expected index result</li>
     * </ul>
     */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// List contains the element "alpha" at index 0.
        arguments("alpha present", Arrays.asList("alpha", "beta", "beta", "delta"), "alpha", 0), // Duplicate "beta" at indices 2 and 4 (here we use indices 1 and 2 for simplicity).
        arguments("beta duplicate", Arrays.asList("x", "beta", "beta", "y"), "beta", 1), // "gamma" not present.
        arguments("gamma absent", Arrays.asList("alpha", "beta", "delta"), "gamma", -1), // Null element at index 3.
        arguments("null present", Arrays.asList("a", "b", "c", null, "e"), null, 3), // Empty list, searching for null.
        arguments("empty list null", Collections.emptyList(), null, -1), // Empty list, searching for any value.
        arguments("empty list any", Collections.emptyList(), "delta", -1), // Type mismatch: list of Strings, search for Integer.
        arguments("type mismatch", Arrays.asList("one", "two", "three"), 123, -1));
    }

    private static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(// Search last element "epsilon".
        arguments("last element epsilon", Arrays.asList("alpha", "beta", "gamma", "delta", "epsilon"), "epsilon", 4), // Duplicate "zeta" at indices 1 and 3.
        arguments("duplicate zeta", Arrays.asList("x", "zeta", "y", "zeta", "w"), "zeta", 1), // Multiple nulls, first at index 0.
        arguments("multiple nulls", Arrays.asList(null, "a", null, "b", null), null, 0), // Custom objects with equal id.
        arguments("custom TestKey equality", createTestKeyList(), new TestKey(10), 2), // Long vs Integer – should not match.
        arguments("numeric type mismatch", Arrays.asList(1, 2, 3, 4), 5L, -1), // After removal, shifted index.
        arguments("shifted after removal", createShiftedList(), "kappa", 1));
    }

    /**
     * Helper that creates a list of {@link TestKey} objects where the element with id 10
     * is at index 2.
     */
    private static List<TestKey> createTestKeyList() {
        return Arrays.asList(new TestKey(5), new TestKey(7), // index 2 – should match when searching with new TestKey(10)
        new TestKey(10), new TestKey(12));
    }

    /**
     * Helper that creates the list ["theta","iota","kappa"], removes the element at index 0,
     * and returns the resulting list ["iota","kappa"].
     */
    private static List<String> createShiftedList() {
        List<String> list = new ArrayList<>(Arrays.asList("theta", "iota", "kappa"));
        // now ["iota","kappa"]
        list.remove(0);
        return list;
    }

    @Test
    void indexOf_existingElement_returnsCorrectIndex() {
        list.addAll(Arrays.asList(10, 20, 30, 40));
        assertEquals(0, list.indexOf(10), "First element should be at index 0");
        assertEquals(2, list.indexOf(30), "Element 30 should be at index 2");
        assertEquals(3, list.indexOf(40), "Last element should be at index 3");
    }

    @Test
    void indexOf_nonExistingElement_returnsMinusOne() {
        list.addAll(Arrays.asList(5, 15, 25));
        assertEquals(-1, list.indexOf(100), "Element not present must return -1");
        assertEquals(-1, list.indexOf(null), "Null not present must return -1");
    }

    @Test
    void indexOf_nullElement_whenPresent_returnsIndex() {
        List<String> stringList = new ConcurrentList<>();
        stringList.add("first");
        stringList.add(null);
        stringList.add("last");
        assertEquals(1, stringList.indexOf(null), "Null element should be found at index 1");
    }

    @Test
    void indexOf_usingWrappedListConstructor_behavesIdentically() {
        // The wrapped list already contains three elements.
        assertEquals(0, wrappedStringList.indexOf("alpha"));
        assertEquals(1, wrappedStringList.indexOf("beta"));
        assertEquals(2, wrappedStringList.indexOf("gamma"));
        assertEquals(-1, wrappedStringList.indexOf("delta"));
    }

    @Test
    void indexOf_afterConcurrentModifications_reflectsCurrentState() throws InterruptedException {
        // Populate the list with a known sequence.
        for (int i = 0; i < 50; i++) {
            list.add(i);
        }
        // Remove a few elements concurrently.
        Thread remover = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                list.remove(Integer.valueOf(i));
            }
        });
        remover.start();
        remover.join();
        // After removal, the first element should be 10.
        assertEquals(0, list.indexOf(10), "After removals, element 10 should be at index 0");
        assertEquals(-1, list.indexOf(5), "Removed element should no longer be found");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("branchCoverageProvider")
    void indexOf_branchCoverage(String description, List<String> initial, Object search, int expected) {
        List<String> concurrent = new ConcurrentList<>(new ArrayList<>(initial));
        assertEquals(expected, concurrent.indexOf(search), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalScenariosProvider")
    void indexOf_additionalScenarios(String description, List<?> initial, Object search, int expected) {
        // The generic type of ConcurrentList is inferred from the initial list content.
        List<Object> concurrent = new ConcurrentList<>(new ArrayList<>(initial));
        assertEquals(expected, concurrent.indexOf(search), description);
    }

    @Test
    void indexOf_nullBackingList_throwsNullPointerException() {
        // Construct ConcurrentList with a null backing list.
        ConcurrentList<String> cl = new ConcurrentList<>(null);
        assertThrows(NullPointerException.class, () -> cl.indexOf("anyValue"), "Calling indexOf on a ConcurrentList with a null backing list should throw NPE");
    }

    @Test
    void indexOf_backingListThrowsRuntimeException_propagates() {
        // Mock a List that throws RuntimeException from indexOf.
        @SuppressWarnings("unchecked")
        List<String> mock = Mockito.mock(List.class);
        Mockito.when(mock.indexOf(Mockito.any())).thenThrow(new RuntimeException("deliberate"));
        ConcurrentList<String> cl = new ConcurrentList<>(mock);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cl.indexOf("trigger"));
        assertEquals("deliberate", ex.getMessage());
    }

    @Test
    void indexOf_backingListThrowsUnsupportedOperationException_propagates() {
        // Mock a List that throws UnsupportedOperationException from indexOf.
        @SuppressWarnings("unchecked")
        List<String> mock = Mockito.mock(List.class);
        Mockito.when(mock.indexOf(Mockito.any())).thenThrow(new UnsupportedOperationException("unsupported"));
        ConcurrentList<String> cl = new ConcurrentList<>(mock);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> cl.indexOf("unsupported"));
        assertEquals("unsupported", ex.getMessage());
    }
}
