package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toArray_2_Test {

    private ConcurrentList<Integer> intList;

    private ConcurrentList<String> stringList;

    @BeforeEach
    void setupBeforeEach() {
        intList = new ConcurrentList<>();
        intList.add(1);
        intList.add(2);
        intList.add(3);
        stringList = new ConcurrentList<>();
        stringList.add("a");
        stringList.add("b");
        stringList.add("c");
    }

    @AfterEach
    void teardownAfterEach() {
        intList = null;
        stringList = null;
    }

    /**
     * Supplies normal (non‑exceptional) test scenarios.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@link ConcurrentList} to operate on</li>
     *   <li>the supplied array (pre‑allocated by the test)</li>
     *   <li>the expected resulting array</li>
     *   <li>a flag indicating whether the returned array must be the same instance as the supplied one</li>
     *   <li>a human‑readable description (used as the display name)</li>
     * </ul>
     */
    static Stream<Arguments> normalCasesProvider() {
        // Base list with three strings
        ConcurrentList<String> base = new ConcurrentList<>();
        base.add("a");
        base.add("b");
        base.add("c");
        // List that contains a null element at index 1
        ConcurrentList<String> withNull = new ConcurrentList<>();
        withNull.add("a");
        withNull.add(null);
        withNull.add("c");
        // Empty list
        ConcurrentList<String> empty = new ConcurrentList<>();
        return Stream.of(// 1. Empty array of exact component type – new array returned
        Arguments.of(base, new String[0], new String[] { "a", "b", "c" }, false, "Empty String[] – new array with elements should be returned"), // 2. Larger pre‑allocated String[] – same instance, null after last element
        Arguments.of(base, new String[5], new String[] { "a", "b", "c", null, null }, true, "String[5] larger than list – same instance, padded with nulls"), // 3. Smaller String[] – new array of same runtime type
        Arguments.of(base, new String[2], new String[] { "a", "b", "c" }, false, "String[2] smaller than list – new array created"), // 4. Exact‑size String[] – same instance returned
        Arguments.of(base, new String[3], new String[] { "a", "b", "c" }, true, "String[3] exact size – same instance returned"), // 5. Object[] larger than list – same instance, null after last element
        Arguments.of(base, new Object[5], new Object[] { "a", "b", "c", null, null }, true, "Object[5] larger than list – same instance, padded with nulls"), // 6. Object[] exact size – same instance, no extra null padding
        Arguments.of(base, new Object[3], new Object[] { "a", "b", "c" }, true, "Object[3] exact size – same instance, no padding"), // 7. CharSequence[] (super‑type) – larger than list, null after last element
        Arguments.of(base, new CharSequence[4], new CharSequence[] { "a", "b", "c", null }, true, "CharSequence[4] larger than list – same instance, null after last"), // 8. String[5] with sentinel values after the required null position
        //    Verify that only the element immediately after the last list element is set to null.
        Arguments.of(base, sentinelFilledArray(new String[5], "unchanged", 4), new String[] { "a", "b", "c", null, "unchanged" }, true, "String[5] with sentinel after null – only first post‑element slot cleared"), // 9. List containing a null element, supplied empty String[]
        Arguments.of(withNull, new String[0], new String[] { "a", null, "c" }, false, "Empty String[] with list containing null – null preserved in result"), // 10. Empty ConcurrentList with empty String[] – same empty array is returned
        Arguments.of(empty, new String[0], new String[] {}, true, "Empty list with empty String[] – returns same empty array"));
    }

    /**
     * Helper that creates an array pre‑filled with a sentinel value at a given index.
     *
     * @param array   the array to fill
     * @param sentinel the sentinel value
     * @param sentinelIndex the index that should contain the sentinel before the call
     * @return the same array instance (for fluency)
     */
    private static String[] sentinelFilledArray(String[] array, String sentinel, int sentinelIndex) {
        array[sentinelIndex] = sentinel;
        return array;
    }

    /**
     * Supplies scenarios that must throw an exception according to the
     * {@link List#toArray(Object[])} contract.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@link ConcurrentList} to operate on</li>
     *   <li>the supplied array (may be {@code null})</li>
     *   <li>the expected exception class</li>
     *   <li>a description for the display name</li>
     * </ul>
     */
    static Stream<Arguments> exceptionCasesProvider() {
        ConcurrentList<String> base = new ConcurrentList<>();
        base.add("a");
        base.add("b");
        base.add("c");
        return Stream.of(// Null array reference – NPE
        Arguments.of(base, null, NullPointerException.class, "null array reference should cause NullPointerException"), // Incompatible component type – ArrayStoreException
        Arguments.of(base, new Integer[0], ArrayStoreException.class, "Integer[] incompatible with String list – should throw ArrayStoreException"));
    }

    @Test
    void testToArrayExactSizeArray() {
        Integer[] supplied = new Integer[3];
        Integer[] result = intList.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the same instance when size matches");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, result, "Array contents must match the list elements");
    }

    @Test
    void testToArraySmallerArrayCreatesNewArray() {
        Integer[] supplied = new Integer[2];
        Integer[] result = intList.toArray(supplied);
        assertNotSame(supplied, result, "Returned array should be a new instance when supplied array is too small");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, result, "Array contents must match the list elements");
        assertEquals(3, result.length, "Resulting array length must equal list size");
    }

    @Test
    void testToArrayLargerArrayIsFilledAndReturned() {
        Integer[] supplied = new Integer[5];
        Integer[] result = intList.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the same instance when it is large enough");
        assertArrayEquals(new Integer[] { 1, 2, 3, null, null }, result, "Array should contain list elements followed by nulls for the remaining slots");
    }

    @Test
    void testToArrayWithObjectArray() {
        Object[] supplied = new Object[0];
        Object[] result = stringList.toArray(supplied);
        assertArrayEquals(new Object[] { "a", "b", "c" }, result, "Object array should contain the same elements as the string list");
        assertTrue(result instanceof Object[], "Result should be an Object[] instance");
    }

    @Test
    void testToArrayNullArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> intList.toArray((Integer[]) null), "Passing a null array should result in NullPointerException");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("normalCasesProvider")
    void testToArrayNormalScenarios(ConcurrentList<String> list, String[] supplied, String[] expected, boolean sameInstanceExpected, String description) {
        // Act
        Object[] result = list.toArray(supplied);
        // Assert the reference contract
        if (sameInstanceExpected) {
            assertSame(supplied, result, "Expected the same array instance to be returned for: " + description);
        } else {
            assertNotSame(supplied, result, "Expected a new array instance for: " + description);
        }
        // Assert content
        assertArrayEquals(expected, result, "Array contents differ for scenario: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("exceptionCasesProvider")
    void testToArrayExceptionScenarios(ConcurrentList<String> list, Object suppliedArray, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> {
            @SuppressWarnings("unchecked")
            Object[] result = list.toArray((Object[]) suppliedArray);
        }, description);
    }
}
