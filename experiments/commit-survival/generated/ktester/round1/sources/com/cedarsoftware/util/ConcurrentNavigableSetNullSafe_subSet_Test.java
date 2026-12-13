package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_subSet_Test {

    /**
     * The set used in most tests – created with the default (natural) ordering.
     */
    private NavigableSet<String> set;

    /**
     * A set created with a length‑based comparator – used for a specific test case.
     */
    private NavigableSet<String> lengthOrderedSet;

    @BeforeEach
    void setupBeforeEach() {
        // Natural ordering set
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        // null is allowed by the class
        set.add(null);
        set.add("date");

        // Length‑based ordering set – useful for verifying that the comparator is preserved
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthOrderedSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        lengthOrderedSet.add("kiwi");
        // length 5
        lengthOrderedSet.add("apple");
        // length 6
        lengthOrderedSet.add("banana");
        // length 0 (null)
        lengthOrderedSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination.
        if (set != null) {
            set.clear();
        }
        if (lengthOrderedSet != null) {
            lengthOrderedSet.clear();
        }
    }

    private static Stream<Arguments> basicRangeProvider() {
        return Stream.of(
                Arguments.of(
                        "Both bounds are non‑null. The subset should contain every element ≥ 'apple' (inclusive) and < 'date' (exclusive). The null element, which is masked to the lowest possible value, is also present because it lies before 'date' and after 'apple'.",
                        "apple", true, "date", false,
                        Arrays.asList("apple", "banana", "cherry", null)
                ),
                Arguments.of(
                        "Exclusive lower bound ('banana') and inclusive upper bound ('cherry') – only 'cherry' satisfies the range.",
                        "banana", false, "cherry", true,
                        Collections.singletonList("cherry")
                )
        );
    }

    private static Stream<Arguments> nullLowerInclusiveProvider() {
        return Stream.of(
                Arguments.of(
                        "Lower bound is null and inclusive, upper bound is 'banana' exclusive. The subset should contain the masked‑null element and any element strictly less than 'banana' (i.e., 'apple').",
                        null, true, "banana", false,
                        Arrays.asList(null, "apple")
                )
        );
    }

    private static Stream<Arguments> nullLowerExclusiveProvider() {
        return Stream.of(
                Arguments.of(
                        "Lower bound is null but exclusive, so the masked‑null element is omitted. Upper bound 'apple' is inclusive, therefore only 'apple' is present.",
                        null, false, "apple", true,
                        Collections.singletonList("apple")
                )
        );
    }

    /**
     * Verify that inclusive / exclusive flags work as documented.
     */
    @Test
    void testSubSetInclusiveExclusive() {
        // from "banana" (inclusive) to "date" (exclusive) → should contain banana & cherry
        NavigableSet<String> sub = set.subSet("banana", true, "date", false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains("banana"));
        assertTrue(sub.contains("cherry"));
        assertFalse(sub.contains("date"));
        assertFalse(sub.contains("apple"));
        assertFalse(sub.contains(null));

        // from "banana" (exclusive) to "date" (inclusive) → should contain cherry & date
        NavigableSet<String> sub2 = set.subSet("banana", false, "date", true);
        assertEquals(2, sub2.size());
        assertTrue(sub2.contains("cherry"));
        assertTrue(sub2.contains("date"));
        assertFalse(sub2.contains("banana"));
    }

    /**
     * Sub‑sets that involve {@code null} as one or both bounds.
     */
    @Test
    void testSubSetWithNullBounds() {
        // from "banana" (inclusive) to null (inclusive) → banana, cherry, null
        NavigableSet<String> sub = set.subSet("banana", true, null, true);
        assertEquals(3, sub.size());
        assertTrue(sub.contains("banana"));
        assertTrue(sub.contains("cherry"));
        assertTrue(sub.contains(null));
        assertFalse(sub.contains("apple"));
        assertFalse(sub.contains("date"));

        // from null (inclusive) to null (inclusive) → only null
        NavigableSet<String> nullOnly = set.subSet(null, true, null, true);
        assertEquals(1, nullOnly.size());
        assertTrue(nullOnly.contains(null));

        // from null (exclusive) to "banana" (exclusive) → should be empty
        NavigableSet<String> empty = set.subSet(null, false, "banana", false);
        assertTrue(empty.isEmpty());
    }

    /**
     * Verify that an empty sub‑set is returned when the range does not intersect any elements.
     */
    @Test
    void testSubSetEmptyResult() {
        // Range completely before the first element ("apple")
        NavigableSet<String> before = set.subSet("aardvark", true, "apple", false);
        assertTrue(before.isEmpty());

        // Range completely after the last element (null is considered greater than any non‑null)
        NavigableSet<String> after = set.subSet(null, false, "zzzz", true);
        assertTrue(after.isEmpty());
    }

    /**
     * Ensure that the comparator supplied to the original set is retained in the returned sub‑set.
     */
    @Test
    void testSubSetPreservesComparator() {
        // Length‑based ordering: null (length 0) → kiwi (4) → apple (5) → banana (6)
        NavigableSet<String> sub = lengthOrderedSet.subSet(null, true, "banana", true);
        assertEquals(4, sub.size());

        // Verify ordering via iterator
        Iterator<String> it = sub.iterator();
        assertNull(it.next());          // length 0
        assertEquals("kiwi", it.next()); // length 4
        assertEquals("apple", it.next()); // length 5
        assertEquals("banana", it.next()); // length 6

        // The comparator of the sub‑set must be the same instance as the original comparator
        assertSame(lengthOrderedSet.comparator(), sub.comparator());
    }

    /**
     * A regression test for the {@code SortedSet} overload that delegates to the 4‑argument version.
     */
    @Test
    void testSortedSetSubSetDelegatesCorrectly() {
        // The SortedSet version is defined as: subSet(from, to) → subSet(from, true, to, false)
        // inclusive lower, exclusive upper
        SortedSet<String> sortedSub = set.subSet("banana", "date");
        assertEquals(2, sortedSub.size());
        assertTrue(sortedSub.contains("banana"));
        assertTrue(sortedSub.contains("cherry"));
        assertFalse(sortedSub.contains("date"));
    }

    /**
     * Basic range with non‑null bounds (two cases).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicRangeProvider")
    void testBasicRangeWithNonNullBounds(String description,
                                         String from, boolean fromInc,
                                         String to, boolean toInc,
                                         List<String> expected) {
        NavigableSet<String> sub = set.subSet(from, fromInc, to, toInc);
        assertEquals(expected.size(), sub.size(), "Size mismatch");
        expected.forEach(e -> assertTrue(sub.contains(e), "Expected element missing: " + e));
    }

    /**
     * Null lower bound inclusive.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullLowerInclusiveProvider")
    void testNullLowerBoundInclusive(String description,
                                     String from, boolean fromInc,
                                     String to, boolean toInc,
                                     List<String> expected) {
        NavigableSet<String> sub = set.subSet(from, fromInc, to, toInc);
        assertEquals(expected.size(), sub.size());
        expected.forEach(e -> assertTrue(sub.contains(e), "Missing element: " + e));
    }

    /**
     * Null lower bound exclusive.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullLowerExclusiveProvider")
    void testNullLowerBoundExclusive(String description,
                                     String from, boolean fromInc,
                                     String to, boolean toInc,
                                     List<String> expected) {
        NavigableSet<String> sub = set.subSet(from, fromInc, to, toInc);
        assertEquals(expected.size(), sub.size());
        expected.forEach(e -> assertTrue(sub.contains(e), "Missing element: " + e));
    }

    /**
     * Null upper bound with a non‑empty lower bound (expected empty).
     */
    @Test
    void testNullUpperBoundNonEmptyLower() {
        // Upper bound is null (the lowest element). Any non‑null lower bound is greater than the upper bound.
        NavigableSet<String> sub = set.subSet("apple", true, null, false);
        assertTrue(sub.isEmpty(), "Subset should be empty when upper bound is null and lower bound is non‑null");
    }

    /**
     * Both bounds null inclusive.
     */
    @Test
    void testBothBoundsNullInclusive() {
        NavigableSet<String> sub = set.subSet(null, true, null, true);
        assertEquals(1, sub.size());
        assertTrue(sub.contains(null));
    }

    /**
     * Both bounds null exclusive (empty).
     */
    @Test
    void testBothBoundsNullExclusive() {
        NavigableSet<String> sub = set.subSet(null, false, null, false);
        assertTrue(sub.isEmpty());
    }

    /**
     * Invalid range should throw IllegalArgumentException.
     */
    @Test
    void testInvalidRangeThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> set.subSet("date", true, "banana", true));
    }

    /**
     * Empty underlying set returns an empty subset regardless of bounds.
     */
    @Test
    void testEmptyUnderlyingSet() {
        NavigableSet<String> emptyBase = new ConcurrentNavigableSetNullSafe<>();
        // No elements added – the set is empty.
        NavigableSet<String> sub = emptyBase.subSet("apple", true, "cherry", false);
        assertTrue(sub.isEmpty(), "Subset of an empty set must be empty");
    }

    /**
     * Custom comparator (reverse order) with null lower bound inclusive.
     */
    @Test
    void testCustomComparatorWithNullLowerBound() {
        // Reverse‑order comparator – null is still treated as the lowest sentinel.
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.add("apple");
        reverseSet.add("banana");
        reverseSet.add(null);

        // From null (inclusive) to "banana" (exclusive) → should contain "apple" and null,
        // ordered according to the reverse comparator ("apple" then null).
        NavigableSet<String> sub = reverseSet.subSet(null, true, "banana", false);
        assertEquals(2, sub.size());
        List<String> expectedOrder = Arrays.asList("apple", null);
        Iterator<String> it = sub.iterator();
        expectedOrder.forEach(expected -> assertEquals(expected, it.next()));
    }

    /**
     * Incompatible fromElement type throws ClassCastException.
     */
    @Test
    void testIncompatibleFromElementTypeThrowsClassCastException() {
        assertThrows(ClassCastException.class,
                () -> set.subSet((String) (Object) 123, true, "banana", false));
    }

    /**
     * Incompatible toElement type throws ClassCastException.
     */
    @Test
    void testIncompatibleToElementTypeThrowsClassCastException() {
        assertThrows(ClassCastException.class,
                () -> set.subSet("apple", true, (String) (Object) 456, true));
    }

    /**
     * Both bounds incompatible types throws ClassCastException.
     */
    @Test
    void testBothBoundsIncompatibleTypesThrowClassCastException() {
        assertThrows(ClassCastException.class,
                () -> set.subSet((String) (Object) 1, false, (String) (Object) 2, false));
    }
}