package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_subSet_2_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to guarantee isolation.
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help GC and avoid side‑effects if a test forgets to clean up.
        set.clear();
    }

    /**
     * Helper that creates a fresh {@link ConcurrentNavigableSetNullSafe} populated
     *  with the supplied integer values.
     */
    private static NavigableSet<Integer> createSet(Integer... values) {
        NavigableSet<Integer> s = new ConcurrentNavigableSetNullSafe<>();
        for (Integer v : values) {
            s.add(v);
        }
        return s;
    }

    private static Stream<Arguments> normalRangeProvider() {
        return Stream.of(// underlying set {1,2,3,4,5}
        Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, 2, 5, List.of(2, 3, 4), "When the set contains {1,2,3,4,5} and fromElement < toElement, subSet should return a view that includes the lower bound (inclusive) and excludes the upper bound (exclusive)."), Arguments.of(new Integer[] { 1, 2, 3, 4, 5 }, 1, 3, List.of(1, 2), "Subset that starts at the first element and stops before the third element."));
    }

    /**
     * Verify that {@code subSet(from, to)} returns a view that includes the lower bound
     * (inclusive) and excludes the upper bound (exclusive). The view should reflect
     * the ordering of the underlying set, handling {@code null} correctly.
     */
    @Test
    void testSubSetInclusiveExclusive() {
        // from = "banana" (inclusive), to = "cherry" (exclusive)
        SortedSet<String> sub = set.subSet("banana", "cherry");
        // Expected elements: "banana" only
        assertEquals(1, sub.size(), "Subset should contain exactly one element");
        assertTrue(sub.contains("banana"));
        assertFalse(sub.contains("cherry"));
        assertFalse(sub.contains(null));
        // Verify iterator order – should follow natural ordering
        Iterator<String> it = sub.iterator();
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
        // Mutating the subset should affect the original set
        assertTrue(sub.remove("banana"));
        assertFalse(set.contains("banana"));
        assertEquals(3, set.size());
    }

    /**
     * Verify that {@code subSet(null, to)} works when the lower bound is {@code null}
     * (which is treated as the smallest element). The upper bound is exclusive.
     */
    @Test
    void testSubSetFromNullExclusiveUpper() {
        // from = null (inclusive by definition of the method), to = "banana" (exclusive)
        SortedSet<String> sub = set.subSet(null, "banana");
        // Expected elements: null and "apple"
        assertEquals(2, sub.size(), "Subset should contain null and apple");
        assertTrue(sub.contains(null));
        assertTrue(sub.contains("apple"));
        assertFalse(sub.contains("banana"));
        // Iterator should return null first (smallest) then "apple"
        Iterator<String> it = sub.iterator();
        assertNull(it.next());
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
        // Adding a new element within the range should be reflected in the original set
        assertTrue(sub.add("aardvark"));
        assertTrue(set.contains("aardvark"));
        assertEquals(5, set.size());
    }

    /**
     * Verify that {@code subSet(from, null)} works when the upper bound is {@code null}.
     * The method treats the upper bound as exclusive, so {@code null} itself is not
     * included in the result.
     */
    @Test
    void testSubSetToNullExclusiveUpper() {
        // from = "banana" (inclusive), to = null (exclusive)
        SortedSet<String> sub = set.subSet("banana", null);
        // Expected elements: "banana", "cherry"
        assertEquals(2, sub.size(), "Subset should contain banana and cherry");
        assertTrue(sub.contains("banana"));
        assertTrue(sub.contains("cherry"));
        assertFalse(sub.contains(null));
        // Verify order
        Iterator<String> it = sub.iterator();
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
        // Removing via the subset should affect the original set
        assertTrue(sub.remove("cherry"));
        assertFalse(set.contains("cherry"));
        assertEquals(3, set.size());
    }

    /**
     * Verify that a full‑range subset (both bounds {@code null}) returns a view containing
     * only the {@code null} element, because the upper bound is exclusive.
     */
    @Test
    void testSubSetBothNullBounds() {
        // from = null (inclusive), to = null (exclusive) → should contain only null
        SortedSet<String> sub = set.subSet(null, null);
        assertEquals(1, sub.size(), "Subset with both bounds null should contain only the null element");
        assertTrue(sub.contains(null));
        // Mutating the subset should affect the original set
        assertTrue(sub.remove(null));
        assertFalse(set.contains(null));
        assertEquals(3, set.size());
    }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("normalRangeProvider")
//     void testNormalRange(Integer[] initialElements, Integer from, Integer to, List<Integer> expected, String description) {
//         set = createSet(initialElements);
//         @SuppressWarnings("unchecked")
//         SortedSet<Integer> sub = (SortedSet<Integer>) set.subSet(from, to);
//         assertEquals(expected, new ArrayList<>(sub), "Subset view does not match expected range");
//     }

