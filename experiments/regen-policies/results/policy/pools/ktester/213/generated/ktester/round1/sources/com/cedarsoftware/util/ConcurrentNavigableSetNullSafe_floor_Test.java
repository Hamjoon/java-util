package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_floor_Test {

    private NavigableSet<Integer> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for each test
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test to avoid cross‑test contamination
        set.clear();
    }

    /**
     * Supplies test data for the natural‑ordering scenarios.
     * Each entry contains:
     *   - a description (used only for readability)
     *   - the elements to pre‑populate the set (may include {@code null})
     *   - the argument passed to {@code floor}
     *   - the expected result (either an {@code Integer} or {@code null})
     */
    private static Stream<Arguments> naturalOrderFloorProvider() {
        return Stream.of(// floor - exact match
        Arguments.of("exact match", List.of(1, 3, 5, 7), 5, 5), // floor - no exact match but lower element exists
        Arguments.of("no exact match, lower exists", List.of(1, 3, 5, 7), 6, 5), // floor - element lower than any entry
        Arguments.of("lower than any entry", List.of(1, 3, 5), 0, null), // floor - null argument when set does not contain null
        Arguments.of("null arg, null absent", List.of(1, 2), null, null), // floor - null argument when set contains a null element
        Arguments.of("null arg, null present", Arrays.asList(null, 2, 4), null, null), // floor - element greater than all entries
        Arguments.of("greater than all", List.of(1, 3, 5, 7), 10, 7), // floor - element equal to maximum element
        Arguments.of("equal to max", List.of(1, 3, 5, 7), 7, 7), // floor - empty set
        Arguments.of("empty set", Collections.emptyList(), 5, null), // floor - set contains only null, non‑null argument
        Arguments.of("only null, non‑null arg", Collections.singletonList(null), 3, null), // floor - set contains only null, null argument
        Arguments.of("only null, null arg", Collections.singletonList(null), null, null));
    }

    /**
     * Test cases that rely on a reverse‑order comparator.
     */
    private static Stream<Arguments> reverseComparatorFloorProvider() {
        return Stream.of(// floor - custom reverse comparator, element between values
        Arguments.of("reverse order, between values", List.of(5, 3, 1), 4, 5), // floor - custom reverse comparator, element lower than any entry
        Arguments.of("reverse order, lower than any", List.of(5, 3, 1), 0, 1));
    }

    /**
     * Verify that {@code floor} returns the element itself when it is present in the set.
     */
    @Test
    void floorReturnsExactMatchWhenPresent() {
        set.add(1);
        set.add(2);
        set.add(3);
        // null is considered greater than any non‑null element
        set.add(null);
        assertEquals(Integer.valueOf(2), set.floor(2), "floor should return the exact element when it exists");
    }

    /**
     * Verify that {@code floor} returns the greatest element less than the supplied key
     * when the exact key is not present.
     */
    @Test
    void floorReturnsGreatestLessThanWhenExactMissing() {
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(null);
        // 25 is not present; the greatest element ≤ 25 is 20
        assertEquals(Integer.valueOf(20), set.floor(25), "floor should return the greatest element less than the key");
    }

    /**
     * Verify that {@code floor(null)} returns {@code null} when the set contains a null element.
     */
    @Test
    void floorOfNullWhenNullIsPresent() {
        set.add(5);
        set.add(null);
        set.add(10);
        assertNull(set.floor(null), "floor(null) should return null when null is stored in the set");
    }

    /**
     * Verify that {@code floor(null)} returns the highest non‑null element when the set does
     * not contain a null element (null is treated as greater than any other element).
     */
    @Test
    void floorOfNullWhenNullIsAbsent() {
        set.add(100);
        set.add(200);
        set.add(300);
        // No explicit null added
        // Since null is considered greater than any other element, the floor of null
        // should be the maximum element currently in the set.
        assertEquals(Integer.valueOf(300), set.floor(null), "floor(null) should return the maximum element when null is not present");
    }

    /**
     * Verify that {@code floor} works correctly with a custom comparator that orders
     * integers by their absolute value.
     */
    @Test
    void floorWithCustomComparator() {
        // Comparator that orders by absolute value, treating null as the greatest value
        NavigableSet<Integer> customSet = new ConcurrentNavigableSetNullSafe<>((a, b) -> {
            if (a == null && b == null)
                return 0;
            // null > any non‑null
            if (a == null)
                return 1;
            if (b == null)
                return -1;
            return Integer.compare(Math.abs(a), Math.abs(b));
        });
        customSet.add(-10);
        customSet.add(5);
        customSet.add(-3);
        customSet.add(null);
        // Absolute values: -3 (3), 5 (5), -10 (10)
        assertEquals(Integer.valueOf(5), customSet.floor(6), "floor should respect the custom ordering (absolute value)");
        assertEquals(null, customSet.floor(null), "floor(null) should still return null when null is present, even with a custom comparator");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("naturalOrderFloorProvider")
    void floorNaturalOrderScenarios(String description, List<Object> initialElements, Integer argument, Integer expected) {
        // Populate the set according to the supplied list (may contain null)
        for (Object elem : initialElements) {
            // The generic type is Integer, but the list may contain null.
            // Suppress unchecked warning because we know the test data matches the type.
            @SuppressWarnings("unchecked")
            Integer value = (Integer) elem;
            set.add(value);
        }
        Integer result = set.floor(argument);
        assertEquals(expected, result, () -> String.format("Scenario '%s' failed: floor(%s) expected %s but got %s", description, argument, expected, result));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reverseComparatorFloorProvider")
    void floorWithReverseComparator(String description, List<Integer> initialElements, Integer argument, Integer expected) {
        // Comparator that orders integers in descending (reverse) order,
        // treating null as the greatest element.
        Comparator<Integer> reverse = (a, b) -> {
            if (a == null && b == null)
                return 0;
            // null > any non‑null
            if (a == null)
                return 1;
            if (b == null)
                return -1;
            // reverse natural order
            return b.compareTo(a);
        };
        NavigableSet<Integer> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        initialElements.forEach(reverseSet::add);
        Integer result = reverseSet.floor(argument);
        assertEquals(expected, result, () -> String.format("Reverse comparator scenario '%s' failed: floor(%s) expected %s but got %s", description, argument, expected, result));
    }

    /**
     * Verify that passing an element of an incompatible type results in {@link ClassCastException}.
     */
    @Test
    void floorWithIncompatibleTypeThrowsClassCastException() {
        set.add(1);
        set.add(2);
        set.add(3);
        // The set holds Integers; supplying a String should cause a ClassCastException.
        // Cast through Object to bypass compile‑time type checking.
        assertThrows(ClassCastException.class, () -> set.floor((Integer) (Object) "string"), "Providing a non‑comparable type to floor should throw ClassCastException");
    }
}
