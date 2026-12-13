package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_subSet_Test {

    /**
     * The set used in most tests – created fresh for each test method.
     */
    private ConcurrentNavigableSetNullSafe<String> baseSet;

    /**
     * Common elements used across tests.
     */
    private static final String APPLE = "apple";

    private static final String BANANA = "banana";

    private static final String CHERRY = "cherry";

    private static final String DATE = "date";

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set with a known ordering (natural order) and a known content.
        baseSet = new ConcurrentNavigableSetNullSafe<>();
        baseSet.add(APPLE);
        baseSet.add(BANANA);
        baseSet.add(CHERRY);
        // null is allowed by the class under test
        baseSet.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help the GC and to guarantee isolation between tests.
        if (baseSet != null) {
            baseSet.clear();
        }
    }

    /**
     * Helper to create an integer set (natural order) with optional comparator.
     */
    private ConcurrentNavigableSetNullSafe<Integer> intSet(Comparator<Integer> comp, Integer... values) {
        ConcurrentNavigableSetNullSafe<Integer> set = (comp == null) ? new ConcurrentNavigableSetNullSafe<>() : new ConcurrentNavigableSetNullSafe<>(comp);
        for (Integer v : values) {
            set.add(v);
        }
        // always add the null sentinel
        set.add(null);
        return set;
    }

    @Test
    void subSet_InclusiveBounds_WithNullUpperBound() {
        // Subset from "banana" (inclusive) to null (inclusive) → should contain banana, cherry, null
        NavigableSet<String> sub = baseSet.subSet(BANANA, true, null, true);
        assertEquals(3, sub.size(), "Subset size should be 3");
        assertTrue(sub.contains(BANANA));
        assertTrue(sub.contains(CHERRY));
        assertTrue(sub.contains(null));
        // Verify ordering inside the subset (natural order, null is considered the greatest sentinel)
        Iterator<String> it = sub.iterator();
        assertEquals(BANANA, it.next());
        assertEquals(CHERRY, it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void subSet_ExclusiveLower_InclusiveUpper() {
        // Subset from "apple" (exclusive) to "cherry" (inclusive) → should contain banana, cherry
        NavigableSet<String> sub = baseSet.subSet(APPLE, false, CHERRY, true);
        assertEquals(2, sub.size(), "Subset size should be 2");
        assertTrue(sub.contains(BANANA));
        assertTrue(sub.contains(CHERRY));
        assertFalse(sub.contains(APPLE));
    }

    @Test
    void subSet_BothInclusive_NullOnly() {
        // Subset from null to null (both inclusive) → should contain only the null element
        NavigableSet<String> sub = baseSet.subSet(null, true, null, true);
        assertEquals(1, sub.size(), "Subset containing only null should have size 1");
        assertTrue(sub.contains(null));
    }

    @Test
    void subSet_BothExclusive_EmptyResult() {
        // Subset from "apple" (exclusive) to "banana" (exclusive) → no elements between them
        NavigableSet<String> sub = baseSet.subSet(APPLE, false, BANANA, false);
        assertTrue(sub.isEmpty(), "Subset should be empty when bounds are exclusive and adjacent");
    }

    @Test
    void subSet_IsLiveView_ChangesReflectedInParent() {
        // Obtain a subset that includes "banana" and "cherry"
        NavigableSet<String> sub = baseSet.subSet(BANANA, true, CHERRY, true);
        assertEquals(2, sub.size());
        // Remove an element via the subset view
        assertTrue(sub.remove(CHERRY));
        assertFalse(baseSet.contains(CHERRY), "Removal through subset must affect the original set");
        // Add a new element via the subset view
        assertTrue(sub.add(DATE));
        assertTrue(baseSet.contains(DATE), "Addition through subset must affect the original set");
    }

    @Test
    void subSet_WithCustomComparator() {
        // Comparator that orders strings by length, null is considered length 0
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        // Build a set with the custom comparator and a few elements
        ConcurrentNavigableSetNullSafe<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 1
        lengthSet.add("a");
        // length 2
        lengthSet.add("bb");
        // length 3
        lengthSet.add("ccc");
        // length 0
        lengthSet.add(null);
        // Subset from "bb" (inclusive) to null (exclusive) → should contain "bb", "ccc"
        NavigableSet<String> sub = lengthSet.subSet("bb", true, null, false);
        assertEquals(2, sub.size());
        assertTrue(sub.contains("bb"));
        assertTrue(sub.contains("ccc"));
        assertFalse(sub.contains(null));
        // Verify ordering according to the length comparator
        Iterator<String> it = sub.iterator();
        // length 2
        assertEquals("bb", it.next());
        // length 3
        assertEquals("ccc", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void subSet_NormalBounds_InclusiveLower_ExclusiveUpper() {
        // original set {1,2,3,4,5,6,null}
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6);
        NavigableSet<Integer> sub = set.subSet(1, true, 5, false);
        assertEquals(Arrays.asList(1, 2, 3, 4), new ArrayList<>(sub), "Subset should contain [1,2,3,4]");
    }

    @Test
    void subSet_NormalBounds_ExclusiveLower_InclusiveUpper() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6);
        NavigableSet<Integer> sub = set.subSet(2, false, 6, true);
        assertEquals(Arrays.asList(3, 4, 5, 6), new ArrayList<>(sub), "Subset should contain [3,4,5,6]");
    }

    @Test
    void subSet_NullLower_InclusiveUpper_Exclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        NavigableSet<Integer> sub = set.subSet(null, true, 3, false);
        assertEquals(Arrays.asList(null, 1, 2), new ArrayList<>(sub), "Subset should be [null,1,2]");
    }

    @Test
    void subSet_NullUpper_InclusiveBoth() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 4, 5, 6);
        NavigableSet<Integer> sub = set.subSet(4, true, null, true);
        assertEquals(Arrays.asList(4, 5, 6, null), new ArrayList<>(sub), "Subset should be [4,5,6,null]");
    }

    @Test
    void subSet_BothNull_InclusiveBoth() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6);
        NavigableSet<Integer> sub = set.subSet(null, true, null, true);
        assertEquals(Arrays.asList(null, 1, 2, 3, 4, 5, 6, null), new ArrayList<>(sub), "Subset should contain both null sentinels and all real elements");
    }

    @Test
    void subSet_InvalidBounds_LowerGreaterThanUpper() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(5, true, 2, true), "Lower bound > upper bound must throw IllegalArgumentException");
    }

    @Test
    void subSet_InvalidBounds_BothNullExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(null, false, null, false), "Both bounds null and exclusive is illegal");
    }

    @Test
    void subSet_Mutation_AddElementOutsideRange_ReflectedInParent() {
        // original set {1,2,3,4,5,6,7,null}
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6, 7);
        // [2,3,4]
        NavigableSet<Integer> sub = set.subSet(2, true, 5, false);
        // Adding 7 (outside the original subset range) is allowed because the view is live.
        assertTrue(sub.add(7));
        assertTrue(set.contains(7), "Parent must contain the newly added element");
        // Verify the subset now also contains 7 (it lies after the upper bound, but the view permits it)
        assertTrue(sub.contains(7));
    }

    @Test
    void subSet_Mutation_RemoveElement_ReflectedInParent() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 2, 3, 4);
        // [2,3,4]
        NavigableSet<Integer> sub = set.subSet(2, true, 5, false);
        assertTrue(sub.remove(3));
        assertFalse(set.contains(3), "Removal via subset must affect parent");
        assertEquals(Arrays.asList(2, 4), new ArrayList<>(sub));
    }

    @Test
    void subSet_EmptyBackingSet_ReturnsEmptyView() {
        ConcurrentNavigableSetNullSafe<Integer> empty = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<Integer> sub = empty.subSet(null, true, null, false);
        assertTrue(sub.isEmpty(), "Subset of an empty set must be empty");
    }

    @Test
    void subSet_SingleElement_BothInclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 10);
        NavigableSet<Integer> sub = set.subSet(10, true, 10, true);
        assertEquals(Collections.singletonList(10), new ArrayList<>(sub));
    }

    @Test
    void subSet_SingleElement_BothExclusive_Illegal() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 10);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(10, false, 10, false), "Both exclusive on equal bounds should be illegal");
    }

    @Test
    void subSet_SingleElement_NullLower_InclusiveUpperExclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 10);
        NavigableSet<Integer> sub = set.subSet(null, true, 10, false);
        assertEquals(Collections.singletonList(null), new ArrayList<>(sub));
    }

    @Test
    void subSet_SingleElement_UpperNull_InclusiveBoth() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 10);
        NavigableSet<Integer> sub = set.subSet(10, true, null, true);
        assertEquals(Arrays.asList(10, null), new ArrayList<>(sub));
    }

    @Test
    void subSet_EqualBounds_InclusiveFalse_ExclusiveTrue_Illegal() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(3, true, 3, false));
    }

    @Test
    void subSet_EqualBounds_InclusiveTrue_ExclusiveFalse_Illegal() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(3, false, 3, true));
    }

    @Test
    void subSet_ReverseComparator_NullLower_InclusiveUpperExclusive() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // Set contains [5,4,3,2,1,null] (null sentinel is considered after all real elements)
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(reverse, 1, 2, 3, 4, 5);
        NavigableSet<Integer> sub = set.subSet(null, true, 2, false);
        // Expected order: null sentinel first, then elements greater than 2 (5,4,3)
        assertEquals(Arrays.asList(null, 5, 4, 3), new ArrayList<>(sub));
    }

    @Test
    void subSet_ReverseComparator_ExclusiveLower_NullUpperInclusive() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(reverse, 1, 2, 3, 4, 5);
        NavigableSet<Integer> sub = set.subSet(4, false, null, true);
        // Elements less than 4 in descending order, then null sentinel
        assertEquals(Arrays.asList(3, 2, 1, null), new ArrayList<>(sub));
    }

    @Test
    void subSet_NonExistentUpperBound_InclusiveFalse() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5, 6, 7);
        // 8 not present
        NavigableSet<Integer> sub = set.subSet(2, true, 8, false);
        assertEquals(Arrays.asList(2, 3, 4, 5, 6, 7), new ArrayList<>(sub));
    }

    @Test
    void subSet_NonExistentLowerBound_Exclusive() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        NavigableSet<Integer> sub = set.subSet(-5, false, 3, true);
        assertEquals(Arrays.asList(1, 2, 3), new ArrayList<>(sub));
    }

    @Test
    void subSet_ExclusiveNullLower_InclusiveUpper_Illegal() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3, 4, 5);
        assertThrows(IllegalArgumentException.class, () -> set.subSet(null, false, 5, true), "Exclusive null lower bound with inclusive upper bound is illegal");
    }

    @Test
    void subSet_ViewTypeAndComparatorPreserved() {
        Comparator<Integer> comp = Comparator.comparingInt(i -> i);
        ConcurrentNavigableSetNullSafe<Integer> original = intSet(comp, 1, 2, 3, 4, 5);
        NavigableSet<Integer> sub = original.subSet(2, true, 5, false);
        assertTrue(sub instanceof ConcurrentNavigableSetNullSafe, "Returned subset must be an instance of ConcurrentNavigableSetNullSafe");
        // The comparator of the subset should be the same as the original's (or null for natural order)
        assertEquals(original.comparator(), sub.comparator(), "Comparator must be preserved in the subset view");
    }

    @Test
    void subSet_TypeMismatch_LowerBoundString_UpperBoundInteger() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        assertThrows(ClassCastException.class, () -> set.subSet((Integer) (Object) "a", true, 5, false), "Mixing String lower bound with Integer set must throw ClassCastException");
    }

    @Test
    void subSet_TypeMismatch_UpperBoundString_LowerBoundInteger() {
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(null, 1, 2, 3);
        assertThrows(ClassCastException.class, () -> set.subSet(1, true, (Integer) (Object) "b", false), "Mixing String upper bound with Integer set must throw ClassCastException");
    }

    @Test
    void subSet_TypeMismatch_CustomComparatorStringBounds() {
        Comparator<Integer> comp = Comparator.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> set = intSet(comp, 1, 2, 3);
        assertThrows(ClassCastException.class, () -> set.subSet((Integer) (Object) "alpha", false, (Integer) (Object) "omega", true), "String bounds on integer set with custom comparator must throw ClassCastException");
    }
}