//     @Test
//     void testSubsetOnEmptySet() {
//         // empty set
//         set = createSet();
//         @SuppressWarnings("unchecked")
//         SortedSet<Integer> sub = (SortedSet<Integer>) set.subSet(1, 5);
//         assertTrue(sub.isEmpty(), "Subset of an empty set must be empty");
//     }

//     @Test
//     void testEqualBoundsYieldEmpty() {
//         set = createSet(1, 2, 3, 4, 5);
//         @SuppressWarnings("unchecked")
//         SortedSet<Integer> sub = (SortedSet<Integer>) set.subSet(3, 3);
//         assertTrue(sub.isEmpty(), "When from == to the subset must be empty");
//     }

//     @Test
//     void testInvalidBoundsOrderThrows() {
//         set = createSet(1, 2, 3, 4, 5);
//         assertThrows(IllegalArgumentException.class, () -> set.subSet(10, 5), "fromElement > toElement must raise IllegalArgumentException");
//     }

//     @Test
//     void testNullFromElementThrowsNPE() {
//         set = createSet(1, 2, 3, 4, 5);
//         assertThrows(NullPointerException.class, () -> set.subSet(null, 5), "Null lower bound should raise NullPointerException");
//     }

//     @Test
//     void testNullToElementThrowsNPE() {
//         set = createSet(1, 2, 3, 4, 5);
//         assertThrows(NullPointerException.class, () -> set.subSet(1, null), "Null upper bound should raise NullPointerException");
//     }

//     @Test
//     void testNonExistentLowerBound() {
//         // underlying set {1,3,4,5}
//         set = createSet(1, 3, 4, 5);
//         @SuppressWarnings("unchecked")
//         SortedSet<Integer> sub = (SortedSet<Integer>) set.subSet(2, 5);
//         assertEquals(List.of(3, 4), new ArrayList<>(sub), "When lower bound is absent, view starts at the next higher element");
//     }

//     @Test
//     void testNonExistentUpperBound() {
//         // underlying set {1,2,3,5}
//         set = createSet(1, 2, 3, 5);
//         @SuppressWarnings("unchecked")
//         SortedSet<Integer> sub = (SortedSet<Integer>) set.subSet(2, 4);
//         assertEquals(List.of(2, 3), new ArrayList<>(sub), "When upper bound is absent, view stops before the next higher element");
//     }

//     @Test
//     void testLowerBoundBelowMinimum() {
//         // underlying set {10,20,30}
//         set = createSet(10, 20, 30);
//         @SuppressWarnings("unchecked")
//         SortedSet<Integer> sub = (SortedSet<Integer>) set.subSet(-10, 25);
//         assertEquals(List.of(10, 20), new ArrayList<>(sub), "Lower bound smaller than the smallest element should start at the first element");
//     }

//     @Test
//     void testUpperBoundAboveMaximum() {
//         // underlying set {10,20,30}
//         set = createSet(10, 20, 30);
//         @SuppressWarnings("unchecked")
//         SortedSet<Integer> sub = (SortedSet<Integer>) set.subSet(15, 100);
//         assertEquals(List.of(20, 30), new ArrayList<>(sub), "Upper bound larger than the greatest element should include all elements up to the end");
//     }

//     @Test
//     void testSubsetViewReflectsAdditions() {
//         // underlying set {1,2,3,5}
//         set = createSet(1, 2, 3, 5);
//         // view should be [2,3,5]
//         @SuppressWarnings("unchecked")
//         SortedSet<Integer> sub = (SortedSet<Integer>) set.subSet(2, 6);
//         assertEquals(List.of(2, 3, 5), new ArrayList<>(sub));
//         // add an element that lies inside the view's range
//         assertTrue(sub.add(4), "Adding 4 to the subset view must succeed");
//         // both the view and the original set must now contain 4
//         assertTrue(set.contains(4), "Original set must reflect addition performed via subset view");
//         assertEquals(List.of(2, 3, 4, 5), new ArrayList<>(sub));
//         // final state of the original set
//         assertEquals(List.of(1, 2, 3, 4, 5), new ArrayList<>(set));
//     }

//     @Test
//     void testFromElementIncompatibleType() {
//         set = createSet(1, 2, 3, 4, 5);
//         assertThrows(ClassCastException.class, () -> set.subSet((Integer) (Object) "a", 5), "Passing a non‑comparable lower bound must raise ClassCastException");
//     }

//     @Test
//     void testToElementIncompatibleType() {
//         set = createSet(1, 2, 3, 4, 5);
//         assertThrows(ClassCastException.class, () -> set.subSet(1, (Integer) (Object) "b"), "Passing a non‑comparable upper bound must raise ClassCastException");
//     }

//     @Test
//     void testBothBoundsIncompatibleType() {
//         set = createSet(1, 2, 3, 4, 5);
//         assertThrows(ClassCastException.class, () -> set.subSet((Integer) (Object) "x", (Integer) (Object) "y"), "Both bounds of an incompatible type must raise ClassCastException");
//     }
}