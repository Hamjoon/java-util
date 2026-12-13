package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MathUtilities_nextPermutation_Test {

    /**
     * Basic functionality – ascending, partially permuted and two‑element cases.
     */
    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// [1, 2, 3] → [1, 3, 2]
        Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 3)), true, Arrays.asList(1, 3, 2), "Standard ascending list – next lexicographic permutation."), // [1, 3, 2] → [2, 1, 3]
        Arguments.of(new ArrayList<>(Arrays.asList(1, 3, 2)), true, Arrays.asList(2, 1, 3), "List already partially permuted – move to the next permutation."), // [2, 1] → [1, 2]
        Arguments.of(new ArrayList<>(Arrays.asList(2, 1)), true, Arrays.asList(1, 2), "Two‑element list where a next permutation exists."), // descending list – no next permutation
        Arguments.of(new ArrayList<>(Arrays.asList(2, 1, 0)), false, Arrays.asList(2, 1, 0), "Fully descending list – algorithm should return false."));
    }

    /**
     * Edge cases – empty list and single‑element list.
     */
    static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(Arguments.of(new ArrayList<Integer>(), false, Collections.emptyList(), "Empty list has no permutations."), Arguments.of(new ArrayList<>(Collections.singletonList(42)), false, Collections.singletonList(42), "Single‑element list cannot be permuted."));
    }

    /**
     * All elements equal – no next permutation exists.
     */
    static Stream<Arguments> allEqualProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(Arrays.asList(5, 5, 5)), false, Arrays.asList(5, 5, 5), "All elements equal – already the last permutation."));
    }

    /**
     * Duplicates where a next permutation exists or not.
     */
    static Stream<Arguments> duplicatesProvider() {
        return Stream.of(// [1,1,2] → [1,2,1]
        Arguments.of(new ArrayList<>(Arrays.asList(1, 1, 2)), true, Arrays.asList(1, 2, 1), "Duplicates with a next permutation."), // descending duplicate list – no next permutation
        Arguments.of(new ArrayList<>(Arrays.asList(2, 2, 1)), false, Arrays.asList(2, 2, 1), "Descending list with duplicates – already the highest permutation."));
    }

    /**
     * Negative numbers – verify comparison works across sign boundaries.
     */
    static Stream<Arguments> negativeNumbersProvider() {
        return Stream.of(// [-3, -2, -1] → [-3, -1, -2]
        Arguments.of(new ArrayList<>(Arrays.asList(-3, -2, -1)), true, Arrays.asList(-3, -1, -2), "Standard ascending order with negative integers."), // [-1, 0, 1] → [-1, 1, 0]
        Arguments.of(new ArrayList<>(Arrays.asList(-1, 0, 1)), true, Arrays.asList(-1, 1, 0), "Mixed negative, zero and positive values."));
    }

    /**
     * Larger lists that require full suffix reversal after swapping.
     */
    static Stream<Arguments> largerListProvider() {
        return Stream.of(// [1,4,3,2] → [2,1,3,4]
        Arguments.of(new ArrayList<>(Arrays.asList(1, 4, 3, 2)), true, Arrays.asList(2, 1, 3, 4), "k at index 0 – full suffix reversal needed."), // [1,2,4,3] → [1,3,2,4]
        Arguments.of(new ArrayList<>(Arrays.asList(1, 2, 4, 3)), true, Arrays.asList(1, 3, 2, 4), "k in the middle – only tail reversal after swap."));
    }

    /**
     * Generic Comparable – String list.
     */
    static Stream<Arguments> stringListProvider() {
        return Stream.of(// ["a","b","c"] → ["a","c","b"]
        Arguments.of(new ArrayList<>(Arrays.asList("a", "b", "c")), true, Arrays.asList("a", "c", "b"), "String list – next lexicographic permutation."), // descending string list – no next permutation
        Arguments.of(new ArrayList<>(Arrays.asList("c", "b", "a")), false, Arrays.asList("c", "b", "a"), "Descending string list – already the highest permutation."));
    }

    /**
     * Non‑primitive Comparable – BigInteger list.
     */
    static Stream<Arguments> bigIntegerProvider() {
        return Stream.of(// [1,2,3] → [1,3,2] using BigInteger
        Arguments.of(new ArrayList<>(Arrays.asList(BigInteger.ONE, BigInteger.valueOf(2), BigInteger.valueOf(3))), true, Arrays.asList(BigInteger.ONE, BigInteger.valueOf(3), BigInteger.valueOf(2)), "BigInteger list – verifies generic handling."));
    }

    /**
     * Null handling – expect IllegalArgumentException (as documented).
     */
    static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(null, IllegalArgumentException.class, "Calling nextPermutation with null should throw IllegalArgumentException."));
    }

    @Test
    @DisplayName("nextPermutation on a simple ordered list")
    void testNextPermutationSimple() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        boolean result = MathUtilities.nextPermutation(list);
        assertTrue(result, "Should return true when a next permutation exists");
        assertEquals(Arrays.asList(1, 3, 2), list, "First next permutation of [1,2,3] is [1,3,2]");
    }

    @Test
    @DisplayName("nextPermutation iterates through all permutations")
    void testNextPermutationAllPermutations() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> generated = new ArrayList<>();
        // capture the initial permutation
        generated.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            generated.add(new ArrayList<>(list));
        }
        // Expected 6 permutations for 3 distinct elements
        assertEquals(6, generated.size(), "There should be exactly 6 permutations for 3 distinct elements");
        // Verify the final state is the highest (descending) permutation
        assertEquals(Arrays.asList(3, 2, 1), list, "After exhausting permutations the list should be in descending order");
        // Verify the method now returns false
        assertFalse(MathUtilities.nextPermutation(list), "No further permutations should be available");
    }

    @Test
    @DisplayName("nextPermutation on a single‑element list returns false")
    void testNextPermutationSingleElement() {
        List<String> list = new ArrayList<>(Collections.singletonList("only"));
        boolean result = MathUtilities.nextPermutation(list);
        assertFalse(result, "A single‑element list has no next permutation");
        assertEquals(Collections.singletonList("only"), list, "List must remain unchanged");
    }

    @Test
    @DisplayName("nextPermutation on an empty list returns false")
    void testNextPermutationEmptyList() {
        List<Double> list = new ArrayList<>();
        boolean result = MathUtilities.nextPermutation(list);
        assertFalse(result, "An empty list has no next permutation");
        assertTrue(list.isEmpty(), "List must remain empty");
    }

    @Test
    @DisplayName("nextPermutation works with duplicate elements")
    void testNextPermutationWithDuplicates() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 1, 2));
        List<List<Integer>> expected = Arrays.asList(Arrays.asList(1, 1, 2), Arrays.asList(1, 2, 1), Arrays.asList(2, 1, 1));
        List<List<Integer>> actual = new ArrayList<>();
        actual.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }
        assertEquals(expected, actual, "Permutations with duplicates should match expected order");
        assertFalse(MathUtilities.nextPermutation(list), "No further permutations after the last one");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(List<Integer> input, boolean expectedResult, List<Integer> expectedList, String description) {
        boolean result = MathUtilities.nextPermutation(input);
        assertEquals(expectedResult, result, "Return value mismatch");
        assertEquals(expectedList, input, "List state after permutation mismatch");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("edgeCasesProvider")
    void testEdgeCases(List<Integer> input, boolean expectedResult, List<Integer> expectedList, String description) {
        boolean result = MathUtilities.nextPermutation(input);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, input);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("allEqualProvider")
    void testAllElementsEqual(List<Integer> input, boolean expectedResult, List<Integer> expectedList, String description) {
        boolean result = MathUtilities.nextPermutation(input);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, input);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("duplicatesProvider")
    void testDuplicates(List<Integer> input, boolean expectedResult, List<Integer> expectedList, String description) {
        boolean result = MathUtilities.nextPermutation(input);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, input);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("negativeNumbersProvider")
    void testNegativeNumbers(List<Integer> input, boolean expectedResult, List<Integer> expectedList, String description) {
        boolean result = MathUtilities.nextPermutation(input);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, input);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("largerListProvider")
    void testLargerLists(List<Integer> input, boolean expectedResult, List<Integer> expectedList, String description) {
        boolean result = MathUtilities.nextPermutation(input);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, input);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("stringListProvider")
    void testStringList(List<String> input, boolean expectedResult, List<String> expectedList, String description) {
        boolean result = MathUtilities.nextPermutation(input);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, input);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("bigIntegerProvider")
    void testBigIntegerList(List<BigInteger> input, boolean expectedResult, List<BigInteger> expectedList, String description) {
        boolean result = MathUtilities.nextPermutation(input);
        assertEquals(expectedResult, result);
        assertEquals(expectedList, input);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("nullHandlingProvider")
    void testNullHandling(List<?> input, Class<? extends Throwable> expectedException, String description) {
        // The generic signature of nextPermutation requires a List<T> where T extends Comparable.
        // Passing a raw List (or a cast) sidesteps the compile‑time generic check while still
        // exercising the runtime null‑check logic.
        assertThrows(expectedException, () -> MathUtilities.nextPermutation((List) input), description);
    }
}
