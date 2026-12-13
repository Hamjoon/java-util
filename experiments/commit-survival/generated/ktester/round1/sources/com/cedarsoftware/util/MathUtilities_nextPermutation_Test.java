package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MathUtilities_nextPermutation_Test {

    /**
     * Simple Person class that compares by age.
     */
    private static final class Person implements Comparable<Person> {

        private final int age;

        Person(int age) {
            this.age = age;
        }

        @Override
        public int compareTo(Person o) {
            return Integer.compare(this.age, o.age);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Person && ((Person) obj).age == this.age;
        }

        @Override
        public int hashCode() {
            return Objects.hash(age);
        }

        @Override
        public String toString() {
            return "Person(age=" + age + ")";
        }
    }

    /**
     * Comparable implementation that deliberately throws an exception.
     */
    private static final class ThrowingComparable implements Comparable<ThrowingComparable> {

        @Override
        public int compareTo(ThrowingComparable o) {
            throw new IllegalStateException("Deliberate exception from compareTo");
        }
    }

    static Stream<Arguments> standardPermutationProvider() {
        return Stream.of(// [1,2,3] → [1,3,2]
        Arguments.of(Arrays.asList(1, 2, 3), true, Arrays.asList(1, 3, 2)), // [1,1,2] → [1,2,1]
        Arguments.of(Arrays.asList(1, 1, 2), true, Arrays.asList(1, 2, 1)), // [1,2] → [2,1]
        Arguments.of(Arrays.asList(1, 2), true, Arrays.asList(2, 1)));
    }

    static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), false, Collections.emptyList()), Arguments.of(Arrays.asList(42), false, Arrays.asList(42)));
    }

    static Stream<Arguments> descendingProvider() {
        return Stream.of(Arguments.of(Arrays.asList(3, 2, 1), false, Arrays.asList(3, 2, 1)), Arguments.of(Arrays.asList("c", "b", "a"), false, Arrays.asList("c", "b", "a")));
    }

    static Stream<Arguments> negativeNumberProvider() {
        return Stream.of(Arguments.of(Arrays.asList(-3, -2, -1), true, Arrays.asList(-3, -1, -2)), Arguments.of(Arrays.asList(-1, -2, -3), false, Arrays.asList(-1, -2, -3)));
    }

    static Stream<Arguments> stringListProvider() {
        return Stream.of(Arguments.of(Arrays.asList("apple", "banana", "cherry"), true, Arrays.asList("apple", "cherry", "banana")), Arguments.of(Arrays.asList("apple", "apple", "banana"), true, Arrays.asList("apple", "banana", "apple")));
    }

    @Test
    void nextPermutation_simpleAscending_returnsTrueAndReorders() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        boolean result = MathUtilities.nextPermutation(list);
        assertTrue(result, "nextPermutation should return true for a non‑final permutation");
        assertEquals(Arrays.asList(1, 3, 2), list, "The list should be rearranged to the next lexicographic permutation");
    }

    @Test
    void nextPermutation_descending_returnsFalseAndLeavesListUnchanged() {
        List<Integer> original = Arrays.asList(3, 2, 1);
        // mutable copy
        List<Integer> list = new ArrayList<>(original);
        boolean result = MathUtilities.nextPermutation(list);
        assertFalse(result, "nextPermutation should return false when the list is in its last permutation");
        assertEquals(original, list, "The list must remain unchanged when no further permutation exists");
    }

    @Test
    void nextPermutation_multipleCalls_iteratesThroughAllPermutations() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> observed = new ArrayList<>();
        // Capture the initial permutation
        observed.add(new ArrayList<>(list));
        // Generate subsequent permutations
        while (MathUtilities.nextPermutation(list)) {
            observed.add(new ArrayList<>(list));
        }
        // Expected lexicographic order for 3 elements
        List<List<Integer>> expected = Arrays.asList(Arrays.asList(1, 2, 3), Arrays.asList(1, 3, 2), Arrays.asList(2, 1, 3), Arrays.asList(2, 3, 1), Arrays.asList(3, 1, 2), Arrays.asList(3, 2, 1));
        assertEquals(expected, observed, "All permutations should be produced in lexicographic order");
        // After the final permutation the method must have returned false
        assertFalse(MathUtilities.nextPermutation(list), "Calling nextPermutation after the last permutation must return false");
    }

    @Test
    void nextPermutation_singleElement_returnsFalse() {
        List<Integer> list = new ArrayList<>(Arrays.asList(42));
        boolean result = MathUtilities.nextPermutation(list);
        assertFalse(result, "A single‑element list has no further permutation");
        assertEquals(Arrays.asList(42), list, "The list must remain unchanged for a single‑element input");
    }

    @Test
    void nextPermutation_emptyList_returnsFalse() {
        List<Integer> list = new ArrayList<>();
        boolean result = MathUtilities.nextPermutation(list);
        assertFalse(result, "An empty list has no permutation");
        assertTrue(list.isEmpty(), "The list must remain empty");
    }

    /* -------------------------------------------------------------
     *  Standard permutations – a next permutation exists
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: list={0} → expected={2}")
    @MethodSource("standardPermutationProvider")
    void nextPermutation_standardPermutations(List<?> input, boolean expectedResult, List<?> expectedList) {
        // Use a raw List to avoid generic type‑erasure issues with the utility method
        @SuppressWarnings("unchecked")
        List rawMutable = new ArrayList<>(input);
        boolean result = MathUtilities.nextPermutation(rawMutable);
        assertEquals(expectedResult, result, "Unexpected boolean result");
        assertEquals(expectedList, rawMutable, "List was not reordered as expected");
    }

    /* -------------------------------------------------------------
     *  Edge cases – empty or single‑element list
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: list={0}")
    @MethodSource("edgeCaseProvider")
    void nextPermutation_edgeCases(List<?> input, boolean expectedResult, List<?> expectedList) {
        @SuppressWarnings("unchecked")
        List rawMutable = new ArrayList<>(input);
        boolean result = MathUtilities.nextPermutation(rawMutable);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, rawMutable);
    }

    /* -------------------------------------------------------------
     *  No further permutation – descending order
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: descending list={0}")
    @MethodSource("descendingProvider")
    void nextPermutation_descendingLists(List<?> input, boolean expectedResult, List<?> expectedList) {
        @SuppressWarnings("unchecked")
        List rawMutable = new ArrayList<>(input);
        boolean result = MathUtilities.nextPermutation(rawMutable);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, rawMutable);
    }

    /* -------------------------------------------------------------
     *  All elements equal – no next permutation
     * ------------------------------------------------------------- */
    @Test
    void nextPermutation_allElementsEqual() {
        List<Integer> list = new ArrayList<>(Arrays.asList(5, 5, 5, 5));
        boolean result = MathUtilities.nextPermutation(list);
        assertFalse(result, "Method should return false when all elements are equal");
        assertEquals(Arrays.asList(5, 5, 5, 5), list);
    }

    /* -------------------------------------------------------------
     *  Lists with negative numbers
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: negative list={0}")
    @MethodSource("negativeNumberProvider")
    void nextPermutation_negativeNumbers(List<Integer> input, boolean expectedResult, List<Integer> expected) {
        List<Integer> mutable = new ArrayList<>(input);
        boolean result = MathUtilities.nextPermutation(mutable);
        assertEquals(expectedResult, result);
        assertEquals(expected, mutable);
    }

    /* -------------------------------------------------------------
     *  Lists with strings (lexicographic order)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: string list={0}")
    @MethodSource("stringListProvider")
    void nextPermutation_stringLists(List<String> input, boolean expectedResult, List<String> expected) {
        List<String> mutable = new ArrayList<>(input);
        boolean result = MathUtilities.nextPermutation(mutable);
        assertEquals(expectedResult, result);
        assertEquals(expected, mutable);
    }

    /* -------------------------------------------------------------
     *  Custom Comparable objects (Person by age)
     * ------------------------------------------------------------- */
    @Test
    void nextPermutation_customComparableObjects() {
        List<Person> list = new ArrayList<>(Arrays.asList(new Person(25), new Person(30), new Person(20)));
        boolean result = MathUtilities.nextPermutation(list);
        assertTrue(result);
        // Expected order after next permutation: 25,20,30
        List<Person> expected = Arrays.asList(new Person(25), new Person(20), new Person(30));
        assertEquals(expected, list);
    }

    /* -------------------------------------------------------------
     *  Null element handling – should propagate NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void nextPermutation_nullElement_throwsNPE() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, null, 2));
        assertThrows(NullPointerException.class, () -> MathUtilities.nextPermutation(list), "Method should propagate NullPointerException when encountering a null element");
    }

    /* -------------------------------------------------------------
     *  Null list handling – should propagate NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void nextPermutation_nullList_throwsNPE() {
        List<Integer> list = null;
        assertThrows(NullPointerException.class, () -> MathUtilities.nextPermutation(list), "Passing a null list should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Unmodifiable list handling – should propagate UnsupportedOperationException
     * ------------------------------------------------------------- */
    @Test
    void nextPermutation_unmodifiableList_throwsUOE() {
        List<Integer> list = Collections.unmodifiableList(new ArrayList<>(Arrays.asList(1, 2, 3)));
        assertThrows(UnsupportedOperationException.class, () -> MathUtilities.nextPermutation(list), "Attempting to permute an unmodifiable list must throw UnsupportedOperationException");
    }

    /* -------------------------------------------------------------
     *  Mixed type elements – should propagate ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void nextPermutation_mixedTypeElements_throwsClassCastException() {
        // Using raw List to bypass generic compile‑time checks
        @SuppressWarnings("unchecked")
        List list = new ArrayList<>();
        list.add("a");
        list.add(1);
        assertThrows(ClassCastException.class, () -> MathUtilities.nextPermutation(list), "Comparing incomparable types must result in ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Custom Comparable that throws an exception from compareTo
     * ------------------------------------------------------------- */
    @Test
    void nextPermutation_throwingComparable_throwsIllegalStateException() {
        List<ThrowingComparable> list = new ArrayList<>(Arrays.asList(new ThrowingComparable(), new ThrowingComparable()));
        assertThrows(IllegalStateException.class, () -> MathUtilities.nextPermutation(list), "Exception from compareTo should be propagated");
    }
}
