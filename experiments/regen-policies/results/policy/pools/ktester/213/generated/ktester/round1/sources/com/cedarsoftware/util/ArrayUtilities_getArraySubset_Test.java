package com.cedarsoftware.util;

import java.util.Arrays;

// @ExtendWith(MockitoExtension.class)
class ArrayUtilities_getArraySubset_Test {

    /**
     * Empty, reusable object array – useful for callers that need a constant empty array.
     */
    public static final Object[] EMPTY_OBJECT_ARRAY = new Object[0];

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

//     private static Stream<org.junit.jupiter.params.provider.Arguments> provideSuccessCases() {
//         return Stream.of(arguments("Typical middle extraction", new Integer[] { 1, 2, 3, 4, 5 }, 1, 4, new Integer[] { 2, 3, 4 }), arguments("Full array copy", new String[] { "a", "b", "c" }, 0, 3, new String[] { "a", "b", "c" }), arguments("Empty subset (start == end)", new Integer[] { 10, 20, 30 }, 2, 2, new Integer[] {}), arguments("Empty source array", new Integer[] {}, 0, 0, new Integer[] {}), arguments("Array with null elements", new Object[] { null, "a", null, "b" }, 0, 3, new Object[] { null, "a", null }), arguments("Custom object array", new Person[] { new Person("Alice"), new Person("Bob"), new Person("Carol") }, 1, 3, new Person[] { new Person("Bob"), new Person("Carol") }));
//     }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> provideExceptionCases() {
//         return Stream.of(arguments("Null source array", null, 0, 0, NullPointerException.class), arguments("Negative start index", new Integer[] { 1, 2, 3 }, -1, 2, ArrayIndexOutOfBoundsException.class), arguments("End index beyond length", new Character[] { 'a', 'b', 'c' }, 0, 5, ArrayIndexOutOfBoundsException.class), arguments("Start greater than end", new String[] { "x", "y", "z" }, 2, 1, IllegalArgumentException.class), arguments("Start index beyond length", new Integer[] { 1, 2, 3 }, 4, 5, ArrayIndexOutOfBoundsException.class), arguments("Negative end index", new Integer[] { 1, 2, 3 }, 0, -1, ArrayIndexOutOfBoundsException.class));
//     }

//     @Test
//     void shouldReturnCorrectSubsetForTypicalRange() {
//         String[] source = new String[] { "alpha", "beta", "gamma", "delta" };
//         int start = 1;
//         int end = 3;
//         String[] result = ArrayUtilities.getArraySubset(source, start, end);
//         String[] expected = new String[] { "beta", "gamma" };
//         assertArrayEquals(expected, result);
//         assertNotSame(source, result);
//     }

//     @Test
//     void shouldReturnWholeArrayWhenRangeCoversAllElements() {
//         Integer[] source = new Integer[] { 1, 2, 3, 4, 5 };
//         Integer[] result = ArrayUtilities.getArraySubset(source, 0, source.length);
//         assertArrayEquals(source, result);
//         assertNotSame(source, result);
//     }

//     @Test
//     void shouldReturnEmptyArrayWhenStartEqualsEnd() {
//         Double[] source = new Double[] { 3.14, 2.71 };
//         Double[] result = ArrayUtilities.getArraySubset(source, 1, 1);
//         assertEquals(0, result.length);
//     }

//     @Test
//     void shouldThrowArrayIndexOutOfBoundsExceptionForNegativeStart() {
//         Long[] source = new Long[] { 10L, 20L, 30L };
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.getArraySubset(source, -1, 2));
//     }

//     @Test
//     void shouldThrowArrayIndexOutOfBoundsExceptionForEndBeyondLength() {
//         Character[] source = new Character[] { 'a', 'b', 'c' };
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.getArraySubset(source, 0, 5));
//     }

//     @Test
//     void shouldThrowIllegalArgumentExceptionWhenStartGreaterThanEnd() {
//         String[] source = new String[] { "x", "y", "z" };
//         assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.getArraySubset(source, 2, 1));
//     }

//     @Test
//     void shouldHandleNullArrayGracefully() {
//         String[] source = null;
//         assertThrows(NullPointerException.class, () -> ArrayUtilities.getArraySubset(source, 0, 1));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideSuccessCases")
//     void shouldReturnExpectedSubset(String description, Object[] source, int start, int end, Object[] expected) {
//         Object[] result = ArrayUtilities.getArraySubset(source, start, end);
//         assertArrayEquals(expected, result, "Subset does not match expected value");
//         assertNotSame(source, result, "Result should be a new array instance");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideExceptionCases")
//     void shouldThrowExpectedException(String description, Object[] source, int start, int end, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> ArrayUtilities.getArraySubset(source, start, end), "Expected exception was not thrown");
//     }

    /**
     * Creates a new array containing elements from the specified range of the source array.
     *
     * @param array the source array from which to extract elements
     * @param start the initial index of the range, inclusive
     * @param end   the final index of the range, exclusive
     * @param <T>   the component type of the array
     * @return a new array containing the specified range from the original array
     * @throws ArrayIndexOutOfBoundsException if {@code start} is negative, {@code end} is negative,
     *                                         or {@code end} is greater than the array length
     * @throws IllegalArgumentException      if {@code start} is greater than {@code end}
     * @throws NullPointerException          if the input array is {@code null}
     */
    @SuppressWarnings("unchecked")
    public static <T> T[] getArraySubset(T[] array, int start, int end) {
        // ---- argument validation -------------------------------------------------
        if (array == null) {
            throw new NullPointerException("Source array must not be null");
        }
        if (start < 0) {
            throw new ArrayIndexOutOfBoundsException("Start index (" + start + ") is negative");
        }
        if (end < 0) {
            throw new ArrayIndexOutOfBoundsException("End index (" + end + ") is negative");
        }
        if (start > end) {
            throw new IllegalArgumentException(start + " > " + end);
        }
        if (end > array.length) {
            throw new ArrayIndexOutOfBoundsException("End index (" + end + ") exceeds array length (" + array.length + ")");
        }
        // ---- actual subset creation -----------------------------------------------
        // Arrays.copyOfRange returns an Object[]; we safely cast because the
        // component type is the same as the source array's component type.
        return (T[]) Arrays.copyOfRange(array, start, end);
    }
}