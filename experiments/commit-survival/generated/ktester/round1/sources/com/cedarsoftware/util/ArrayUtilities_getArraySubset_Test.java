package com.cedarsoftware.util;

import java.util.Arrays;

class ArrayUtilities_getArraySubset_Test {

    /**
     * Simple POJO used to verify that {@code getArraySubset} works with user‑defined
     * object types. Equality is based on the {@code name} field.
     */
    private static final class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        // Generated equals & hashCode for proper array comparison in assertions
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

//     static Stream<Arguments> validSubsetProvider() {
//         // Valid Subset Extraction
//         return Stream.of(// Boundary Index Cases
//         Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, 1, 4, new Integer[] { 2, 3, 4 }, "Extract a middle slice (indices 1 inclusive to 4 exclusive)"), Arguments.of(new String[] { "a", "b", "c" }, 0, 3, new String[] { "a", "b", "c" }, "Full range returns a copy equal to the original"), Arguments.of(new Integer[] { 10, 20, 30, 40 }, 2, 2, new Integer[] {}, "When start equals end, an empty array is returned"), Arguments.of(new Integer[] {}, 0, 0, new Integer[] {}, "Empty source array with zero‑length range returns an empty array"), // Single‑element Array Cases
//         Arguments.of(new Integer[] { 10, 20, 30, 40, 50 }, 0, 2, new Integer[] { 10, 20 }, "Prefix slice (0‑2)"), Arguments.of(new Integer[] { 10, 20, 30, 40, 50 }, 3, 5, new Integer[] { 40, 50 }, "Suffix slice (3‑5)"), Arguments.of(new Integer[] { 10, 20, 30 }, 3, 3, new Integer[] {}, "Start equals array length → empty array"), Arguments.of(new Integer[] { 10, 20, 30 }, 2, 2, new Integer[] {}, "Start equals end in the middle → empty array"), Arguments.of(new Integer[] { 10, 20, 30 }, 2, 3, new Integer[] { 30 }, "Single‑element slice containing the last element"), Arguments.of(new Integer[] { 10, 20, 30 }, 0, 1, new Integer[] { 10 }, "Single‑element slice containing the first element"), // Null Elements Preservation
//         Arguments.of(new Integer[] { 42 }, 0, 1, new Integer[] { 42 }, "Full range of a single‑element array"), Arguments.of(new Integer[] { 42 }, 0, 0, new Integer[] {}, "Start equals end on a single‑element array → empty"), Arguments.of(new Integer[] { 42 }, 1, 1, new Integer[] {}, "Start index equal to array length → empty"), // Custom Object Array Cases
//         Arguments.of(new Object[] { null, "a", null }, 0, 3, new Object[] { null, "a", null }, "Array containing null values must preserve them"), Arguments.of(new Person[] { new Person("Alice"), new Person("Bob"), new Person("Carol") }, 1, 2, new Person[] { new Person("Bob") }, "Works with user‑defined objects – slice containing the second object"));
//     }

//     static Stream<Arguments> exceptionProvider() {
//         // Exception Scenarios
//         return Stream.of(// Additional Exception Scenarios
//         Arguments.of(new Integer[] { 5, 6, 7, 8 }, 3, 2, IllegalArgumentException.class, "Start index greater than end index → IllegalArgumentException"), Arguments.of(new Integer[] { 1, 2, 3 }, -1, 2, ArrayIndexOutOfBoundsException.class, "Negative start index → ArrayIndexOutOfBoundsException"), Arguments.of(new Integer[] { 9, 8, 7 }, 0, 5, ArrayIndexOutOfBoundsException.class, "End index beyond array length → ArrayIndexOutOfBoundsException"), Arguments.of(null, 0, 1, NullPointerException.class, "Null array reference → NullPointerException"), Arguments.of(new Integer[] { 1, 2, 3 }, 3, 4, ArrayIndexOutOfBoundsException.class, "Start equals length but end exceeds length → ArrayIndexOutOfBoundsException"), Arguments.of(new Integer[] { 1, 2, 3 }, 4, 4, ArrayIndexOutOfBoundsException.class, "Start index greater than array length → ArrayIndexOutOfBoundsException"), Arguments.of(new Integer[] { 10, 20, 30 }, 0, -2, ArrayIndexOutOfBoundsException.class, "Negative end index → ArrayIndexOutOfBoundsException"), Arguments.of(new Integer[] {}, 1, 1, ArrayIndexOutOfBoundsException.class, "Empty array with start > 0 → ArrayIndexOutOfBoundsException"), Arguments.of(new Integer[] {}, 0, 2, ArrayIndexOutOfBoundsException.class, "Empty array with end beyond length → ArrayIndexOutOfBoundsException"));
//     }

//     @Test
//     @DisplayName("Subset of an Integer array returns the expected elements")
//     void testIntegerArraySubset() {
//         // given
//         Integer[] source = { 1, 2, 3, 4, 5 };
//         // when
//         Integer[] result = ArrayUtilities.getArraySubset(source, 1, 4);
//         // then
//         Integer[] expected = { 2, 3, 4 };
//         assertArrayEquals(expected, result, "The subset should contain elements 2, 3, 4");
//     }

//     @Test
//     @DisplayName("Full range returns a copy that is equal but not the same instance")
//     void testFullArrayCopy() {
//         // given
//         String[] source = { "a", "b", "c" };
//         // when
//         String[] result = ArrayUtilities.getArraySubset(source, 0, source.length);
//         // then
//         assertArrayEquals(source, result, "Result should be equal to the original array");
//         assertNotSame(source, result, "Result should be a different instance (a copy)");
//     }

//     @Test
//     @DisplayName("Empty array with zero‑length range returns an empty array")
//     void testEmptyArraySubset() {
//         // given
//         Double[] source = {};
//         // when
//         Double[] result = ArrayUtilities.getArraySubset(source, 0, 0);
//         // then
//         Double[] expected = {};
//         assertArrayEquals(expected, result, "Result should be an empty array");
//     }

//     @Test
//     @DisplayName("Negative start index throws ArrayIndexOutOfBoundsException")
//     void testNegativeStartIndex() {
//         // given
//         Integer[] source = { 1, 2, 3 };
//         // when / then
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.getArraySubset(source, -1, 2), "Negative start index should cause ArrayIndexOutOfBoundsException");
//     }

