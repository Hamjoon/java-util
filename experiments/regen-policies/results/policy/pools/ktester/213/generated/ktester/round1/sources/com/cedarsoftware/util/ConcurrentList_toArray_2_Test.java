package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_toArray_2_Test {

    private ConcurrentList<Integer> concurrentList;

    // A spy on the backing list so we can verify delegation
    @Mock
    private List<Integer> backingListMock;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ArrayList wrapped by a Mockito spy to keep real behavior
        List<Integer> realBacking = new ArrayList<>();
        realBacking.add(10);
        realBacking.add(20);
        realBacking.add(30);
        // Spy keeps the real implementation while allowing verification
        backingListMock = spy(realBacking);
        // Create the ConcurrentList using the wrapper constructor
        concurrentList = new ConcurrentList<>(backingListMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        concurrentList = null;
        backingListMock = null;
    }

    /**
     * Helper to create a ConcurrentList wrapping a given collection.
     */
    private static <T> ConcurrentList<T> wrap(List<T> list) {
        return new ConcurrentList<>(list);
    }

    @Test
    void toArray_exactSizeArray_returnsSameArray() {
        // size exactly matches list size (3)
        Integer[] supplied = new Integer[3];
        Integer[] result = concurrentList.toArray(supplied);
        // The same array instance should be returned
        assertSame(supplied, result, "When the supplied array is exactly the right size, the same instance should be returned");
        // Contents must match the list order
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result);
    }

    @Test
    void toArray_largerArray_returnsSuppliedArrayWithNullTerminator() {
        // larger than list size
        Integer[] supplied = new Integer[5];
        Integer[] result = concurrentList.toArray(supplied);
        // Same instance should be returned
        assertSame(supplied, result, "When the supplied array is larger, the same instance should be returned");
        // Verify elements are copied correctly
        assertEquals(10, result[0]);
        assertEquals(20, result[1]);
        assertEquals(30, result[2]);
        // The element immediately after the last should be null per List contract
        assertNull(result[3], "Element after the last should be null when array is larger than needed");
    }

    @Test
    void toArray_smallerArray_returnsNewArrayOfCorrectType() {
        // smaller than list size (3)
        Integer[] supplied = new Integer[2];
        Integer[] result = concurrentList.toArray(supplied);
        // A new array must be created; it should NOT be the same reference
        assertNotSame(supplied, result, "When the supplied array is too small, a new array should be allocated");
        // The new array must be of the same runtime component type (Integer)
        assertEquals(Integer.class, result.getClass().getComponentType());
        // Length must equal the list size
        assertEquals(3, result.length);
        // Contents must match the list
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result);
    }

    @Test
    void toArray_delegatesToUnderlyingList() {
        Integer[] supplied = new Integer[3];
        concurrentList.toArray(supplied);
        // Verify that the backing list's toArray(T[]) method was invoked exactly once with the same argument
        verify(backingListMock, times(1)).toArray(supplied);
    }

    @Test
    void toArray_nullArray_throwsNullPointerException() {
        // Cast null to the appropriate array type to avoid ambiguity with Collection#toArray(IntFunction)
        assertThrows(NullPointerException.class, () -> concurrentList.toArray((Integer[]) null));
    }

    @Test
    void toArray_sufficientArraySize_string() {
        // List contains exactly two elements
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta"));
        ConcurrentList<String> list = wrap(backing);
        // same size as list
        String[] supplied = new String[] { "alpha", "beta" };
        String[] result = list.toArray(supplied);
        // Should return the same array instance
        assertSame(supplied, result, "Supplied array of exact size must be returned unchanged");
        assertArrayEquals(new String[] { "alpha", "beta" }, result);
    }

    @Test
    void toArray_insufficientArraySize_string() {
        // List contains three elements
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        ConcurrentList<String> list = wrap(backing);
        // length 2 < list size 3
        String[] supplied = new String[] { "", "" };
        String[] result = list.toArray(supplied);
        // Must allocate a new array (different reference)
        assertNotSame(supplied, result, "When supplied array is too small, a new array must be allocated");
        assertEquals(String.class, result.getClass().getComponentType(), "Component type must be String");
        assertEquals(3, result.length, "New array length must match list size");
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result);
    }

    @Test
    void toArray_largerArraySize_string() {
        // List contains three elements
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        ConcurrentList<String> list = wrap(backing);
        // length 5 > list size 3
        String[] supplied = new String[] { "x", "y", "z", "w", "v" };
        String[] result = list.toArray(supplied);
        // Same array instance must be returned
        assertSame(supplied, result, "When supplied array is larger, the same instance should be returned");
        // Verify first three positions contain list elements
        assertEquals("alpha", result[0]);
        assertEquals("beta", result[1]);
        assertEquals("gamma", result[2]);
        // Fourth position must be null per contract
        assertNull(result[3], "The element after the last should be null");
        // Fifth position must remain unchanged
        assertEquals("v", result[4], "Elements beyond the null terminator must stay untouched");
    }

    @Test
    void toArray_zeroLengthArray_string() {
        // List contains three elements
        List<String> backing = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        ConcurrentList<String> list = wrap(backing);
        // zero‑length array
        String[] supplied = new String[0];
        String[] result = list.toArray(supplied);
        // Must be a new array of length 3
        assertNotSame(supplied, result, "Zero‑length array must result in a new array");
        assertEquals(3, result.length, "New array length must equal list size");
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result);
    }

    @Test
    void toArray_emptyList_nonEmptyArray_string() {
        // Empty list
        List<String> backing = new ArrayList<>();
        ConcurrentList<String> list = wrap(backing);
        String[] supplied = new String[] { "placeholder", "unused" };
        String[] result = list.toArray(supplied);
        // Same array instance should be returned
        assertSame(supplied, result, "Empty list should return the supplied array unchanged");
        // First element must be set to null, second must stay as originally
        assertNull(result[0], "First element must be null when list is empty");
        assertEquals("unused", result[1], "Remaining elements must stay untouched");
    }

    @Test
    void toArray_incompatibleArrayComponentType_throwsArrayStoreException() {
        // List of Integers
        List<Integer> backing = new ArrayList<>(Arrays.asList(1, 2));
        ConcurrentList<Integer> list = wrap(backing);
        // Attempt to store Integer values into a String[] -> should throw ArrayStoreException
        String[] supplied = new String[2];
        assertThrows(ArrayStoreException.class, () -> list.toArray(supplied), "Mismatched component type must cause ArrayStoreException");
    }

    @Test
    void toArray_nullBackingList_throwsNullPointerException() {
        // Construct ConcurrentList with a null backing list (wrapper mode)
        ConcurrentList<Integer> listWithNullBacking = new ConcurrentList<>(null);
        Integer[] supplied = new Integer[1];
        assertThrows(NullPointerException.class, () -> listWithNullBacking.toArray(supplied), "Invoking toArray on a ConcurrentList with null internal list must throw NPE");
    }
}
