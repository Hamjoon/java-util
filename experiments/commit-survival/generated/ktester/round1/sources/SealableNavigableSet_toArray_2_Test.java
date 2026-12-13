package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Supplier;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_toArray_2_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test.
        set = new SealableNavigableSet<>(sealedSupplier);
        // Populate with a known ordering. The underlying set is a ConcurrentNavigableSetNullSafe,
        // which tolerates null values (as shown in other tests).
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        set = null;
    }

    /**
     * Re‑initialises {@code set} with the supplied elements (order preserved).
     */
    private void initialiseSetWith(Integer... elements) {
        set = new SealableNavigableSet<>(sealedSupplier);
        for (Integer e : elements) {
            set.add(e);
        }
    }

    /**
     * Replaces the private {@code navSet} field with the provided mock.
     * Used to simulate {@link ConcurrentModificationException}.
     */
    private void injectNavSetMock(NavigableSet<Integer> mock) throws Exception {
        Field f = SealableNavigableSet.class.getDeclaredField("navSet");
        f.setAccessible(true);
        f.set(set, mock);
    }

    @Test
    void testToArrayExactSizeArrayReused() {
        // Array length exactly matches the collection size (4).
        Integer[] supplied = new Integer[4];
        Integer[] result = set.toArray(supplied);
        // The supplied array should be returned.
        assertSame(supplied, result, "When the supplied array is large enough it must be returned");
        // The contents should match the set's elements (order defined by the underlying set).
        // The set contains [null, 10, 20, 30] – null is permitted by the concrete implementation.
        List<Integer> expected = Arrays.asList(null, 10, 20, 30);
        assertIterableEquals(expected, Arrays.asList(result), "Array contents must reflect the set elements in the same order");
    }

    @Test
    void testToArrayLargerArrayHasTrailingNull() {
        // Array longer than the set size.
        Integer[] supplied = new Integer[6];
        Integer[] result = set.toArray(supplied);
        // The same array instance is returned.
        assertSame(supplied, result);
        // First four positions contain the set elements, the remaining positions are null.
        List<Integer> expected = Arrays.asList(null, 10, 20, 30, null, null);
        assertIterableEquals(expected, Arrays.asList(result));
    }

    @Test
    void testToArraySmallerArrayCreatesNewArray() {
        // Array smaller than the set size.
        Integer[] supplied = new Integer[2];
        Integer[] result = set.toArray(supplied);
        // A new array must be created (different instance).
        assertNotSame(supplied, result);
        assertEquals(4, result.length, "A new array of the correct size must be allocated");
        // Verify the contents.
        List<Integer> expected = Arrays.asList(null, 10, 20, 30);
        assertIterableEquals(expected, Arrays.asList(result));
    }

    @Test
    void testToArrayWithObjectArray() {
        // Using a supertype array (Object[]).
        Object[] supplied = new Object[4];
        Object[] result = set.toArray(supplied);
        // Same instance should be returned.
        assertSame(supplied, result);
        // Verify that the elements are present and in order.
        List<Object> expected = Arrays.asList(null, 10, 20, 30);
        assertIterableEquals(expected, Arrays.asList(result));
    }

    @Test
    void toArrayDoesNotExposeInternalStructure() {
        // Obtain an array, modify it, and ensure the set is unchanged.
        Integer[] arr = set.toArray(new Integer[0]);
        // mutate the returned array
        arr[0] = 999;
        // The set should still contain the original elements.
        assertTrue(set.contains(null));
        assertTrue(set.contains(10));
        assertTrue(set.contains(20));
        assertTrue(set.contains(30));
        assertEquals(4, set.size(), "Mutating the returned array must not affect the set");
    }

    @Test
    void toArrayRespectsSealedState() {
        // The toArray operation should be allowed regardless of sealed state.
        sealedState = true;
        assertDoesNotThrow(() -> set.toArray(new Integer[0]), "toArray must not be blocked by the sealed state");
    }

    @Test
    void toArrayWithExactSizedArray() {
        // Underlying set = [1, 2, 3]
        initialiseSetWith(1, 2, 3);
        Integer[] supplied = new Integer[] { 1, 2, 3 };
        Integer[] result = set.toArray(supplied);
        // The supplied array must be returned and filled with the set elements.
        assertSame(supplied, result, "Supplied array of exact size should be returned");
        assertIterableEquals(Arrays.asList(1, 2, 3), Arrays.asList(result), "Array contents must match the set order");
    }

    @Test
    void toArrayWithLargerArrayHasTrailingNull() {
        // Underlying set = [1, 2, 3]
        initialiseSetWith(1, 2, 3);
        Integer[] supplied = new Integer[] { 0, 0, 0, 0, 0 };
        Integer[] result = set.toArray(supplied);
        // Same instance should be returned.
        assertSame(supplied, result);
        // Expected: first three positions = set elements, fourth = null, fifth unchanged (0).
        List<Integer> expected = Arrays.asList(1, 2, 3, null, 0);
        assertIterableEquals(expected, Arrays.asList(result));
    }

    @Test
    void toArrayWithSmallerArrayCreatesNewArray() {
        // Underlying set = [1, 2, 3]
        initialiseSetWith(1, 2, 3);
        Integer[] supplied = new Integer[] { 9, 9 };
        Integer[] result = set.toArray(supplied);
        // A new array must be allocated (different instance) with correct size.
        assertNotSame(supplied, result);
        assertEquals(3, result.length);
        assertIterableEquals(Arrays.asList(1, 2, 3), Arrays.asList(result));
    }

    @Test
    void toArrayWithZeroLengthArrayCreatesNewArray() {
        // Underlying set = [1, 2, 3]
        initialiseSetWith(1, 2, 3);
        Integer[] supplied = new Integer[0];
        Integer[] result = set.toArray(supplied);
        // A new array of the proper size must be returned.
        assertNotSame(supplied, result);
        assertEquals(3, result.length);
        assertIterableEquals(Arrays.asList(1, 2, 3), Arrays.asList(result));
    }

    @Test
    void toArrayWithSupertypeArray() {
        // Underlying set = [1, 2, 3]
        initialiseSetWith(1, 2, 3);
        Object[] supplied = new Object[] { "x", "y", "z", "w" };
        Object[] result = set.toArray(supplied);
        // Same array instance should be returned.
        assertSame(supplied, result);
        // Expected contents: set elements followed by a null terminator.
        List<Object> expected = Arrays.asList(1, 2, 3, null);
        assertIterableEquals(expected, Arrays.asList(result));
    }

    @Test
    void toArrayWithIncompatibleArrayTypeThrowsArrayStoreException() {
        // Underlying set = [1, 2, 3]
        initialiseSetWith(1, 2, 3);
        String[] supplied = new String[] { "a", "b" };
        assertThrows(ArrayStoreException.class, () -> set.toArray(supplied), "Incompatible component type must cause ArrayStoreException");
    }

    @Test
    void toArrayOnEmptySet() {
        // Ensure the set is empty.
        set.clear();
        // Case 1: supplied array larger than needed.
        Integer[] larger = new Integer[] { 5, 6 };
        Integer[] result1 = set.toArray(larger);
        // Same instance, first element set to null, second unchanged.
        assertSame(larger, result1);
        assertNull(result1[0], "First element must be null for empty collection");
        // unchanged
        assertEquals(6, result1[1]);
        // Case 2: zero‑length array.
        Integer[] zero = new Integer[0];
        Integer[] result2 = set.toArray(zero);
        // New zero‑length array of the same component type.
        assertNotSame(zero, result2);
        assertEquals(0, result2.length);
    }

    @Test
    void toArrayWithNullArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> set.toArray((Integer[]) null), "Passing null as the array argument must throw NPE");
    }

    @Test
    void toArrayWithConcurrentModificationThrowsException() throws Exception {
        // Mock a NavigableSet that throws ConcurrentModificationException on toArray.
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockNav = mock(NavigableSet.class);
        // Use a type‑specific matcher to avoid the overload ambiguity.
        when(mockNav.toArray(any(Integer[].class))).thenThrow(new ConcurrentModificationException());
        // Inject the mock into the SealableNavigableSet instance.
        injectNavSetMock(mockNav);
        Integer[] supplied = new Integer[] { 0, 0, 0 };
        assertThrows(ConcurrentModificationException.class, () -> set.toArray(supplied), "Concurrent modification should propagate as ConcurrentModificationException");
    }
}
