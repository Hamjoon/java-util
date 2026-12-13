package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_toArray_2_Test {

    private CaseInsensitiveSet<String> stringSet;

    private CaseInsensitiveSet<Object> mixedSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set with known insertion order (used by some existing tests)
        stringSet = new CaseInsensitiveSet<>();
        stringSet.add("One");
        stringSet.add("Two");
        stringSet.add("Three");
        // Initialise a mixed‑type set (used by some existing tests)
        mixedSet = new CaseInsensitiveSet<>();
        mixedSet.add("Apple");
        mixedSet.add(42);
        mixedSet.add("banana");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        stringSet = null;
        mixedSet = null;
    }

    /**
     * Helper to create a set with the three case‑insensitive strings used
     * throughout the JSON test cases.
     */
    private static CaseInsensitiveSet<String> createThreeElementSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("apple");
        set.add("Banana");
        set.add("Cherry");
        return set;
    }

    @Test
    void testToArrayExactSize() {
        String[] supplied = new String[3];
        String[] result = stringSet.toArray(supplied);
        // When the supplied array is exactly the right size, the same instance is returned
        assertSame(supplied, result, "Returned array should be the supplied array when size matches");
        // Verify order and content
        assertArrayEquals(new String[] { "One", "Two", "Three" }, result);
    }

    @Test
    void testToArraySmallerArray() {
        // smaller than the set size
        String[] supplied = new String[2];
        String[] result = stringSet.toArray(supplied);
        // A new array should be allocated because the supplied one is too small
        assertNotSame(supplied, result, "Returned array should be a new array when supplied array is too small");
        assertEquals(3, result.length, "Resulting array length must match the set size");
        // Verify the elements and order
        assertArrayEquals(new String[] { "One", "Two", "Three" }, result);
    }

    @Test
    void testToArrayLargerArray() {
        // larger than the set size
        String[] supplied = new String[5];
        String[] result = stringSet.toArray(supplied);
        // The same array should be returned, with a null sentinel after the last element
        assertSame(supplied, result, "Returned array should be the supplied array when it is large enough");
        assertEquals(5, result.length, "Array length must remain unchanged");
        // Expected content: first three positions filled, the rest null
        String[] expected = new String[] { "One", "Two", "Three", null, null };
        assertArrayEquals(expected, result);
    }

    @Test
    void testToArrayWithMixedTypes() {
        Object[] result = mixedSet.toArray(new Object[0]);
        // The set contains three distinct elements
        assertEquals(3, result.length);
        // Order is insertion order
        assertEquals("Apple", result[0]);
        assertEquals(42, result[1]);
        assertEquals("banana", result[2]);
    }

    @Test
    void testCaseInsensitiveBehaviour() {
        // Adding a duplicate string with different case should not increase size
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.add("Hello");
        // duplicate, different case
        ciSet.add("hello");
        assertEquals(1, ciSet.size(), "Duplicate (case‑insensitive) element should not increase size");
        String[] array = ciSet.toArray(new String[0]);
        assertEquals(1, array.length);
        // Original case should be preserved
        assertEquals("Hello", array[0]);
    }

    @Test
    void testToArraySufficientArraySize() {
        // Group: toArray with sufficient array size
        CaseInsensitiveSet<String> set = createThreeElementSet();
        String[] supplied = new String[5];
        String[] result = set.toArray(supplied);
        // Same instance should be returned
        assertSame(supplied, result, "Returned array should be the supplied array when it is large enough");
        // Verify content and null padding
        String[] expected = new String[] { "apple", "Banana", "Cherry", null, null };
        assertArrayEquals(expected, result);
    }

    @Test
    void testToArrayInsufficientArraySize() {
        // Group: toArray with insufficient array size
        CaseInsensitiveSet<String> set = createThreeElementSet();
        String[] supplied = new String[2];
        String[] result = set.toArray(supplied);
        // A new array must be allocated
        assertNotSame(supplied, result, "Returned array should be a new array when supplied array is too small");
        assertEquals(3, result.length, "Resulting array length must match the set size");
        assertArrayEquals(new String[] { "apple", "Banana", "Cherry" }, result);
    }

    @Test
    void testToArrayEmptySet() {
        // Group: toArray on empty set
        CaseInsensitiveSet<String> emptySet = new CaseInsensitiveSet<>();
        String[] supplied = new String[0];
        String[] result = emptySet.toArray(supplied);
        // Result should be an empty array (may be the same instance)
        assertEquals(0, result.length, "Empty set must produce an empty array");
    }

    @Test
    void testToArrayNullArrayArgument() {
        // Group: toArray with null array argument
        CaseInsensitiveSet<String> set = createThreeElementSet();
        // Cast null to the expected array type to avoid ambiguity with the
        // Collection.toArray(IntFunction) overload.
        assertThrows(NullPointerException.class, () -> set.toArray((String[]) null), "Passing null should throw NullPointerException");
    }

    @Test
    void testToArrayIncompatibleArrayComponentType() {
        // Group: toArray with incompatible array component type
        CaseInsensitiveSet<String> set = createThreeElementSet();
        Integer[] supplied = new Integer[5];
        assertThrows(ArrayStoreException.class, () -> set.toArray(supplied), "Supplying an array of an incompatible component type must throw ArrayStoreException");
    }

    @Test
    void testToArrayExactArraySize() {
        // Group: toArray with exact array size
        CaseInsensitiveSet<String> set = createThreeElementSet();
        String[] supplied = new String[3];
        String[] result = set.toArray(supplied);
        // Same instance should be returned without trailing nulls
        assertSame(supplied, result, "Exact‑size array should be returned unchanged");
        assertArrayEquals(new String[] { "apple", "Banana", "Cherry" }, result);
    }

    @Test
    void testToArrayZeroLengthArrayNonEmptySet() {
        // Group: toArray with zero‑length array but non‑empty set
        CaseInsensitiveSet<String> set = createThreeElementSet();
        String[] supplied = new String[0];
        String[] result = set.toArray(supplied);
        // Must allocate a new array of proper size
        assertNotSame(supplied, result, "Zero‑length array must cause allocation of a new array");
        assertEquals(3, result.length);
        assertArrayEquals(new String[] { "apple", "Banana", "Cherry" }, result);
    }

    @Test
    void testToArraySupertypeArray() {
        // Group: toArray with supertype array (Object[])
        CaseInsensitiveSet<String> set = createThreeElementSet();
        Object[] supplied = new Object[5];
        Object[] result = set.toArray(supplied);
        // Same array instance with null padding
        assertSame(supplied, result, "Supertype array should be returned unchanged");
        Object[] expected = new Object[] { "apple", "Banana", "Cherry", null, null };
        assertArrayEquals(expected, result);
    }

    @Test
    void testToArrayCompatibleComponentType() {
        // Group: toArray with compatible but not exact component type (CharSequence[])
        CaseInsensitiveSet<String> set = createThreeElementSet();
        CharSequence[] supplied = new CharSequence[3];
        CharSequence[] result = set.toArray(supplied);
        // Same instance should be returned
        assertSame(supplied, result, "Compatible component type array should be returned unchanged");
        assertArrayEquals(new CharSequence[] { "apple", "Banana", "Cherry" }, result);
    }

    @Test
    void testToArrayReturnedArrayIndependence() {
        // Group: toArray returned array independence
        CaseInsensitiveSet<String> set = createThreeElementSet();
        String[] supplied = new String[3];
        String[] result = set.toArray(supplied);
        // Mutate the returned array
        result[0] = "changed";
        // The set must still contain the original elements
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("Banana"));
        assertTrue(set.contains("Cherry"));
        assertEquals(3, set.size(), "Set size must remain unchanged after modifying the returned array");
    }
}