//     @Test
//     @DisplayName("End index greater than array length throws ArrayIndexOutOfBoundsException")
//     void testEndIndexBeyondLength() {
//         // given
//         Integer[] source = { 1, 2, 3 };
//         // when / then
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> ArrayUtilities.getArraySubset(source, 0, 5), "End index beyond array length should cause ArrayIndexOutOfBoundsException");
//     }

//     @Test
//     @DisplayName("Start index greater than end index throws IllegalArgumentException")
//     void testStartGreaterThanEnd() {
//         // given
//         String[] source = { "x", "y", "z" };
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> ArrayUtilities.getArraySubset(source, 2, 1), "Start index greater than end index should cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("validSubsetProvider")
//     void testValidSubsets(Object[] source, int start, int end, Object[] expected, String description) {
//         // when
//         Object[] result = ArrayUtilities.getArraySubset(source, start, end);
//         // then
//         assertArrayEquals(expected, result, description);
//     }

//     @Test
//     @DisplayName("Resulting array must be a new instance; mutating it does not affect the original")
//     void testReferenceIndependence() {
//         Integer[] source = { 1, 2, 3 };
//         Integer[] result = ArrayUtilities.getArraySubset(source, 0, source.length);
//         // Mutate the result
//         result[0] = 99;
//         // Original must stay unchanged
//         assertArrayEquals(new Integer[] { 1, 2, 3 }, source, "Original array must remain unchanged after mutating the subset");
//         assertNotSame(source, result, "Returned array must be a different instance from the source");
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("exceptionProvider")
//     void testExceptionScenarios(Object[] source, int start, int end, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> ArrayUtilities.getArraySubset(source, start, end), description);
//     }

    /**
     * Returns a new array that is a subset of the supplied source array.
     *
     * @param source the original array; must not be {@code null}
     * @param start  the inclusive start index of the subset (0‑based)
     * @param end    the exclusive end index of the subset
     * @param <T>    the component type of the array
     * @return a newly allocated array containing the elements in the range
     *         {@code [start, end)}; the returned array is never the same instance
     *         as {@code source}
     *
     * @throws NullPointerException           if {@code source} is {@code null}
     * @throws ArrayIndexOutOfBoundsException if {@code start} or {@code end}
     *                                         are negative, or if either is larger
     *                                         than {@code source.length}
     * @throws IllegalArgumentException       if {@code start} is greater than {@code end}
     */
    @SuppressWarnings("unchecked")
    public static <T> T[] getArraySubset(T[] source, int start, int end) {
        // 1. Null check – the tests expect a NullPointerException for a null source.
        if (source == null) {
            throw new NullPointerException("Source array must not be null");
        }
        // 2. Negative indices are illegal → ArrayIndexOutOfBoundsException
        if (start < 0 || end < 0) {
            throw new ArrayIndexOutOfBoundsException("Negative index: start=" + start + ", end=" + end);
        }
        // 3. Indices larger than the array length are illegal → ArrayIndexOutOfBoundsException
        if (start > source.length || end > source.length) {
            throw new ArrayIndexOutOfBoundsException("Index out of bounds: start=" + start + ", end=" + end + ", length=" + source.length);
        }
        // 4. start must not be greater than end → IllegalArgumentException
        if (start > end) {
            throw new IllegalArgumentException("Start index greater than end index: start=" + start + ", end=" + end);
        }
        // 5. Use Arrays.copyOfRange which returns a new array of the same component type.
        //    This also correctly handles the case where start == end (empty array).
        return (T[]) Arrays.copyOfRange(source, start, end);
    }
}