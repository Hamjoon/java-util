package com.cedarsoftware.util;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;
import java.util.Arrays;
import java.util.Iterator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toArray_2_Test {

    private ConcurrentSet<String> stringSet;
    private ConcurrentSet<Integer> intSet;
    // used for mixed‑type scenarios
    private ConcurrentSet<Object> objectSet;

    /**
     * The backing set – wrapped with synchronization for thread safety.
     */
    private final Set<Object> set = java.util.Collections.synchronizedSet(new LinkedHashSet<>());

    /**
     * Sentinel object used to represent a real {@code null} value inside the internal set.
     */
    static final class NullSentinel {
        static final NullSentinel NULL_ITEM = new NullSentinel();

        private NullSentinel() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        stringSet = new ConcurrentSet<>();
        intSet = new ConcurrentSet<>();
        objectSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear sets to avoid cross‑test contamination.
        stringSet.clear();
        intSet.clear();
        objectSet.clear();
    }

    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(
                // case 1: supplied array length 0
                Arguments.of(new Integer[0], new Integer[0]),
                // case 2: supplied array larger than needed – first element set to null
                Arguments.of(new Integer[3], new Integer[]{null, null, null})
        );
    }

    @Test
    void toArrayArrayTooSmallIsReallocated() {
        // given
        stringSet.addAll(Arrays.asList("a", "b"));
        // when
        // smaller than set size (2)
        String[] supplied = new String[1];
        String[] result = stringSet.toArray(supplied);
        // then
        assertNotSame(supplied, result, "A new array should be allocated when supplied array is too small");
        assertEquals(2, result.length, "Resulting array length must match set size");
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("a", "b")), "Result array must contain all set elements");
    }

    @Test
    void toArrayArrayLargerKeepsSameInstanceAndAddsTrailingNull() {
        // given
        stringSet.addAll(Arrays.asList("x", "y"));
        // larger than set size
        String[] supplied = new String[5];
        // when
        String[] result = stringSet.toArray(supplied);
        // then
        assertSame(supplied, result, "When the supplied array is large enough, the same instance should be returned");
        assertEquals("x", result[0], "First element should be present");
        assertEquals("y", result[1], "Second element should be present");
        assertNull(result[2], "Element immediately after the last should be null");
        // The remaining slots are unspecified but must stay null (as Java array default)
        assertNull(result[3]);
        assertNull(result[4]);
    }

    @Test
    void toArrayHandlesNullElementViaSentinel() {
        // given
        stringSet.addAll(Arrays.asList("a", null, "b"));
        // when
        String[] result = stringSet.toArray(new String[0]);
        // then
        assertEquals(3, result.length, "Array length must equal set size");
        assertTrue(Arrays.asList(result).contains(null), "Result array must contain the null element");
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("a", "b")), "Result array must contain the non‑null elements");
    }

    @Test
    void toArrayWithIntegerSetWorksWithGenericType() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        Integer[] result = intSet.toArray(new Integer[0]);
        // then
        assertEquals(3, result.length);
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList(1, 2, 3)));
    }

    @Test
    void toArraySuppliedArrayExactlySizedReturnsSameInstance() {
        // given
        stringSet.addAll(Arrays.asList("alpha", "beta"));
        // exactly the size of the set
        String[] supplied = new String[2];
        // when
        String[] result = stringSet.toArray(supplied);
        // then
        assertSame(supplied, result, "When supplied array size equals set size, the same instance should be returned");
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("alpha", "beta")));
        // No extra null should be appended because a.length == size
        // (the implementation only writes a[size] = null when a.length > size)
    }

    @Test
    void toArrayExactSizedArrayIsReused() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        Integer[] supplied = new Integer[3];
        Integer[] result = intSet.toArray(supplied);
        assertSame(supplied, result, "When the supplied array size matches the set size the same instance must be returned");
        assertArrayEquals(new Integer[]{1, 2, 3}, result);
    }

    @Test
    void toArrayLargerArrayAddsTrailingNull() {
        stringSet.addAll(Arrays.asList("alpha", "beta"));
        // larger than set size
        String[] supplied = new String[5];
        String[] result = stringSet.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("alpha", result[0]);
        assertEquals("beta", result[1]);
        assertNull(result[2], "Element at index == size must be set to null");
        // remaining slots must stay untouched (default null)
        assertNull(result[3]);
        assertNull(result[4]);
    }

    @Test
    void toArraySupertypeObjectArray() {
        objectSet.addAll(Arrays.asList(10, "ten", 10.0));
        Object[] supplied = new Object[3];
        Object[] result = objectSet.toArray(supplied);
        assertSame(supplied, result);
        assertArrayEquals(new Object[]{10, "ten", 10.0}, result);
    }

    @Test
    void toArrayExactStringArray() {
        stringSet.addAll(Arrays.asList("x", "y"));
        String[] supplied = new String[2];
        String[] result = stringSet.toArray(supplied);
        assertSame(supplied, result);
        assertArrayEquals(new String[]{"x", "y"}, result);
    }

    @ParameterizedTest
    @MethodSource("emptySetProvider")
    void toArrayEmptySetHandling(Object[] supplied, Object[] expected) {
        // the set is left empty
        Object[] result = objectSet.toArray(supplied);
        // the implementation returns the supplied array (or a new zero‑length one)
        assertSame(supplied, result);
        assertArrayEquals(expected, result);
    }

    @Test
    void toArrayIncompatibleComponentTypeThrowsClassCastException() {
        stringSet.add("onlyString");
        Integer[] supplied = new Integer[2];
        assertThrows(ClassCastException.class, () -> stringSet.toArray(supplied));
    }

    @Test
    void toArrayZeroLengthArrayForcesAllocation() {
        stringSet.addAll(Arrays.asList("alpha", "beta"));
        String[] zeroLength = new String[0];
        String[] result = stringSet.toArray(zeroLength);
        assertNotSame(zeroLength, result, "Zero‑length array must not be returned");
        assertArrayEquals(new String[]{"alpha", "beta"}, result);
    }

    @Test
    void toArrayLargerPreFilledArrayLeavesTailUnchanged() {
        objectSet.addAll(Arrays.asList("one", "two"));
        Object[] supplied = new Object[]{"keep1", "keep2", "keep3", "keep4"};
        Object[] result = objectSet.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("one", result[0]);
        assertEquals("two", result[1]);
        assertNull(result[2], "Element at index == size must be null");
        assertEquals("keep4", result[3], "Elements beyond size must remain unchanged");
    }

    @Test
    void toArrayLargerArrayReuseSameInstance() {
        intSet.addAll(Arrays.asList(1, 2, 3));
        Integer[] supplied = new Integer[]{1, 2, 3, 4, 5};
        Integer[] result = intSet.toArray(supplied);
        assertSame(supplied, result, "The original array instance must be returned");
        assertArrayEquals(new Integer[]{1, 2, 3, null, 5}, result);
    }

    @Test
    void toArrayNullSentinelWithLargerArray() {
        objectSet.addAll(Arrays.asList("present", null));
        Object[] supplied = new Object[]{"first", "second", "third"};
        Object[] result = objectSet.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("present", result[0]);
        assertNull(result[1], "Sentinel must be translated to real null");
        assertNull(result[2], "Trailing null at index == size");
    }

    @Test
    void toArrayNullArrayArgumentThrowsNPE() {
        stringSet.add("anything");
        // Cast null to the expected array type to disambiguate the overload.
        assertThrows(NullPointerException.class, () -> stringSet.toArray((String[]) null));
    }
}