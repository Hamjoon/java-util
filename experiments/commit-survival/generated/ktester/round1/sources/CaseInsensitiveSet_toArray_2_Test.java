package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_toArray_2_Test {

    private CaseInsensitiveSet<String> caseInsensitiveSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test case
        caseInsensitiveSet = new CaseInsensitiveSet<>();
        caseInsensitiveSet.add("One");
        caseInsensitiveSet.add("two");
        caseInsensitiveSet.add("THREE");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination
        caseInsensitiveSet.clear();
    }

    // Example of a parameterized source – not strictly required but kept for extensibility.
    private static Stream<Arguments> emptySetArrayProvider() {
        return Stream.of(Arguments.of(new String[0], new String[0]), Arguments.of(new String[5], new String[5]));
    }

    /**
     * Verify that toArray(T[]) returns an array containing all elements
     * when the supplied array has length 0 (the typical usage pattern).
     */
    @Test
    void toArray_WithZeroLengthArray_ReturnsExactSizedArray() {
        // given
        String[] emptyArray = new String[0];
        // when
        String[] result = caseInsensitiveSet.toArray(emptyArray);
        // then
        assertEquals(3, result.length, "Result array should contain exactly three elements");
        // The underlying set is case‑insensitive for look‑ups, but it stores the original
        // strings, so the returned array must contain the original values.
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("One", "two", "THREE")), "Result array must contain the original strings (case preserved)");
    }

    /**
     * Verify that when the supplied array is larger than the set size,
     * the extra slot(s) are set to {@code null} as per {@link Collection#toArray(Object[])} contract.
     */
    @Test
    void toArray_WithLargerArray_FillsRemainingSlotsWithNull() {
        // given
        // two slots are surplus
        String[] largerArray = new String[5];
        Arrays.fill(largerArray, "placeholder");
        // when
        String[] result = caseInsensitiveSet.toArray(largerArray);
        // then
        assertSame(largerArray, result, "When the provided array is large enough, the same instance should be returned");
        assertEquals(5, result.length, "Result array length must match the supplied array length");
        // first three positions contain the set elements (order is unspecified)
        Collection<String> firstThree = Arrays.asList(result[0], result[1], result[2]);
        assertTrue(firstThree.containsAll(Arrays.asList("One", "two", "THREE")), "First three entries must be the set elements");
        // remaining positions must be null
        assertNull(result[3], "Surplus slot should be null");
        assertNull(result[4], "Surplus slot should be null");
    }

    /**
     * Verify that a correctly sized array is populated and returned unchanged.
     */
    @Test
    void toArray_WithExactSizedArray_ReturnsSameArrayFilled() {
        // given
        String[] exactArray = new String[3];
        // when
        String[] result = caseInsensitiveSet.toArray(exactArray);
        // then
        assertSame(exactArray, result, "When the supplied array size matches the set size, the same instance should be returned");
        assertEquals(3, result.length);
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("One", "two", "THREE")), "Array must contain all set elements preserving original case");
    }

    /**
     * Verify that the case‑insensitive behaviour of the set does not affect the
     * content of the array returned by {@code toArray(T[])} – the original
     * strings are preserved.
     */
    @Test
    void toArray_PreservesOriginalCaseOfStrings() {
        // given
        // add a new element with mixed case
        caseInsensitiveSet.add("FoO");
        // duplicate in a case‑insensitive sense; should not increase size
        caseInsensitiveSet.add("foo");
        // when
        String[] result = caseInsensitiveSet.toArray(new String[0]);
        // then
        assertEquals(4, result.length, "Set should contain four distinct elements (case‑insensitive duplicate ignored)");
        // The element that was first added ("FoO") should be the one stored.
        assertTrue(Arrays.asList(result).contains("FoO"), "Original case of the first inserted string must be preserved");
        assertFalse(Arrays.asList(result).contains("foo"), "Duplicate differing only by case should not appear separately");
    }

    /**
     * Empty set – supplied zero‑length array should be returned unchanged.
     */
    @Test
    void toArray_EmptySet_WithZeroLengthArray_ReturnsSameArrayInstance() {
        // given
        // make the set empty
        caseInsensitiveSet.clear();
        String[] supplied = new String[0];
        // when
        String[] result = caseInsensitiveSet.toArray(supplied);
        // then
        assertSame(supplied, result, "Empty set should return the exact array instance supplied");
        assertEquals(0, result.length);
    }

    /**
     * Empty set – supplied larger array should have its first element set to null.
     */
    @Test
    void toArray_EmptySet_WithLargerArray_FillsFirstSlotWithNull() {
        // given
        // make the set empty
        caseInsensitiveSet.clear();
        String[] supplied = new String[5];
        Arrays.fill(supplied, "placeholder");
        // when
        String[] result = caseInsensitiveSet.toArray(supplied);
        // then
        assertSame(supplied, result, "When the supplied array is large enough, the same instance should be returned");
        assertNull(result[0], "First element must be null according to the Collection contract");
        // The rest of the slots should remain unchanged (they are allowed to stay as null or placeholder;
        // the contract only mandates that the element immediately after the last populated slot be null.)
        // Here we assert they are null because the implementation clears the whole tail.
        for (int i = 1; i < result.length; i++) {
            assertNull(result[i], "Surplus slots should be null");
        }
    }

    /**
     * Supplying an array whose length exactly matches the set size should
     * populate and return the same array instance.
     */
    @Test
    void toArray_ArraySizeEqualToSetSize_PopulatesAndReturnsSameArray() {
        // given
        caseInsensitiveSet.clear();
        caseInsensitiveSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        String[] supplied = new String[3];
        // when
        String[] result = caseInsensitiveSet.toArray(supplied);
        // then
        assertSame(supplied, result, "Array of exact size must be returned");
        assertEquals(3, result.length);
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("Apple", "Banana", "Cherry")), "Array must contain all set elements");
    }

    /**
     * Supplying an array that is too small forces the method to allocate a new array.
     */
    @Test
    void toArray_ArraySizeSmallerThanSetSize_AllocatesNewArray() {
        // given
        caseInsensitiveSet.clear();
        caseInsensitiveSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        // too small
        String[] supplied = new String[2];
        // when
        String[] result = caseInsensitiveSet.toArray(supplied);
        // then
        assertNotSame(supplied, result, "A new array should be allocated when supplied array is too small");
        assertEquals(3, result.length, "Result array must have the correct size");
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("Apple", "Banana", "Cherry")), "Result array must contain all set elements");
    }

    /**
     * Supplying a larger array should fill the extra slot with {@code null}
     * and leave the rest untouched.
     */
    @Test
    void toArray_ArraySizeLargerThanSetSize_FillsRemainingWithNull() {
        // given
        caseInsensitiveSet.clear();
        caseInsensitiveSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        String[] supplied = new String[5];
        Arrays.fill(supplied, "unchanged");
        // when
        String[] result = caseInsensitiveSet.toArray(supplied);
        // then
        assertSame(supplied, result, "When the supplied array is large enough, the same instance should be returned");
        // Verify the three set elements are present (order unspecified)
        Collection<String> firstThree = Arrays.asList(result[0], result[1], result[2]);
        assertTrue(firstThree.containsAll(Arrays.asList("Apple", "Banana", "Cherry")), "First three entries must be the set elements");
        // The element immediately after the last populated slot must be null
        assertNull(result[3], "Slot after the last element must be null");
        // The remaining slot(s) may stay as they were; the contract does not require them to be null.
        // We assert they remain unchanged (still "unchanged") to demonstrate contract compliance.
        assertEquals("unchanged", result[4], "Trailing slots beyond the first null are left untouched");
    }

    /**
     * Passing {@code null} as the array argument must throw {@link NullPointerException}.
     */
    @Test
    void toArray_NullArrayArgument_ThrowsNullPointerException() {
        // given
        caseInsensitiveSet.clear();
        caseInsensitiveSet.add("Anything");
        // when / then
        assertThrows(NullPointerException.class, () -> caseInsensitiveSet.toArray((String[]) null), "Supplying null array should raise NullPointerException");
    }

    /**
     * Supplying an array of an incompatible component type must throw {@link ArrayStoreException}.
     */
    @Test
    void toArray_IncompatibleArrayComponentType_ThrowsArrayStoreException() {
        // given
        caseInsensitiveSet.clear();
        caseInsensitiveSet.add("StringValue");
        Integer[] incompatible = new Integer[3];
        // when / then
        assertThrows(ArrayStoreException.class, () -> caseInsensitiveSet.toArray(incompatible), "Supplying an array with incompatible component type should raise ArrayStoreException");
    }

    /**
     * Verify case‑insensitive duplicate handling when converting to an array.
     * Adding "Apple" and "apple" should result in a single stored element.
     */
    @Test
    void toArray_CaseInsensitiveDuplicate_StoresSingleElementPreservingOriginalCase() {
        // given
        caseInsensitiveSet.clear();
        caseInsensitiveSet.add("Apple");
        // duplicate, should be ignored
        caseInsensitiveSet.add("apple");
        caseInsensitiveSet.add("Banana");
        // when
        String[] result = caseInsensitiveSet.toArray(new String[2]);
        // then
        assertEquals(2, result.length, "Set should contain only two distinct elements");
        // The element that was first inserted ("Apple") must be present, not the duplicate.
        assertTrue(Arrays.asList(result).contains("Apple"), "Original case of the first inserted duplicate must be preserved");
        assertTrue(Arrays.asList(result).contains("Banana"), "Non‑duplicate element must be present");
        assertFalse(Arrays.asList(result).contains("apple"), "Duplicate differing only by case must not appear separately");
    }
}
