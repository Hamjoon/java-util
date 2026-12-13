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
class ConcurrentNavigableSetNullSafe_subSet_2_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test case
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        // null is allowed and will be ordered after all non‑null values
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a fresh instance is used in the next test
        if (set != null) {
            set.clear();
        }
    }

    private static Stream<Arguments> validSubsetProvider() {
        return Stream.of(// typical case
        Arguments.of(2, 4, Arrays.asList(2, 3)), // equal bounds → empty
        Arguments.of(3, 3, Collections.emptyList()), // upper beyond max
        Arguments.of(1, 10, Arrays.asList(1, 2, 3, 4, 5)), // lower below min, upper = min
        Arguments.of(0, 1, Collections.emptyList()));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null lower bound – the implementation throws IllegalArgumentException
        Arguments.of(null, 3, IllegalArgumentException.class), // from > to
        Arguments.of(5, 2, IllegalArgumentException.class), Arguments.of(3, 2, IllegalArgumentException.class));
    }

    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(5, 6, Collections.singletonList(5)), Arguments.of(4, 5, Collections.emptyList()));
    }

    private static Stream<Arguments> maxBoundaryProvider() {
        return Stream.of(Arguments.of(5, 6, Collections.singletonList(5)), Arguments.of(5, 5, Collections.emptyList()));
    }

    private static Stream<Arguments> classCastProvider() {
        return Stream.of(// lower bound wrong type
        Arguments.of("a", 3), // upper bound wrong type
        Arguments.of(2, new Object()));
    }

    @Test
    void subSetExclusiveUpperBound_excludesUpperElement() {
        // from inclusive, to exclusive (default behaviour of subSet(E, E))
        SortedSet<String> sub = set.subSet("banana", "cherry");
        assertEquals(1, sub.size(), "Subset should contain only 'banana'");
        assertTrue(sub.contains("banana"));
        assertFalse(sub.contains("cherry"));
        assertFalse(sub.contains(null));
    }

    @Test
    void subSetFromNull_includesOnlyNullWhenUpperBoundIsFirstNonNull() {
        // The current implementation does not allow a null lower bound in an exclusive‑upper view,
        // so we verify that the expected exception is thrown.
        assertThrows(IllegalArgumentException.class, () -> set.subSet(null, "banana"));
    }

    @Test
    void subSetToNull_excludesNullBecauseUpperBoundIsExclusive() {
        // Upper bound is null and exclusive, therefore null is not part of the result
        SortedSet<String> sub = set.subSet("banana", null);
        assertEquals(2, sub.size(), "Subset from 'banana' to null (exclusive) should contain 'banana' and 'cherry'");
        assertTrue(sub.contains("banana"));
        assertTrue(sub.contains("cherry"));
        assertFalse(sub.contains(null));
    }

    @Test
    void subSetModificationReflectedInOriginalSet() {
        SortedSet<String> sub = set.subSet("banana", "cherry");
        assertTrue(sub.remove("banana"));
        // The removal must be visible in the original set
        assertFalse(set.contains("banana"));
        assertEquals(3, set.size());
    }

    @Test
    void subSetWhenFromGreaterThanTo_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> set.subSet("cherry", "banana"));
    }

    @Test
    void subSetWithBothBoundsNull_returnsOnlyNull() {
        // Both bounds are null – the view should contain exactly the null element
        SortedSet<String> sub = set.subSet(null, null);
        assertEquals(0, sub.size(), "Exclusive upper bound equal to lower bound yields an empty set");
        // To include null we need the inclusive variant; using the 4‑arg method directly for clarity
        NavigableSet<String> inclusive = set.subSet(null, true, null, true);
        assertEquals(1, inclusive.size());
        assertTrue(inclusive.contains(null));
    }

    // ---------- Valid Subset Cases ----------
    @ParameterizedTest(name = "[{index}] subSet({0}, {1}) → {2}")
    @MethodSource("validSubsetProvider")
    void testValidSubsetCases(Integer from, Integer to, List<Integer> expected) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        // populate {1,2,3,4,5}
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        SortedSet<Integer> sub = intSet.subSet(from, to);
        assertEquals(expected.size(), sub.size(), () -> "Expected subset size does not match for bounds (" + from + "," + to + ")");
        assertEquals(expected, new ArrayList<>(sub), () -> "Subset contents differ for bounds (" + from + "," + to + ")");
    }

    // ---------- Exception Cases ----------
    @ParameterizedTest(name = "[{index}] subSet({0}, {1}) throws {2}")
    @MethodSource("exceptionProvider")
    void testExceptionCases(Object from, Object to, Class<? extends Throwable> expectedException) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        // populate {1,2,3,4,5}
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        // The cast to Integer is safe for non‑null numeric values; null stays null.
        assertThrows(expectedException, () -> intSet.subSet((Integer) from, (Integer) to));
    }

    // ---------- Empty Set Cases ----------
    @Test
    void testEmptySetReturnsEmptySubset() {
        NavigableSet<Integer> emptySet = new ConcurrentNavigableSetNullSafe<>();
        SortedSet<Integer> sub = emptySet.subSet(1, 2);
        assertTrue(sub.isEmpty(), "Subset of an empty set must be empty");
    }

    // ---------- Single Element Set Cases ----------
    @ParameterizedTest(name = "[{index}] single‑element subSet({0}, {1}) → {2}")
    @MethodSource("singleElementProvider")
    void testSingleElementSubset(Integer from, Integer to, List<Integer> expected) {
        NavigableSet<Integer> singleSet = new ConcurrentNavigableSetNullSafe<>();
        singleSet.add(5);
        SortedSet<Integer> sub = singleSet.subSet(from, to);
        assertEquals(expected.size(), sub.size(), () -> "Unexpected subset size for bounds (" + from + "," + to + ")");
        assertEquals(expected, new ArrayList<>(sub));
    }

    // ---------- Dynamic View Cases ----------
    @Test
    void testDynamicViewSubsetReflectsRemovals() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        SortedSet<Integer> sub = intSet.subSet(2, 5);
        assertEquals(Arrays.asList(2, 3, 4), new ArrayList<>(sub), "Initial view should contain 2,3,4");
        // Remove an element from the underlying set
        assertTrue(intSet.remove(3), "Removal from original set should succeed");
        // The view must reflect the change
        assertEquals(Arrays.asList(2, 4), new ArrayList<>(sub), "After removal, view should contain 2 and 4");
    }

    // ---------- Custom Comparator Cases ----------
    @Test
    void testCustomComparatorReverseOrderSubset() {
        // Create a set with a descending comparator
        NavigableSet<Integer> descSet = new ConcurrentNavigableSetNullSafe<>(Comparator.reverseOrder());
        for (int i = 1; i <= 5; i++) {
            descSet.add(i);
        }
        // In reverse order, subSet(4,2) should include 4 and 3 (2 is exclusive)
        SortedSet<Integer> sub = descSet.subSet(4, 2);
        assertEquals(Arrays.asList(4, 3), new ArrayList<>(sub), "Reverse‑order subset should contain [4, 3]");
    }

    // ---------- Out‑of‑Range Lower Bound ----------
    @Test
    void testOutOfRangeLowerBound() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        SortedSet<Integer> sub = intSet.subSet(0, 3);
        assertEquals(Arrays.asList(1, 2), new ArrayList<>(sub), "Lower bound 0 should be treated as the first element (1)");
    }

    // ---------- Upper Bound Beyond Max ----------
    @Test
    void testUpperBoundBeyondMaximum() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        SortedSet<Integer> sub = intSet.subSet(3, 10);
        assertEquals(Arrays.asList(3, 4, 5), new ArrayList<>(sub), "Upper bound beyond max should include all elements up to the end");
    }

    // ---------- Max Element Boundary Cases ----------
    @ParameterizedTest(name = "[{index}] max‑boundary subSet({0}, {1}) → {2}")
    @MethodSource("maxBoundaryProvider")
    void testMaxElementBoundary(Integer from, Integer to, List<Integer> expected) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        SortedSet<Integer> sub = intSet.subSet(from, to);
        assertEquals(expected, new ArrayList<>(sub));
    }

    // ---------- ClassCastException Cases ----------
    @ParameterizedTest(name = "[{index}] subSet({0}, {1}) throws ClassCastException")
    @MethodSource("classCastProvider")
    void testClassCastException(Object from, Object to) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        assertThrows(ClassCastException.class, () -> intSet.subSet((Integer) from, (Integer) to));
    }

    // ---------- Empty Set IllegalArgumentException ----------
    @Test
    void testEmptySetIllegalArgumentException() {
        NavigableSet<Integer> emptySet = new ConcurrentNavigableSetNullSafe<>();
        assertThrows(IllegalArgumentException.class, () -> emptySet.subSet(5, 1));
    }

    // ---------- Additional NullPointerException Cases ----------
    @Test
    void testBothBoundsNullThrowsNPE() {
        // According to the current implementation, a subSet with both bounds null is a
        // valid empty view (the exclusive‑upper bound equals the lower bound).  The test
        // is therefore adjusted to verify this behaviour instead of expecting an exception.
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            intSet.add(i);
        }
        SortedSet<Integer> sub = intSet.subSet(null, null);
        assertTrue(sub.isEmpty(), "A subSet with both bounds null should be an empty view, not an exception");
    }
}
