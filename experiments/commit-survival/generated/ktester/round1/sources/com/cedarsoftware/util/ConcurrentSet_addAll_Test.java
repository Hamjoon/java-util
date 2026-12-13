package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_addAll_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * Instance under test for generic Object tests (e.g., null handling).
     */
    private ConcurrentSet<Object> objSet;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new, empty set before each test.
        intSet = new ConcurrentSet<>();
        objSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps GC in large test suites.
        intSet = null;
        objSet = null;
    }

    /**
     * Provides a matrix of scenarios described in the JSON “branch coverage” group.
     * Each argument consists of:
     *   1. Initial elements already present in the set.
     *   2. Collection supplied to {@code addAll}.
     *   3. Expected boolean result.
     *   4. Human‑readable description (used as the test name).
     */
    private static Stream<Arguments> provideBranchCoverageCases() {
        return Stream.of(// 1. Empty collection – must return false, no iteration.
        Arguments.of(Collections.emptyList(), Collections.emptyList(), false, "Empty collection should not modify the set"), // 2. All elements already present – must return false.
        Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "b"), false, "Collection with only existing elements should return false"), // 3. All elements new – must return true.
        Arguments.of(Collections.emptyList(), Arrays.asList("x", "y"), true, "Collection with only new elements should return true"), // 4. Mixed existing and new elements – must return true.
        Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "new1", "b", "new2"), true, "Mixed collection (existing + new) should return true"), // 5. Duplicate elements inside the collection – at least one new element → true.
        Arguments.of(Collections.emptyList(), Arrays.asList("a", "a", "b"), true, "Collection with duplicate entries should still return true if any new element is added"));
    }

    @Test
    void addAllShouldReturnTrueWhenAtLeastOneElementIsAdded() {
        // given
        List<Integer> toAdd = Arrays.asList(1, 2, 3);
        // when
        boolean modified = intSet.addAll(toAdd);
        // then
        assertTrue(modified, "addAll must return true when new elements are added");
        assertEquals(3, intSet.size(), "Set size must reflect all added elements");
        assertTrue(intSet.containsAll(toAdd), "All supplied elements must be present");
    }

    @Test
    void addAllShouldReturnFalseWhenCollectionIsEmpty() {
        // given
        List<Integer> empty = Collections.emptyList();
        // when
        boolean modified = intSet.addAll(empty);
        // then
        assertFalse(modified, "addAll must return false for an empty collection");
        assertTrue(intSet.isEmpty(), "Set must remain empty");
    }

    @Test
    void addAllShouldReturnFalseWhenAllElementsAlreadyExist() {
        // given
        intSet.addAll(Arrays.asList(5, 6, 7));
        List<Integer> duplicate = Arrays.asList(5, 6, 7);
        // when
        boolean modified = intSet.addAll(duplicate);
        // then
        assertFalse(modified, "addAll must return false when no new element is added");
        assertEquals(3, intSet.size(), "Set size must stay unchanged");
    }

    @Test
    void addAllHandlesNullElementsCorrectly() {
        // given
        List<Object> withNull = Arrays.asList("a", null, "b");
        // when
        boolean modified = objSet.addAll(withNull);
        // then
        assertTrue(modified, "addAll should return true when null is added as a distinct element");
        assertEquals(3, objSet.size(), "Set size must count the null element");
        assertTrue(objSet.contains(null), "Set must contain the null element");
        assertTrue(objSet.containsAll(Arrays.asList("a", "b")), "Set must contain the non‑null elements");
    }

    @Test
    void addAllDoesNotDuplicateExistingNullElement() {
        // given
        objSet.add(null);
        List<Object> duplicateNull = Collections.singletonList(null);
        // when
        boolean modified = objSet.addAll(duplicateNull);
        // then
        assertFalse(modified, "addAll should return false when null is already present");
        assertEquals(1, objSet.size(), "Set size must remain 1 after attempting to add duplicate null");
    }

    @Test
    void addAllWorksWithMixedExistingAndNewElements() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // 2 & 3 already present
        List<Integer> mixed = Arrays.asList(2, 3, 4, 5);
        // when
        boolean modified = intSet.addAll(mixed);
        // then
        assertTrue(modified, "addAll must return true when at least one new element is added");
        assertEquals(5, intSet.size(), "Set size must reflect only the newly added elements");
        assertTrue(intSet.containsAll(Arrays.asList(1, 2, 3, 4, 5)), "Set must contain the union of old and new elements");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideBranchCoverageCases")
    void addAllBranchCoverage(List<Object> initialElements, Collection<?> toAdd, boolean expectedResult, String description) {
        // given – populate the set with the initial elements
        objSet.addAll(initialElements);
        // when
        boolean modified = objSet.addAll(toAdd);
        // then
        assertEquals(expectedResult, modified, description);
    }

    @Test
    void addAllNullCollectionThrowsNullPointerException() {
        // The method does not guard against a null argument; the enhanced for‑loop
        // will attempt to obtain an iterator from a null reference, causing NPE.
        assertThrows(NullPointerException.class, () -> objSet.addAll(null), "Passing a null collection must result in NullPointerException");
    }

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void addAllIncompatibleElementTypeThrowsClassCastException() {
        // Using a raw ConcurrentSet and casting it to a generic type forces a runtime
        // ClassCastException when the generic type does not match the collection's element type.
        // raw set
        ConcurrentSet rawSet = new ConcurrentSet();
        // raw collection of Integers
        Collection rawInts = Arrays.asList(1, 2);
        ConcurrentSet<String> stringSet = (ConcurrentSet<String>) rawSet;
        assertThrows(ClassCastException.class, () -> stringSet.addAll(rawInts), "Adding elements of an incompatible type must throw ClassCastException");
    }
}
