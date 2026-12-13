package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_set_Test {

    /**
     * The list used for the majority of the tests – a real ConcurrentList backed by an ArrayList.
     */
    private ConcurrentList<Integer> realList;

    /**
     * Helper POJO used for the “custom object” test case.
     */
    static final class Point {

        final int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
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

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test to guarantee isolation.
        realList = new ConcurrentList<>();
    }

    private static Stream<Arguments> successfulSetProvider() {
        return Stream.of(// Replace element at index 0
        Arguments.of(0, "X", List.of("A", "B", "C"), "A", List.of("X", "B", "C")), // Replace element at last valid index (2)
        Arguments.of(2, "Z", List.of("A", "B", "C"), "C", List.of("A", "B", "Z")), // Set a null element at index 1
        Arguments.of(1, null, List.of("A", "B", "C"), "B", List.of("A", null, "C")), // Replace with the same element (no change)
        Arguments.of(1, "B", List.of("A", "B", "C"), "B", List.of("A", "B", "C")), // Single‑element list replacement
        Arguments.of(0, "Y", List.of("X"), "X", List.of("Y")), // Set null on existing null (no change)
        Arguments.of(0, null, List.of(null, "A"), null, List.of(null, "A")), // Duplicate elements – replace second 'A' with 'C'
        Arguments.of(1, "C", List.of("A", "A", "B"), "A", List.of("A", "C", "B")));
    }

    private static Stream<Arguments> exceptionSetProvider() {
        return Stream.of(// negative index
        Arguments.of(-1, "Y", List.of("A", "B", "C"), IndexOutOfBoundsException.class), // index equal to size (out of range)
        Arguments.of(3, "Y", List.of("A", "B", "C"), IndexOutOfBoundsException.class), // empty list – any index invalid
        Arguments.of(0, "Y", List.of(), IndexOutOfBoundsException.class), // large out‑of‑bounds index
        Arguments.of(1000, "Z", List.of("A", "B"), IndexOutOfBoundsException.class), // Integer.MAX_VALUE index
        Arguments.of(Integer.MAX_VALUE, "Y", List.of("A", "B"), IndexOutOfBoundsException.class));
    }

    @Test
    void set_ReplacesElementAndReturnsPrevious() {
        // given
        realList.addAll(Arrays.asList(10, 20, 30));
        // when
        Integer previous = realList.set(1, 99);
        // then
        assertEquals(20, previous, "set should return the element that was previously at the index");
        assertEquals(99, realList.get(1), "element at index 1 should be replaced with the new value");
        assertEquals(3, realList.size(), "size must stay unchanged after set");
    }

    @Test
    void set_NullElementIsAccepted() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3));
        // when
        Integer previous = realList.set(0, null);
        // then
        assertEquals(1, previous, "previous value should be returned even when new value is null");
        assertNull(realList.get(0), "the element at index 0 should now be null");
        assertEquals(3, realList.size(), "size must stay unchanged after setting null");
    }

    @Test
    void set_IndexOutOfBounds_ThrowsException() {
        // given
        realList.addAll(Arrays.asList(5));
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> realList.set(5, 100), "setting an element at an index beyond the list size must throw IndexOutOfBoundsException");
    }

    @Test
    void set_DelegatesToUnderlyingListWhenWrapped(@Mock List<Integer> mockUnderlying) {
        // given
        // Configure the mock to behave like a normal list for the set operation.
        when(mockUnderlying.set(2, 42)).thenReturn(7);
        // The mock does not need to implement other methods for this test.
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(mockUnderlying);
        // when
        Integer returned = wrapper.set(2, 42);
        // then
        assertEquals(7, returned, "wrapper should return whatever the underlying list returns");
        verify(mockUnderlying, times(1)).set(2, 42);
    }

    @Test
    void constructor_NullList_ThrowsIllegalArgumentException() {
        // given / when / then
        assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<Integer>(null), "Passing a null List to the constructor must result in IllegalArgumentException");
    }

    @ParameterizedTest(name = "{index}: set({0}, {1}) on [{2}] returns {3}")
    @MethodSource("successfulSetProvider")
    void set_SuccessfulOperations(int index, String newElement, List<String> initial, String expectedPrevious, List<String> expectedResult) {
        // initialise the list with the supplied initial values
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(initial);
        // perform the set operation
        String previous = list.set(index, newElement);
        // verify returned element and final state
        assertEquals(expectedPrevious, previous, "set should return the element that was previously at the index");
        assertEquals(expectedResult, list, "list content after set should match expected result");
        assertEquals(initial.size(), list.size(), "size must remain unchanged after set");
    }

    @ParameterizedTest(name = "{index}: set({0}, {1}) on [{2}] throws {3}")
    @MethodSource("exceptionSetProvider")
    void set_ExceptionCases(int index, String element, List<String> initial, Class<? extends Throwable> expectedException) {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(initial);
        assertThrows(expectedException, () -> list.set(index, element), "Expected " + expectedException.getSimpleName() + " for index " + index);
    }

    @Test
    void set_WithCustomObject_ReturnsPreviousAndUpdatesList() {
        // given – list of Point objects
        ConcurrentList<Point> pointList = new ConcurrentList<>();
        pointList.addAll(List.of(new Point(1, 1), new Point(3, 3)));
        // when
        Point previous = pointList.set(0, new Point(2, 2));
        // then
        assertEquals(new Point(1, 1), previous, "set should return the previous Point object");
        assertEquals(List.of(new Point(2, 2), new Point(3, 3)), pointList, "list should contain the new Point at index 0");
        assertEquals(2, pointList.size(), "size must stay unchanged after set");
    }
}