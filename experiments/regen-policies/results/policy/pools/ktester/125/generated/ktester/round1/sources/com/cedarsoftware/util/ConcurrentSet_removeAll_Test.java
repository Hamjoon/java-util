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
class ConcurrentSet_removeAll_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean instance.
        if (intSet != null) {
            intSet.clear();
        }
        if (stringSet != null) {
            stringSet.clear();
        }
    }

    /**
     * Provides arguments for {@link #removeAllBasicFunctionality}.
     */
    private static Stream<Arguments> basicBooleanCases() {
        return Stream.of(// empty collection → no modification
        Arguments.of(Collections.emptyList(), false, Set.of(1, 2, 3), "Calling removeAll with an empty collection should not modify the set and must return false."), // all elements present → full removal
        Arguments.of(Arrays.asList(1, 2, 3), true, Collections.emptySet(), "All elements of the collection are present in the set. removeAll should remove each one, modify the set, and return true."), // none present → no modification
        Arguments.of(Arrays.asList(4, 5), false, Set.of(1, 2, 3), "None of the elements exist in the set. The set must stay unchanged and the method should return false."), // mixed case → partial removal
        Arguments.of(Arrays.asList(2, 4, 5), true, Set.of(1, 3), "Mixed case: only element 2 exists in the set. The method should remove 2, leave the rest untouched and return true."), // duplicate values → still true because at least one removal succeeds
        Arguments.of(Arrays.asList(2, 2, 2), true, Set.of(1, 3), "Collection contains duplicate values that are present in the set. The first removal succeeds (modifies the set), subsequent removals return false, but the overall method still returns true."));
    }

    /**
     * Provides arguments for {@link #removeAllExceptionScenarios}.
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// null collection argument
        Arguments.of(null, NullPointerException.class, "Passing a null collection should cause a NullPointerException because the method attempts to iterate over a null reference."), // collection that contains a null element
        Arguments.of(Collections.singletonList(null), NullPointerException.class, "The supplied collection contains a null element; ConcurrentSet.remove(null) delegates to the underlying ConcurrentHashMap which does not accept null keys, causing a NullPointerException."));
    }

    @Test
    void removeAllShouldDeleteExistingElementsAndReturnTrue() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // when
        // 6 is not present
        boolean modified = intSet.removeAll(Arrays.asList(2, 4, 6));
        // then
        assertTrue(modified, "removeAll must return true when at least one element is removed");
        assertEquals(3, intSet.size(), "Set size must reflect the removed elements");
        assertTrue(intSet.containsAll(Arrays.asList(1, 3, 5)), "Remaining elements should be 1, 3 and 5");
        assertFalse(intSet.contains(2), "Element 2 must have been removed");
        assertFalse(intSet.contains(4), "Element 4 must have been removed");
    }

    @Test
    void removeAllShouldReturnFalseWhenNoElementsAreRemoved() {
        // given
        intSet.addAll(Arrays.asList(10, 20, 30));
        // when
        boolean modified = intSet.removeAll(Arrays.asList(1, 2, 3));
        // then
        assertFalse(modified, "removeAll must return false when nothing is removed");
        assertEquals(3, intSet.size(), "Set size must stay unchanged");
        assertTrue(intSet.containsAll(Arrays.asList(10, 20, 30)), "Original elements must remain");
    }

    @Test
    void removeAllShouldHandleEmptyCollectionGracefully() {
        // given
        intSet.addAll(Arrays.asList(7, 8, 9));
        // when
        boolean modified = intSet.removeAll(Collections.emptyList());
        // then
        assertFalse(modified, "Calling removeAll with an empty collection should return false");
        assertEquals(3, intSet.size(), "Set size must stay unchanged");
    }

    @Test
    void removeAllShouldRemoveNullElementWhenPresent() {
        // given
        stringSet.addAll(Arrays.asList("a", null, "b"));
        // when
        boolean modified = stringSet.removeAll(Arrays.asList(null, "c"));
        // then
        assertTrue(modified, "removeAll must return true when null is removed");
        assertEquals(2, stringSet.size(), "Set size must reflect removal of null");
        assertTrue(stringSet.contains("a"));
        assertTrue(stringSet.contains("b"));
        assertFalse(stringSet.contains(null), "Null element must have been removed");
        assertFalse(stringSet.contains("c"), "Non‑existent element should not affect the result");
    }

    @Test
    void removeAllShouldBeIdempotentWhenCalledMultipleTimes() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when – first call removes 1 and 2
        boolean firstCall = intSet.removeAll(Arrays.asList(1, 2));
        // when – second call tries to remove the same elements again
        boolean secondCall = intSet.removeAll(Arrays.asList(1, 2));
        // then
        assertTrue(firstCall, "First call should report modification");
        assertFalse(secondCall, "Second call should report no modification because elements are already gone");
        assertEquals(1, intSet.size(), "Only element 3 should remain");
        assertTrue(intSet.contains(3));
    }

    /**
     * Basic functionality tests covering:
     * - empty collection
     * - collection where all elements exist
     * - collection where none exist
     * - mixed collection
     * - collection with duplicate values
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicBooleanCases")
    void removeAllBasicFunctionality(List<Integer> col, boolean expectedResult, Set<Integer> expectedRemaining, String description) {
        // Initialise the set with a known baseline.
        intSet.addAll(Arrays.asList(1, 2, 3));
        // Execute the method under test.
        boolean actualResult = intSet.removeAll(col);
        // Verify the boolean outcome.
        assertEquals(expectedResult, actualResult, description);
        // Verify the final content of the set.
        assertEquals(expectedRemaining.size(), intSet.size(), "Set size after removeAll should match expected remaining elements");
        assertTrue(intSet.containsAll(expectedRemaining), "Set should contain exactly the expected remaining elements");
    }

    /**
     * Tests that passing a {@code null} collection or a collection containing {@code null}
     * elements results in a {@link NullPointerException}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionCases")
    void removeAllExceptionScenarios(Collection<?> col, Class<? extends Throwable> expectedException, String description) {
        // Initialise the set with a known baseline.
        intSet.addAll(Arrays.asList(1, 2, 3));
        // Verify that the expected exception is thrown.
        assertThrows(expectedException, () -> intSet.removeAll(col), description);
    }
}
