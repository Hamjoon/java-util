package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
/* Needed for the static factory method used in the argument providers */
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_subSet_2_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Common test data used in several test cases.
     */
    private static final String APPLE = "apple";

    private static final String BANANA = "banana";

    private static final String CHERRY = "cherry";

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set that contains a null element and three regular strings.
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add(APPLE);
        set.add(BANANA);
        set.add(CHERRY);
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a fresh instance is used for the next test.
        if (set != null) {
            set.clear();
        }
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(arguments(null, 5), arguments(1, null), arguments(null, null));
    }

    private static Stream<Arguments> invalidRangeProvider() {
        return Stream.of(arguments(10, 5), arguments("z", "a"));
    }

    private static Stream<Arguments> validRangeProvider() {
        return Stream.of(arguments(2, 5, Arrays.asList(2, 3, 4)), arguments(1, 1, Collections.emptyList()), arguments(0, 10, Arrays.asList(1, 2, 3, 4, 5, 6)));
    }

    /**
     * Verify that {@code subSet(E, E)} creates a view that is inclusive of the lower bound
     * and exclusive of the upper bound.
     */
    @Test
    void testSubSetInclusiveLowerExclusiveUpper() {
        // Subset from "banana" (inclusive) to "cherry" (exclusive)
        SortedSet<String> sub = set.subSet(BANANA, CHERRY);
        assertEquals(1, sub.size(), "Subset should contain only the lower bound element");
        assertTrue(sub.contains(BANANA));
        assertFalse(sub.contains(CHERRY));
        assertFalse(sub.contains(APPLE));
        assertFalse(sub.contains(null));
        // Verify ordering inside the subset
        Iterator<String> it = sub.iterator();
        assertEquals(BANANA, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * When the upper bound is {@code null}, the exclusive upper bound should omit the
     * sentinel null element while still including all preceding elements.
     */
    @Test
    void testSubSetWithNullUpperBound() {
        // Subset from "banana" (inclusive) to null (exclusive)
        SortedSet<String> sub = set.subSet(BANANA, null);
        assertEquals(2, sub.size(), "Subset should contain banana and cherry, but not null");
        assertTrue(sub.contains(BANANA));
        assertTrue(sub.contains(CHERRY));
        assertFalse(sub.contains(null));
        assertFalse(sub.contains(APPLE));
    }

    /**
     * When the lower bound is {@code null}, the inclusive lower bound should include the
     * sentinel null element. The exclusive upper bound limits the view to elements that
     * sort before the upper bound.
     */
    @Test
    void testSubSetFromNullToNonNull() {
        // Subset from null (inclusive) to "banana" (exclusive)
        SortedSet<String> sub = set.subSet(null, BANANA);
        assertEquals(1, sub.size(), "Subset should contain only the null element");
        assertTrue(sub.contains(null));
        assertFalse(sub.contains(APPLE));
        assertFalse(sub.contains(BANANA));
        assertFalse(sub.contains(CHERRY));
    }

    /**
     * The view returned by {@code subSet} must be live – modifications to the original
     * set are reflected in the subset and vice‑versa.
     */
    @Test
    void testSubSetReflectsChanges() {
        // Subset covering banana..cherry (exclusive upper bound)
        SortedSet<String> sub = set.subSet(BANANA, CHERRY);
        assertEquals(1, sub.size());
        assertTrue(sub.contains(BANANA));
        // Add a new element that falls inside the subset range
        // "blueberry" sorts between banana and cherry
        set.add("blueberry");
        assertTrue(sub.contains("blueberry"));
        assertEquals(2, sub.size());
        // Remove an element via the subset view
        assertTrue(sub.remove(BANANA));
        assertFalse(set.contains(BANANA));
        assertEquals(1, sub.size());
        assertTrue(sub.contains("blueberry"));
    }

    /**
     * Passing a lower bound that is greater than the upper bound must result in an
     * {@link IllegalArgumentException} as defined by {@link NavigableSet#subSet}.
     */
    @Test
    void testSubSetInvalidBoundsThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> set.subSet(CHERRY, BANANA), "Expected IllegalArgumentException when lower bound > upper bound");
    }

    /**
     * Verify that the subset view works correctly when both bounds are {@code null}.
     * The inclusive lower bound and exclusive upper bound together mean the view
     * contains only the sentinel null element.
     */
    @Test
    void testSubSetBothBoundsNull() {
        SortedSet<String> sub = set.subSet(null, null);
        // Since the upper bound is exclusive, the view should be empty.
        assertTrue(sub.isEmpty(), "Subset with both bounds null (exclusive upper) should be empty");
        // Using the four‑argument overload with inclusive upper bound includes null.
        NavigableSet<String> inclusive = set.subSet(null, true, null, true);
        assertEquals(1, inclusive.size());
        assertTrue(inclusive.contains(null));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: subSet({0}, {1}) throws NPE")
    @MethodSource("nullArgumentProvider")
    void testSubSetNullArgumentsThrowNPE(Object from, Object to) {
        NavigableSet<Object> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.add(1);
        intSet.add(2);
        assertThrows(NullPointerException.class, () -> intSet.subSet((Object) from, (Object) to), "subSet should throw NullPointerException when any argument is null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: subSet({0}, {1}) throws IAE")
    @MethodSource("invalidRangeProvider")
    void testSubSetInvalidRangeThrowsException(Object from, Object to) {
        NavigableSet<Comparable> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, 6));
        assertThrows(IllegalArgumentException.class, () -> set.subSet((Comparable) from, (Comparable) to));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: subSet({0}, {1}) expected {2}")
    @MethodSource("validRangeProvider")
    void testSubSetValidRange(Integer from, Integer to, List<Integer> expected) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5, 6));
        SortedSet<Integer> sub = intSet.subSet(from, to);
        assertEquals(expected, new ArrayList<>(sub));
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetOnEmptySetReturnsEmptyView() {
        NavigableSet<Integer> emptySet = new ConcurrentNavigableSetNullSafe<>();
        SortedSet<Integer> sub = emptySet.subSet(1, 2);
        assertTrue(sub.isEmpty(), "Subset of an empty set must be empty");
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetLiveViewAddition() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(3, 4, 5, 6, 7));
        // 3 inclusive, 7 exclusive
        SortedSet<Integer> sub = intSet.subSet(3, 7);
        assertEquals(Arrays.asList(3, 4, 5, 6), new ArrayList<>(sub));
        // Add element within range via original set
        intSet.add(5);
        // Duplicate addition should not change size
        assertEquals(4, sub.size());
        // Add a new element that lies inside the view range
        // already present – no effect
        intSet.add(5);
        // already present – no effect
        intSet.add(6);
        // already present – no effect
        intSet.add(4);
        // Add element 5 (already there) – view unchanged
        assertTrue(sub.contains(5));
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetLiveViewRemoval() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(3, 4, 5, 6, 7));
        SortedSet<Integer> sub = intSet.subSet(3, 7);
        assertTrue(sub.remove(4));
        assertFalse(intSet.contains(4));
        assertEquals(3, sub.size());
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetWithCaseInsensitiveComparator() {
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        NavigableSet<String> ciSet = new ConcurrentNavigableSetNullSafe<>(ci);
        ciSet.addAll(Arrays.asList("a", "b", "c", "d", "e"));
        SortedSet<String> sub = ciSet.subSet("b", "d");
        assertEquals(Arrays.asList("b", "c"), new ArrayList<>(sub));
        // Mixed‑case lower bound should be treated the same as "b"
        SortedSet<String> subMixed = ciSet.subSet("B", "d");
        assertEquals(Arrays.asList("b", "c"), new ArrayList<>(subMixed));
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetWithIncompatibleElementTypesThrowsClassCastException() {
        NavigableSet<Object> mixedSet = new ConcurrentNavigableSetNullSafe<>();
        // Integer
        mixedSet.add(1);
        // String – incomparable with Integer
        mixedSet.add("string");
        assertThrows(ClassCastException.class, () -> mixedSet.subSet(1, 5));
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetExtremeIntegerBounds() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE));
        // MIN_VALUE (inclusive) to MAX_VALUE (exclusive)
        SortedSet<Integer> sub = intSet.subSet(Integer.MIN_VALUE, Integer.MAX_VALUE);
        assertEquals(Arrays.asList(Integer.MIN_VALUE, -1, 0, 1), new ArrayList<>(sub));
        // One below MAX_VALUE to MAX_VALUE (exclusive)
        SortedSet<Integer> sub2 = intSet.subSet(Integer.MAX_VALUE - 1, Integer.MAX_VALUE);
        assertEquals(Collections.singletonList(Integer.MAX_VALUE - 1), new ArrayList<>(sub2));
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetAddOutOfRangeThrowsException() {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // 5 is exclusive
        SortedSet<Integer> sub = set.subSet(2, 5);
        assertThrows(IllegalArgumentException.class, () -> sub.add(5), "Adding element equal to exclusive upper bound must fail");
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetRemoveAbsentElementReturnsFalse() {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(2, 3, 4));
        SortedSet<Integer> sub = set.subSet(2, 5);
        assertFalse(sub.remove(5), "Removing element outside view should return false");
        assertTrue(set.containsAll(Arrays.asList(2, 3, 4)));
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetSizeAfterExternalRemoval() {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, 6, 7));
        // contains 2,3,4,5
        SortedSet<Integer> sub = set.subSet(2, 6);
        assertEquals(4, sub.size());
        // Remove 3 directly from the backing set
        assertTrue(set.remove(3));
        assertEquals(3, sub.size());
        assertFalse(sub.contains(3));
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetLowerBoundBeyondMaximumReturnsEmpty() {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        SortedSet<Integer> sub = set.subSet(10, 20);
        assertTrue(sub.isEmpty(), "Subset where lower bound exceeds all elements must be empty");
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetComparatorThrowsIllegalArgumentException() {
        Comparator<String> badComparator = (a, b) -> {
            if ("bad".equals(a) || "bad".equals(b)) {
                throw new IllegalArgumentException("Bad value encountered");
            }
            return a.compareTo(b);
        };
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(badComparator);
        set.addAll(Arrays.asList("a", "bad", "c"));
        assertThrows(IllegalArgumentException.class, () -> set.subSet("bad", "c"));
    }

    // -----------------------------------------------------------------
    @Test
    void testSubSetComparatorThrowsRuntimeException() {
        Comparator<String> runtimeComparator = (a, b) -> {
            if ("x".equals(a) || "x".equals(b)) {
                throw new RuntimeException("Runtime failure on 'x'");
            }
            return a.compareTo(b);
        };
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(runtimeComparator);
        set.addAll(Arrays.asList("w", "x", "y", "z"));
        assertThrows(RuntimeException.class, () -> set.subSet("x", "z"));
    }
}
