package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toArray_2_Test {

    /**
     * Verify that when the supplied array is large enough to hold all elements,
     * the same array instance is returned and the extra slot is set to {@code null}.
     */
    @Test
    void toArrayReturnsSuppliedArrayWhenLargeEnough() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        // larger than set size (3)
        String[] supplied = new String[5];
        String[] result = set.toArray(supplied);
        // The same array instance must be returned
        assertSame(supplied, result, "Returned array should be the supplied instance");
        // Verify elements are present (order is not defined for a Set, so we compare as lists)
        List<String> asList = Arrays.asList(result);
        assertTrue(asList.containsAll(Arrays.asList("x", "y", "z")), "Result array should contain all set elements");
        // The element after the last should be null
        assertNull(result[3], "Element after the last should be null");
        // The remaining positions (if any) should also be null
        assertNull(result[4], "Trailing elements should be null");
    }

    /**
     * Verify that when the supplied array is too small, a new array of the correct
     * runtime component type and size is created and returned.
     */
    @Test
    void toArrayCreatesNewArrayWhenSuppliedTooSmall() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(10, 20, 30, 40));
        // smaller than set size (4)
        Integer[] small = new Integer[2];
        Integer[] result = set.toArray(small);
        // A new array must be created (different instance)
        assertNotSame(small, result, "Returned array should be a new instance when supplied array is too small");
        assertEquals(4, result.length, "Returned array length must match set size");
        // Verify that all values are present (order not guaranteed)
        List<Integer> asList = Arrays.asList(result);
        assertTrue(asList.containsAll(Arrays.asList(10, 20, 30, 40)), "Result array should contain all set elements");
    }

    /**
     * Verify handling of {@code null} elements – they must appear as {@code null}
     * in the resulting array.
     */
    @Test
    void toArrayPreservesNullElements() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", null, "b"));
        // Use an array of exact size
        String[] exact = new String[3];
        String[] result = set.toArray(exact);
        assertSame(exact, result, "Returned array should be the supplied instance when size matches");
        assertEquals(3, result.length, "Result array length must be 3");
        // Convert to list for easy contains checks
        List<String> asList = Arrays.asList(result);
        assertTrue(asList.containsAll(Arrays.asList("a", "b", null)), "Result array must contain the null element and the other strings");
    }

    /**
     * Verify that when the supplied array is larger than the set size, the element
     * immediately after the last populated slot is set to {@code null} (as per
     * {@link java.util.Collection#toArray(Object[])} contract).
     */
    @Test
    void toArrayExtraSlotIsNullWhenArrayLargerThanSet() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        // larger than set size (2)
        String[] supplied = new String[4];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the supplied instance");
        assertEquals(4, result.length, "Returned array length must be unchanged");
        // The first two positions contain the set elements (order not guaranteed)
        List<String> firstTwo = Arrays.asList(result[0], result[1]);
        assertTrue(firstTwo.containsAll(Arrays.asList("alpha", "beta")), "First two slots must contain the set elements");
        // The slot after the last element must be null
        assertNull(result[2], "Slot after the last element must be null");
        // Any further slots must also be null
        assertNull(result[3], "Trailing slots must be null");
    }

    /**
     * Group: "Array resizing – supplied array smaller than set size"
     * Case: supplied array length 0, set contains [1,2,3].
     * Expected: a new Integer[3] containing the three elements, no trailing null.
     */
    @Test
    void toArrayCreatesNewArrayWhenSuppliedArrayLengthZero() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        Integer[] empty = new Integer[0];
        Integer[] result = set.toArray(empty);
        // A new array must be allocated
        assertNotSame(empty, result, "Result should be a newly allocated array");
        assertEquals(3, result.length, "Result length must equal the set size");
        List<Integer> asList = Arrays.asList(result);
        assertTrue(asList.containsAll(Arrays.asList(1, 2, 3)), "Result array must contain all set elements");
    }

    /**
     * Group: "Array resizing – supplied array smaller than set size"
     * Case: set holds Integer values, caller supplies String[] (smaller than set size).
     * Expected: ClassCastException because the method attempts to cast Integer to String.
     */
    @Test
    void toArrayThrowsClassCastExceptionWhenComponentTypeIncompatible() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2));
        // length < set size, component type String
        String[] stringArray = new String[1];
        assertThrows(ClassCastException.class, () -> set.toArray(stringArray), "A ClassCastException should be thrown when the component type is incompatible");
    }

    /**
     * Group: "Array length equal to set size – no extra null termination"
     * Case: set contains [10, 20] and supplied array length is 2.
     * Expected: same array instance returned, no extra null written.
     */
    @Test
    void toArrayUsesSuppliedArrayWhenExactSize() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(10, 20));
        Integer[] exact = new Integer[2];
        Integer[] result = set.toArray(exact);
        assertSame(exact, result, "Result should be the supplied array when sizes match");
        assertEquals(2, result.length, "Result length must be unchanged");
        List<Integer> asList = Arrays.asList(result);
        assertTrue(asList.containsAll(Arrays.asList(10, 20)), "Result array must contain both elements");
    }

    /**
     * Group: "Array larger than set size – trailing null is written"
     * Case: set contains [5, 6] and supplied array length is 5.
     * Expected: same array instance, element at index 2 (size) is null,
     * remaining slots stay null.
     */
    @Test
    void toArrayWritesTrailingNullWhenSuppliedArrayLargerThanSet() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(5, 6));
        Integer[] supplied = new Integer[5];
        Integer[] result = set.toArray(supplied);
        assertSame(supplied, result, "Result should be the supplied array");
        assertEquals(5, result.length, "Array length must stay the same");
        // Verify the two set elements are present (order not guaranteed)
        List<Integer> firstTwo = Arrays.asList(result[0], result[1]);
        assertTrue(firstTwo.containsAll(Arrays.asList(5, 6)), "First two slots must contain the set elements");
        // Index equal to set size must be null
        assertNull(result[2], "Index equal to set size must be null");
        // Remaining slots should also be null (default state)
        assertNull(result[3], "Trailing slot 3 must be null");
        assertNull(result[4], "Trailing slot 4 must be null");
    }

    /**
     * Group: "Null handling – NullSentinel conversion to real null"
     * Case 1: set = ["alpha", null, "beta"], supplied array length = 3.
     * Expected: same array instance, contains a genuine null at the position where the sentinel was stored.
     */
    @Test
    void toArrayConvertsNullSentinelToRealNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("alpha", null, "beta"));
        String[] supplied = new String[3];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result, "Result should be the supplied array");
        assertEquals(3, result.length, "Result length must equal set size");
        // Count nulls in the result – should be exactly one
        long nullCount = Arrays.stream(result).filter(Objects::isNull).count();
        assertEquals(1, nullCount, "Result array must contain exactly one null element");
        // Ensure the non‑null elements are the expected strings
        List<String> nonNulls = new ArrayList<>();
        for (String s : result) {
            if (s != null)
                nonNulls.add(s);
        }
        assertTrue(nonNulls.containsAll(Arrays.asList("alpha", "beta")), "Result array must contain the non‑null strings");
    }

    /**
     * Group: "Null handling – NullSentinel conversion to real null"
     * Case 2: set = ["x", null, "y"], supplied array length = 5.
     * Expected: same array instance, contains the sentinel‑converted null and a trailing null at index 3.
     */
    @Test
    void toArrayHandlesNullSentinelAndTrailingNullInLargerArray() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("x", null, "y"));
        String[] supplied = new String[5];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result, "Result should be the supplied array");
        assertEquals(5, result.length, "Array length must stay unchanged");
        // should be 3
        int setSize = set.size();
        assertEquals(3, setSize, "Set size must be 3");
        // The element at index == setSize must be null (trailing null)
        assertNull(result[setSize], "Trailing null must be written at index equal to set size");
        // Count total nulls – we expect two (one from sentinel, one trailing)
        long nullCount = Arrays.stream(result).filter(Objects::isNull).count();
        assertEquals(2, nullCount, "Result array must contain exactly two nulls (sentinel + trailing)");
        // Verify that the non‑null elements are the expected strings
        List<String> nonNulls = new ArrayList<>();
        for (String s : result) {
            if (s != null)
                nonNulls.add(s);
        }
        assertTrue(nonNulls.containsAll(Arrays.asList("x", "y")), "Result array must contain the non‑null strings");
    }

    /**
     * Group: "Null array argument – NullPointerException"
     * Case: caller passes {@code null} as the destination array.
     * Expected: method throws {@link NullPointerException} because it accesses {@code a.length}.
     */
    @Test
    void toArrayThrowsNullPointerExceptionWhenArrayIsNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("any"));
        assertThrows(NullPointerException.class, () -> set.toArray((String[]) null), "Passing a null array should result in NullPointerException");
    }
}
