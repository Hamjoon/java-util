package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_getArraySubset_Test {

    /**
     * Simple POJO representing a person. Only {@code name} is used for
     * equality checks in the test; {@code equals} and {@code hashCode}
     * are overridden to make {@code assertArrayEquals} work correctly.
     */
    private static final class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        // Getters are not required for the test but kept for completeness.
        public String getName() {
            return name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return name != null ? name.equals(person.name) : person.name == null;
        }

        @Override
        public int hashCode() {
            return name != null ? name.hashCode() : 0;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "'}";
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSuccessCases() {
        return Stream.of(// Typical case: extract middle portion of an Integer array.
        arguments("Typical middle extraction", new Integer[] { 1, 2, 3, 4, 5 }, 1, 4, new Integer[] { 2, 3, 4 }), // Full copy: start at 0 and end at array length should return an equal array.
        arguments("Full array copy", new String[] { "a", "b", "c" }, 0, 3, new String[] { "a", "b", "c" }), // Empty subset when start equals end; result should be an empty array.
        arguments("Empty subset (start == end)", new Integer[] { 10, 20, 30 }, 2, 2, new Integer[] {}), // Original array is empty; subset of the whole (0,0) should also be empty.
        arguments("Empty source array", new Integer[] {}, 0, 0, new Integer[] {}), // Array containing null elements; subset should preserve nulls.
        arguments("Array with null elements", new Object[] { null, "a", null, "b" }, 0, 3, new Object[] { null, "a", null }), // Custom object array (Person) to verify generic handling.
        arguments("Custom object array", new Person[] { new Person("Alice"), new Person("Bob"), new Person("Carol") }, 1, 3, new Person[] { new Person("Bob"), new Person("Carol") }));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideExceptionCases() {
        return Stream.of(// Null source array must cause NullPointerException.
        arguments("Null source array", null, 0, 0, NullPointerException.class), // Negative start index should throw ArrayIndexOutOfBoundsException.
        arguments("Negative start index", new Integer[] { 1, 2, 3 }, -1, 2, ArrayIndexOutOfBoundsException.class), // End index beyond array length should throw ArrayIndexOutOfBoundsException.
        arguments("End index beyond length", new Character[] { 'a', 'b', 'c' }, 0, 5, ArrayIndexOutOfBoundsException.class), // Start greater than end should throw IllegalArgumentException.
        arguments("Start greater than end", new String[] { "x", "y", "z" }, 2, 1, IllegalArgumentException.class), // Start index greater than array length should throw ArrayIndexOutOfBoundsException.
        arguments("Start index beyond length", new Integer[] { 1, 2, 3 }, 4, 5, ArrayIndexOutOfBoundsException.class), // Negative end index should throw ArrayIndexOutOfBoundsException.
        arguments("Negative end index", new Integer[] { 1, 2, 3 }, 0, -1, ArrayIndexOutOfBoundsException.class));
    }

    @Test
    void shouldReturnCorrectSubsetForTypicalRange() {
        // given
        String[] source = new String[] { "alpha", "beta", "gamma", "delta" };
        int start = 1;
        int end = 3;
        // when
        String[] result = ArrayUtilities.getArraySubset(source, start, end);
        // then
        String[] expected = new String[] { "beta", "gamma" };
        assertArrayEquals(expected, result);
        // ensure a new array instance is created
        assertNotSame(source, result);
    }

    @Test
    void shouldReturnWholeArrayWhenRangeCoversAllElements() {
        // given
        Integer[] source = new Integer[] { 1, 2, 3, 4, 5 };
        // when
        Integer[] result = ArrayUtilities.getArraySubset(source, 0, source.length);
        // then
        assertArrayEquals(source, result);
        assertNotSame(source, result);
    }

    @Test
    void shouldReturnEmptyArrayWhenStartEqualsEnd() {
        // given
        Double[] source = new Double[] { 3.14, 2.71 };
        // when
        Double[] result = ArrayUtilities.getArraySubset(source, 1, 1);
        // then
        assertEquals(0, result.length);
    }

    @Test
    void shouldThrowArrayIndexOutOfBoundsExceptionForNegativeStart() {
        // given
        Long[] source = new Long[] { 10L, 20L, 30L };
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.getArraySubset(source, -1, 2));
    }

    @Test
    void shouldThrowArrayIndexOutOfBoundsExceptionForEndBeyondLength() {
        // given
        Character[] source = new Character[] { 'a', 'b', 'c' };
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.getArraySubset(source, 0, 5));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenStartGreaterThanEnd() {
        // given
        String[] source = new String[] { "x", "y", "z" };
        // when / then
        assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.getArraySubset(source, 2, 1));
    }

    @Test
    void shouldHandleNullArrayGracefully() {
        // given
        String[] source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ArrayUtilities.getArraySubset(source, 0, 1));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSuccessCases")
    void shouldReturnExpectedSubset(String description, Object[] source, int start, int end, Object[] expected) {
        // when
        Object[] result = ArrayUtilities.getArraySubset(source, start, end);
        // then
        assertArrayEquals(expected, result, "Subset does not match expected value");
        // ensure a new array instance is created (original must stay unchanged)
        assertNotSame(source, result, "Result should be a new array instance");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExceptionCases")
    void shouldThrowExpectedException(String description, Object[] source, int start, int end, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> ArrayUtilities.getArraySubset(source, start, end), "Expected exception was not thrown");
    }
}
