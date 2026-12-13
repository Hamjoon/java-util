package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_lastIndexOf_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentList<String> list;

    /**
     * Instance under test – wrapper mode (uses an external list).
     */
    private ConcurrentList<String> wrappedList;

    /**
     * Helper class used in a few test cases to verify that {@code lastIndexOf}
     * relies on {@code equals()} rather than object identity.
     */
    private static class Point {

        final int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return this.x == p.x && this.y == p.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "Point(" + x + "," + y + ")";
        }
    }

    /**
     * An object whose {@code equals} method always returns {@code true}.
     * Used to test that the search stops at the last matching index.
     */
    private static class AlwaysTrue {

        @Override
        public boolean equals(Object obj) {
            return true;
        }

        @Override
        public int hashCode() {
            // arbitrary
            return 42;
        }

        @Override
        public String toString() {
            return "AlwaysTrue";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone mode (the list creates its own internal ArrayList)
        list = new ConcurrentList<>();
        // Wrapper mode – we supply a pre‑populated LinkedList to verify that
        // the constructor works correctly and that lastIndexOf delegates to it.
        List<String> backing = new LinkedList<>();
        backing.add("alpha");
        backing.add("beta");
        backing.add("gamma");
        backing.add("beta");
        wrappedList = new ConcurrentList<>(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no test accidentally re‑uses state.
        list = null;
        wrappedList = null;
    }

    /**
     * Supplies arguments for the "basic and edge cases" group.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a {@link List} representing the initial contents of the ConcurrentList</li>
     *   <li>the search object</li>
     *   <li>the expected index</li>
     *   <li>a description (used as the test's display name)</li>
     * </ul>
     */
    private static Stream<Arguments> basicAndEdgeCasesProvider() {
        return Stream.of(// ["banana", "apple", "apple"] -> last "apple" at 2
        Arguments.of(List.of("banana", "apple", "apple"), "apple", 2, "List contains [\"banana\", \"apple\", \"apple\"]. Expect lastIndexOf(\"apple\") == 2"), // ["banana", "apple", "apple"] -> "orange" not present
        Arguments.of(List.of("banana", "apple", "apple"), "orange", -1, "List contains [\"banana\", \"apple\", \"apple\"]. Expect lastIndexOf(\"orange\") == -1"), // ["banana", null, "apple", null] -> last null at 3
        Arguments.of(Arrays.asList("banana", null, "apple", null), null, 3, "List contains [\"banana\", null, \"apple\", null]. Expect lastIndexOf(null) == 3"), // ["banana", "apple"] -> null not present
        Arguments.of(Arrays.asList("banana", "apple"), null, -1, "List contains [\"banana\", \"apple\"]. Expect lastIndexOf(null) == -1"), // ["single"] -> search "single"
        Arguments.of(List.of("single"), "single", 0, "Single‑element list. Expect lastIndexOf(\"single\") == 0"), // ["single"] -> absent element
        Arguments.of(List.of("single"), "absent", -1, "Single‑element list. Expect lastIndexOf(\"absent\") == -1"), // [] -> any search
        Arguments.of(Collections.emptyList(), "any", -1, "Empty list. Expect lastIndexOf(\"any\") == -1"), // ["dup", "x", "dup", "y", "dup"] -> last "dup" at 4
        Arguments.of(List.of("dup", "x", "dup", "y", "dup"), "dup", 4, "List contains [\"dup\", \"x\", \"dup\", \"y\", \"dup\"]. Expect lastIndexOf(\"dup\") == 4"));
    }

    /**
     * Supplies arguments for the "additional scenarios" group.
     */
    private static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(// ["apple", 42, "apple", 42] -> last 42 at 3
        Arguments.of(List.of("apple", 42, "apple", 42), 42, 3, "Mixed types list. Expect lastIndexOf(Integer 42) == 3"), // [Point(1,2), Point(3,4), Point(1,2)] -> last equal Point(1,2) at 2
        Arguments.of(List.of(new Point(1, 2), new Point(3, 4), new Point(1, 2)), new Point(1, 2), 2, "List of Points. Expect lastIndexOf(Point(1,2)) == 2"), // [true, false, true] -> last true at 2
        Arguments.of(List.of(true, false, true), true, 2, "Boolean list. Expect lastIndexOf(true) == 2"), // ["", "", ""] -> last empty string at 2
        Arguments.of(List.of("", "", ""), "", 2, "All empty strings. Expect lastIndexOf(\"\") == 2"), // [null, null, null] -> last null at 2
        Arguments.of(Arrays.asList(null, null, null), null, 2, "All nulls. Expect lastIndexOf(null) == 2"), // [AlwaysTrue, AlwaysTrue] -> searching with new AlwaysTrue returns last index 1
        Arguments.of(List.of(new AlwaysTrue(), new AlwaysTrue()), new AlwaysTrue(), 1, "AlwaysTrue objects. Expect lastIndexOf(new AlwaysTrue()) == 1"), // [Integer 5, Integer 5] -> searching with Long 5 returns -1
        Arguments.of(List.of(Integer.valueOf(5), Integer.valueOf(5)), Long.valueOf(5), -1, "Type mismatch (Long vs Integer). Expect lastIndexOf(Long 5) == -1"), // ["a", null, "a", null] -> last "a" at 2
        Arguments.of(Arrays.asList("a", null, "a", null), "a", 2, "List with nulls interleaved. Expect lastIndexOf(\"a\") == 2"));
    }

    @Test
    void testLastIndexOf_ElementPresentMultipleTimes() {
        list.add("x");
        list.add("y");
        list.add("z");
        // duplicate
        list.add("y");
        // The last occurrence of "y" is at index 3
        assertEquals(3, list.lastIndexOf("y"), "lastIndexOf should return the index of the last matching element");
    }

    @Test
    void testLastIndexOf_ElementNotPresent() {
        list.addAll(List.of("a", "b", "c"));
        assertEquals(-1, list.lastIndexOf("d"), "lastIndexOf should return -1 when the element is not in the list");
    }

    @Test
    void testLastIndexOf_NullElementSupported() {
        // Underlying ArrayList permits nulls, so ConcurrentList should as well.
        list.add(null);
        list.add("notNull");
        list.add(null);
        // The last null is at index 2
        assertEquals(2, list.lastIndexOf(null), "lastIndexOf should correctly handle null elements");
    }

    @Test
    void testLastIndexOf_WrapperModeDelegatesCorrectly() {
        // The wrapped list already contains: ["alpha","beta","gamma","beta"]
        // The last index of "beta" should be 3
        assertEquals(3, wrappedList.lastIndexOf("beta"), "lastIndexOf must work correctly when the ConcurrentList wraps an external list");
    }

    @Test
    void testLastIndexOf_WrapperModeElementNotFound() {
        assertEquals(-1, wrappedList.lastIndexOf("delta"), "lastIndexOf should return -1 for missing elements even in wrapper mode");
    }

    @Test
    void testLastIndexOf_AfterModifications() {
        list.addAll(List.of("one", "two", "three", "two", "four"));
        // Remove the element at index 3 (the second "two")
        list.remove(3);
        // Now the last occurrence of "two" should be at index 1
        assertEquals(1, list.lastIndexOf("two"), "lastIndexOf must reflect list modifications performed before the call");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("basicAndEdgeCasesProvider")
    void testLastIndexOf_BasicAndEdgeCases(List<Object> initialData, Object search, int expected, String description) {
        // Use a ConcurrentList<Object> to allow mixed types (nulls, strings, etc.)
        ConcurrentList<Object> cl = new ConcurrentList<>();
        cl.addAll(initialData);
        assertEquals(expected, cl.lastIndexOf(search), () -> "Failed scenario: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("additionalScenariosProvider")
    void testLastIndexOf_AdditionalScenarios(List<Object> initialData, Object search, int expected, String description) {
        ConcurrentList<Object> cl = new ConcurrentList<>();
        cl.addAll(initialData);
        assertEquals(expected, cl.lastIndexOf(search), () -> "Failed scenario: " + description);
    }
}
