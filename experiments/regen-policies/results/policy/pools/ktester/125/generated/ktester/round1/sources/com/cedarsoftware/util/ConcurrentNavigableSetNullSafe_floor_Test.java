package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_floor_Test {

    /**
     * Set used for the natural‑ordering tests.
     */
    private NavigableSet<String> naturalSet;

    /**
     * Set used for the comparator‑ordering tests.
     */
    private NavigableSet<String> lengthSet;

    @BeforeEach
    void setupBeforeEach() {
        // Natural ordering set – contains a mixture of values and a null.
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        // sentinel handling is exercised here
        naturalSet.add(null);
        // Comparator that orders strings by length (null is considered length 0).
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        lengthSet.add("kiwi");
        // length 5
        lengthSet.add("apple");
        // length 6
        lengthSet.add("banana");
        // length 0
        lengthSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination.
        if (naturalSet != null) {
            naturalSet.clear();
        }
        if (lengthSet != null) {
            lengthSet.clear();
        }
    }

    /**
     * Provides test data for the "basic behavior" group.
     * The underlying set contains [5, 10, 15] and a null sentinel.
     */
    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// floor(null) → null
        Arguments.of(null, null, "Calling floor(null) should return null because the null sentinel is masked internally."), // floor(5) → 5
        Arguments.of(5, 5, "Exact element exists, should be returned."), // floor(7) → 5
        Arguments.of(7, 5, "No exact match, greatest element ≤ 7 is 5."), // floor(1) → null
        Arguments.of(1, null, "Element smaller than any stored value should return null."));
    }

    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(Arguments.of(10, null, "Empty set, non‑null query returns null."), Arguments.of(null, null, "Empty set, null query returns null."));
    }

    private static Stream<Arguments> greaterThanMaxProvider() {
        return Stream.of(Arguments.of(20, 15, "Query greater than max should return the greatest element ≤ query."));
    }

    private static Stream<Arguments> equalToMaxProvider() {
        return Stream.of(Arguments.of(15, 15, "Exact match with the maximum element."));
    }

    private static Stream<Arguments> betweenTwoValuesProvider() {
        return Stream.of(Arguments.of(12, 10, "Value between two stored elements should return the lower one."));
    }

    private static Stream<Arguments> onlyNullProvider() {
        return Stream.of(Arguments.of("any", null, "Only null sentinel present; any non‑null query returns null."), Arguments.of(null, null, "Only null sentinel present; null query returns null."));
    }

    @Test
    void floorReturnsExactMatchWhenElementExists() {
        assertEquals("banana", naturalSet.floor("banana"));
        assertEquals("apple", naturalSet.floor("apple"));
    }

    @Test
    void floorReturnsLowerElementWhenExactMatchMissing() {
        // "blueberry" would be after "banana" but before "cherry" alphabetically.
        assertEquals("banana", naturalSet.floor("blueberry"));
    }

    @Test
    void floorReturnsNullWhenNullIsPresentAndQueried() {
        // The set contains a null sentinel; floor(null) should return null.
        assertNull(naturalSet.floor(null));
    }

    @Test
    void floorReturnsGreatestElementLessThanNullWhenNullAbsent() {
        // Remove the null sentinel first.
        naturalSet.remove(null);
        // With no null in the set, floor(null) should return the greatest element
        // that is less than the sentinel (i.e., the highest element in natural order).
        assertEquals("cherry", naturalSet.floor(null));
    }

    @Test
    void floorOnEmptySetReturnsNull() {
        NavigableSet<String> empty = new ConcurrentNavigableSetNullSafe<>();
        assertNull(empty.floor("any"));
        assertNull(empty.floor(null));
    }

    @Test
    void floorWithComparatorExactMatch() {
        // Length‑based ordering: null (0), kiwi (4), apple (5), banana (6)
        assertEquals("apple", lengthSet.floor("apple"));
        assertEquals(null, lengthSet.floor(null));
    }

    @Test
    void floorWithComparatorWhenExactMatchMissing() {
        // Query a string of length 5 that is not present – e.g., "pear".
        // The greatest element with length ≤5 is "apple" (length 5).
        assertEquals("apple", lengthSet.floor("pear"));
    }

    @Test
    void floorWithComparatorNullSentinel() {
        // The set contains a null sentinel (treated as length 0).
        assertNull(lengthSet.floor(null));
    }

    @Test
    void floorWithComparatorWhenOnlyShorterElementsExist() {
        // Query a string longer than any element in the set.
        assertEquals("banana", lengthSet.floor("supercalifragilistic"));
    }

    @Test
    void floorWithComparatorWhenNoElementIsLessThanOrEqual() {
        // Remove null sentinel to test the lower bound.
        lengthSet.remove(null);
        // Query a string of length 0 (null would have been the only candidate).
        assertNull(lengthSet.floor(null));
    }

    @ParameterizedTest(name = "[{index}] floor({0}) → {1}")
    @MethodSource("basicBehaviorProvider")
    void floorBasicBehavior(Integer query, Integer expected, String description) {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(5);
        set.add(10);
        set.add(15);
        // null sentinel
        set.add(null);
        Integer result = set.floor(query);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] empty set floor({0}) → {1}")
    @MethodSource("emptySetProvider")
    void floorOnEmptySet(Integer query, Integer expected, String description) {
        NavigableSet<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        assertEquals(expected, empty.floor(query), description);
    }

    @ParameterizedTest(name = "[{index}] floor({0}) → {1}")
    @MethodSource("greaterThanMaxProvider")
    void floorElementGreaterThanMax(Integer query, Integer expected, String description) {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(5, 10, 15));
        assertEquals(expected, set.floor(query), description);
    }

    @ParameterizedTest(name = "[{index}] floor({0}) → {1}")
    @MethodSource("equalToMaxProvider")
    void floorElementEqualToMax(Integer query, Integer expected, String description) {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(5, 10, 15));
        assertEquals(expected, set.floor(query), description);
    }

    @ParameterizedTest(name = "[{index}] floor({0}) → {1}")
    @MethodSource("betweenTwoValuesProvider")
    void floorElementBetweenTwoValues(Integer query, Integer expected, String description) {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(5, 10, 15));
        assertEquals(expected, set.floor(query), description);
    }

    @ParameterizedTest(name = "[{index}] onlyNullSet floor({0}) → {1}")
    @MethodSource("onlyNullProvider")
    void floorSetContainsOnlyNull(Object query, Object expected, String description) {
        NavigableSet<Object> set = new ConcurrentNavigableSetNullSafe<>();
        // only sentinel
        set.add(null);
        assertEquals(expected, set.floor(query), description);
    }

    @Test
    void floorIncompatibleTypeThrowsClassCastException() {
        // Use a raw NavigableSet to bypass compile‑time generic checking.
        @SuppressWarnings("rawtypes")
        NavigableSet intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        // The set expects Integer; passing a String should cause ClassCastException at runtime.
        assertThrows(ClassCastException.class, () -> intSet.floor("string"));
    }

    @Test
    void floorComparatorThrowsIllegalArgumentException() {
        // Comparator that throws IllegalArgumentException when the key equals 42.
        Comparator<Integer> explodingComparator = (a, b) -> {
            if (Objects.equals(a, 42) || Objects.equals(b, 42)) {
                throw new IllegalArgumentException("42 not allowed");
            }
            return Integer.compare(a, b);
        };
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>(explodingComparator);
        set.addAll(Arrays.asList(10, 20, 30));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> set.floor(42));
        assertEquals("42 not allowed", ex.getMessage());
    }

    @Test
    void floorCustomComparatorCaseInsensitiveStrings() {
        // Case‑insensitive ordering.
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        NavigableSet<String> ciSet = new ConcurrentNavigableSetNullSafe<>(caseInsensitive);
        ciSet.add("apple");
        // note the capital C
        ciSet.add("Cherry");
        // "Banana" (case‑insensitive) falls between "apple" and "Cherry"
        assertEquals("apple", ciSet.floor("Banana"));
        // "aardvark" is less than any element in the set (case‑insensitively)
        assertNull(ciSet.floor("aardvark"));
    }
}
