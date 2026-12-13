package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactSet_toArray_2_Test {

    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh CompactSet for each test.  The default population is
        // overridden inside each test where a specific content is required.
        set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that any lingering references are released.
        if (set != null) {
            set.clear();
        }
    }

    /* --------------------------------------------------------------------- */
    private void populateWithFruit() {
        set.clear();
        set.add("apple");
        set.add("banana");
        set.add("cherry");
    }

    @Test
    void testToArrayWithExactSizeArray() {
        // Passing a zero‑length array forces the implementation to allocate a new array.
        String[] result = set.toArray(new String[0]);
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(set.size(), result.length, "Array length must equal set size");
        // The set is unordered, so we verify the content irrespective of order.
        assertTrue(Arrays.asList(result).containsAll(set), "Result array must contain all elements of the set");
    }

    @Test
    void testToArrayWithLargerArray() {
        // Provide an array larger than the set; the element after the last one must be null.
        String[] supplied = new String[5];
        supplied[4] = "unchanged";
        String[] result = set.toArray(supplied);
        // According to the contract, the same array instance should be returned.
        assertSame(supplied, result, "When the supplied array is large enough, it should be returned");
        // Verify that the first three slots contain the set's elements (order not important).
        assertTrue(Arrays.asList(result).subList(0, set.size()).containsAll(set), "First part of the array must contain all set elements");
        // The element immediately after the last populated slot must be null.
        assertNull(result[set.size()], "Element following the last set element must be null");
        // The remaining slots must retain their original values (if any). In this case,
        // index 4 was pre‑filled with "unchanged" and should stay untouched.
        assertEquals("unchanged", result[4], "Trailing elements beyond the null sentinel must stay unchanged");
    }

    @Test
    void testToArrayWithSmallerArray() {
        // Supply an array that is too small; a new array of the correct size should be created.
        // set size is 3
        String[] supplied = new String[2];
        String[] result = set.toArray(supplied);
        // The returned array must be a new instance (different from the supplied one).
        assertNotSame(supplied, result, "A new array should be allocated when the supplied one is too small");
        assertEquals(set.size(), result.length, "New array length must equal set size");
        // Verify that the new array contains all elements of the set.
        assertTrue(Arrays.asList(result).containsAll(set), "Result array must contain all elements of the set");
    }

    @Test
    void testToArrayWithObjectArray() {
        // The generic method should also work with a super‑type array.
        Object[] result = set.toArray(new Object[0]);
        assertNotNull(result);
        assertEquals(set.size(), result.length);
        assertTrue(Arrays.asList(result).containsAll(set));
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayArraySizeEqualToSetSize() {
        // set now contains 3 elements
        populateWithFruit();
        String[] supplied = new String[3];
        String[] result = set.toArray(supplied);
        // Contract: the supplied array is returned (same instance)
        assertSame(supplied, result, "Array of exact size should be returned unchanged");
        // Verify content (order is not defined)
        assertTrue(Arrays.asList(result).containsAll(set), "Returned array must contain all set elements");
        assertEquals(3, result.length);
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayArraySizeSmallerThanSetSize() {
        populateWithFruit();
        // too small
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);
        // Must be a new array instance
        assertNotSame(supplied, result, "A new array should be allocated when supplied one is too small");
        assertEquals(3, result.length, "New array length must equal set size");
        assertTrue(Arrays.asList(result).containsAll(set), "Result array must contain all set elements");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayArraySizeLargerThanSetSize() {
        populateWithFruit();
        String[] supplied = new String[5];
        // pre‑fill trailing slots to verify they stay unchanged
        supplied[4] = "unchanged";
        String[] result = set.toArray(supplied);
        // Same instance must be returned
        assertSame(supplied, result);
        // First three positions must contain the set elements (order not important)
        List<String> firstPart = Arrays.asList(result).subList(0, set.size());
        assertTrue(firstPart.containsAll(set));
        // Element after the last populated slot must be null
        assertNull(result[set.size()], "Element after the last set element must be null");
        // Remaining slots must retain their original values
        assertEquals("unchanged", result[4], "Trailing elements beyond the null sentinel must stay unchanged");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayIncompatibleComponentType_ClassCastException() {
        populateWithFruit();
        Integer[] supplied = new Integer[0];
        assertThrows(ClassCastException.class, () -> set.toArray(supplied), "Storing String elements into Integer[] must throw ClassCastException");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayNullArrayArgument() {
        populateWithFruit();
        assertThrows(NullPointerException.class, () -> set.toArray((String[]) null), "Passing null array should throw NullPointerException");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayEmptySet() {
        // ensure empty
        set.clear();
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        // According to the contract, the same zero‑length array may be returned
        assertSame(supplied, result, "Empty set with zero‑length array should return the same instance");
        assertEquals(0, result.length);
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayZeroLengthArrayNonEmptySet() {
        populateWithFruit();
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        assertNotSame(supplied, result, "A new array must be allocated when supplied array length is zero");
        assertEquals(3, result.length);
        assertTrue(Arrays.asList(result).containsAll(set));
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayLargerArrayWithPrefilledValues() {
        populateWithFruit();
        String[] supplied = new String[] { "x", "y", "z", "w", "v" };
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        // First three entries must be the set elements (order not important)
        List<String> firstThree = Arrays.asList(result).subList(0, 3);
        assertTrue(firstThree.containsAll(set));
        // Position 3 (index == set.size()) must be null
        assertNull(result[3], "Element at index size must be null");
        // Position 4 must stay unchanged ("v")
        assertEquals("v", result[4], "Trailing element beyond null sentinel must stay unchanged");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArraySupertypeArrayExactSize() {
        populateWithFruit();
        Object[] supplied = new Object[3];
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(3, result.length);
        assertTrue(Arrays.asList(result).containsAll(set));
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArraySupertypeArrayLarger() {
        populateWithFruit();
        Object[] supplied = new Object[] { "a", "b", "c", "d", "e" };
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result);
        // First three positions contain the set elements
        List<Object> firstThree = Arrays.asList(result).subList(0, 3);
        assertTrue(firstThree.containsAll(set));
        // Position 3 must be null
        assertNull(result[3]);
        // Position 4 must stay unchanged ("e")
        assertEquals("e", result[4]);
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayCompatibleInterfaceArray() {
        populateWithFruit();
        CharSequence[] supplied = new CharSequence[3];
        CharSequence[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(3, result.length);
        assertTrue(Arrays.asList(result).containsAll(set));
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayIncompatibleArrayType_ArrayStoreException() {
        populateWithFruit();
        Number[] supplied = new Number[0];
        assertThrows(ArrayStoreException.class, () -> set.toArray(supplied), "Storing String elements into Number[] must throw ArrayStoreException");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testToArrayArraySizeExactlyOneMoreThanSetSize() {
        populateWithFruit();
        String[] supplied = new String[4];
        String[] result = set.toArray(supplied);
        assertSame(supplied, result);
        // First three positions contain the set elements
        List<String> firstThree = Arrays.asList(result).subList(0, 3);
        assertTrue(firstThree.containsAll(set));
        // Fourth position must be null
        assertNull(result[3], "The slot immediately after the last element must be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToArrayNoArg() {
        // This test is kept for completeness; it verifies the default toArray()
        // returns an Object[] of the correct size and content.
        Object[] result = set.toArray();
        assertNotNull(result);
        assertEquals(set.size(), result.length);
        assertTrue(Arrays.asList(result).containsAll(set));
    }
}
