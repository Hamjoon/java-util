package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static com.cedarsoftware.util.DeepEquals.deepEquals;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_add_2_Test {

    private ConcurrentList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh list containing a known sequence
        list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary
        list = null;
    }

    /**
     * Provides a matrix of valid {@code add(int, E)} scenarios.
     *
     * Each argument consists of:
     * <ul>
     *   <li>initial elements to pre‑populate the list</li>
     *   <li>index at which to insert</li>
     *   <li>element to insert (may be {@code null})</li>
     *   <li>expected list content after the operation</li>
     * </ul>
     */
    private static Stream<Arguments> validScenariosProvider() {
        return Stream.of(// 1) empty list, add at 0
        Arguments.of(Collections.emptyList(), 0, "first", List.of("first")), // 2) list ["first","second"], add at end (index == size)
        Arguments.of(List.of("first", "second"), 2, "third", List.of("first", "second", "third")), // 3) same initial list, insert in the middle
        Arguments.of(List.of("first", "second"), 1, "middle", List.of("first", "middle", "second")), // 4) empty list, add a null element
        Arguments.of(Collections.emptyList(), 0, null, List.of((String) null)));
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(// negative index on empty list
        Arguments.of(Collections.emptyList(), -1, "negativeIndex"), // index > size when size == 2
        Arguments.of(List.of("a", "b"), 5, "beyondSize"));
    }

    private static Stream<Arguments> additionalExceptionScenariosProvider() {
        return Stream.of(// index 1 on empty list (size == 0)
        Arguments.of(Collections.emptyList(), 1, "any"), // Integer.MAX_VALUE on empty list
        Arguments.of(Collections.emptyList(), Integer.MAX_VALUE, "maxInt"), // large negative index
        Arguments.of(Collections.emptyList(), -100, "negativeLarge"));
    }

    @Test
    void testAddAtStart() {
        // Insert at the beginning (index 0)
        list.add(0, 0);
        List<Integer> expected = Arrays.asList(0, 1, 2, 3, 4);
        assertTrue(deepEquals(expected, list), "List should reflect element added at start");
    }

    @Test
    void testAddAtMiddle() {
        // Insert in the middle (index 2)
        list.add(2, 99);
        List<Integer> expected = Arrays.asList(1, 2, 99, 3, 4);
        assertTrue(deepEquals(expected, list), "List should reflect element added in the middle");
    }

    @Test
    void testAddAtEnd() {
        // Insert at the end (current size is 4, so index 4)
        list.add(4, 5);
        List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
        assertTrue(deepEquals(expected, list), "List should reflect element added at the end");
    }

    @Test
    void testAddWithInvalidIndexThrows() {
        // Index greater than size should throw IndexOutOfBoundsException
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(10, 42), "Adding with an out‑of‑range index must throw IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "Valid add: initial={0}, index={1}, element={2}")
    @MethodSource("validScenariosProvider")
    void testAddValidScenarios(List<String> initial, int index, String element, List<String> expected) {
        ConcurrentList<String> localList = new ConcurrentList<>();
        localList.addAll(initial);
        // operation under test
        localList.add(index, element);
        assertTrue(deepEquals(expected, localList), () -> "After add, list should be " + expected + " but was " + localList);
    }

    @ParameterizedTest(name = "Exception add: initial={0}, index={1}, element={2}")
    @MethodSource("exceptionScenariosProvider")
    void testAddThrowsIndexOutOfBounds(List<String> initial, int index, String element) {
        ConcurrentList<String> localList = new ConcurrentList<>();
        localList.addAll(initial);
        assertThrows(IndexOutOfBoundsException.class, () -> localList.add(index, element), "Adding with index " + index + " should throw IndexOutOfBoundsException");
    }

    @Test
    void testAddAfterClear() {
        // start with a pre‑populated list, clear it, then add an element at index 0
        ConcurrentList<String> localList = new ConcurrentList<>();
        localList.addAll(List.of("x", "y", "z"));
        localList.clear();
        localList.add(0, "c");
        List<String> expected = List.of("c");
        assertTrue(deepEquals(expected, localList), () -> "List after clear and add should be " + expected + " but was " + localList);
        assertEquals(1, localList.size(), "Size should be 1 after adding to a cleared list");
    }

    @Test
    void testMultipleSequentialAdds() {
        // start with an empty list and perform three adds, checking after each step
        ConcurrentList<String> localList = new ConcurrentList<>();
        // 1) first insertion at index 0
        localList.add(0, "first");
        assertTrue(deepEquals(List.of("first"), localList), "After first add, list should be [first]");
        // 2) second insertion at the end (index == size)
        localList.add(1, "second");
        assertTrue(deepEquals(List.of("first", "second"), localList), "After second add, list should be [first, second]");
        // 3) third insertion in the middle
        localList.add(1, "middle");
        assertTrue(deepEquals(List.of("first", "middle", "second"), localList), "After third add, list should be [first, middle, second]");
        assertEquals(3, localList.size(), "Final size should be 3 after three sequential adds");
    }

    @Test
    void testAddComplexObjectReference() {
        Object complex = new Object();
        ConcurrentList<Object> localList = new ConcurrentList<>();
        localList.add(0, complex);
        assertEquals(1, localList.size(), "Size should be 1 after adding the complex object");
        assertSame(complex, localList.get(0), "The stored object must be the exact same instance");
    }

    @ParameterizedTest(name = "Additional exception add: index={1}, element={2}")
    @MethodSource("additionalExceptionScenariosProvider")
    void testAddAdditionalExceptions(List<String> initial, int index, String element) {
        ConcurrentList<String> localList = new ConcurrentList<>();
        localList.addAll(initial);
        assertThrows(IndexOutOfBoundsException.class, () -> localList.add(index, element), "Adding with index " + index + " should throw IndexOutOfBoundsException");
    }
}
