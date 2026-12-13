package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toArray_2_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> strSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        strSet = new ConcurrentSet<>();
    }

    /* --------------------------------------------------------------------- *
     *  Helper method for array equality ignoring order (used in some tests) *
     * --------------------------------------------------------------------- */
    private static <T> void assertArrayEqualsIgnoringOrder(T[] expected, T[] actual) {
        List<T> expectedList = new ArrayList<>(Arrays.asList(expected));
        List<T> actualList = new ArrayList<>(Arrays.asList(actual));
        Collections.sort((List) expectedList, Comparator.comparing(Object::toString));
        Collections.sort((List) actualList, Comparator.comparing(Object::toString));
        assertEquals(expectedList, actualList);
    }

    @Test
    void toArrayExactSizeArray() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        Integer[] result = intSet.toArray(new Integer[3]);
        // then
        assertEquals(3, result.length, "Array length must match set size when supplied array is exact size");
        // order is not guaranteed – verify content only
        Set<Integer> resultSet = new HashSet<>(Arrays.asList(result));
        assertTrue(resultSet.containsAll(Arrays.asList(1, 2, 3)), "Result array must contain all elements that were added to the set");
    }

    @Test
    void toArraySmallerArrayCreatesNewArray() {
        // given
        intSet.addAll(Arrays.asList(10, 20, 30, 40));
        // when – supply an array that is too small
        Integer[] supplied = new Integer[2];
        Integer[] result = intSet.toArray(supplied);
        // then
        assertNotSame(supplied, result, "A new array should be allocated when the supplied one is too small");
        assertEquals(4, result.length, "New array length must equal the set size");
        assertTrue(new HashSet<>(Arrays.asList(result)).containsAll(Arrays.asList(10, 20, 30, 40)), "All set elements must be present in the newly created array");
    }

    @Test
    void toArrayLargerArrayLeavesTrailingNull() {
        // given
        intSet.addAll(Arrays.asList(5, 6));
        // when – supply a larger array
        Integer[] supplied = new Integer[5];
        Integer[] result = intSet.toArray(supplied);
        // then
        assertSame(supplied, result, "The supplied array should be returned when it is large enough");
        assertEquals(5, result.length, "Returned array length must be the same as the supplied array length");
        // first two positions contain the set elements (order not guaranteed)
        Collection<Integer> firstTwo = Arrays.asList(result[0], result[1]);
        assertTrue(firstTwo.containsAll(Arrays.asList(5, 6)), "The first part of the array must contain the set elements");
        // position equal to size must be null
        assertNull(result[2], "Element at index equal to the set size must be null");
        // remaining positions are also null (default Java array initialisation)
        assertNull(result[3], "Trailing elements must be null");
        assertNull(result[4], "Trailing elements must be null");
    }

    @Test
    void toArrayHandlesNullElements() {
        // given – a set that contains a null value and a regular string
        strSet.addAll(Arrays.asList("b", null));
        // when – request a typed array
        String[] result = strSet.toArray(new String[0]);
        // then
        assertEquals(2, result.length, "Array length must match the number of elements in the set");
        assertTrue(Arrays.asList(result).contains(null), "Result array must contain the null element");
        assertTrue(Arrays.asList(result).contains("b"), "Result array must contain the non‑null element");
    }

    @Test
    void toArrayWithSuppliedArrayLargerThanSetContainingNull() {
        // given
        strSet.addAll(Arrays.asList(null, "x"));
        // when – supply a larger array
        String[] supplied = new String[4];
        String[] result = strSet.toArray(supplied);
        // then
        assertSame(supplied, result, "Supplied array should be returned when it is large enough");
        assertEquals(4, result.length);
        // first two positions contain the set elements (order not guaranteed)
        assertTrue(Arrays.asList(result[0], result[1]).containsAll(Arrays.asList(null, "x")), "First part of the array must contain the set elements, including null");
        // element at index size must be null
        assertNull(result[2], "Element at index equal to set size must be null");
        // remaining positions stay null
        assertNull(result[3], "Trailing element must be null");
    }

    /**
     * Group: Array length smaller than set size (new array allocation)
     * The supplied array is empty while the set contains two elements.
     */
    @Test
    void toArrayStringEmptySuppliedArrayCreatesNewArray() {
        // given
        strSet.addAll(Arrays.asList("one", "two"));
        // when
        String[] result = strSet.toArray(new String[0]);
        // then
        assertEquals(2, result.length, "Result array length must match set size");
        assertArrayEquals(new String[] { "one", "two" }, result, "Result array must contain the set elements in any order");
        // The returned array must be a new instance (different reference)
        assertNotSame(new String[0], result, "A new array should be allocated when supplied array is too small");
    }

    /**
     * Group: Array length equal to set size (reuse input array)
     */
    @Test
    void toArrayStringExactSizeArrayReused() {
        // given
        strSet.addAll(Arrays.asList("alpha", "beta"));
        String[] supplied = new String[2];
        // when
        String[] result = strSet.toArray(supplied);
        // then
        assertSame(supplied, result, "Supplied array should be returned when its length matches set size");
        assertEquals(2, result.length);
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("alpha", "beta")), "Result array must contain all set elements");
    }

    /**
     * Group: Array length greater than set size (null terminator added)
     */
    @Test
    void toArrayStringLargerArrayAddsTerminator() {
        // given
        strSet.addAll(Arrays.asList("x", "y"));
        String[] supplied = new String[3];
        // when
        String[] result = strSet.toArray(supplied);
        // then
        assertSame(supplied, result, "Supplied array should be returned when it is larger than set size");
        assertEquals(3, result.length);
        // first two positions contain the set elements (order not guaranteed)
        assertTrue(Arrays.asList(result[0], result[1]).containsAll(Arrays.asList("x", "y")), "First part of the array must contain the set elements");
        // element at index size must be null
        assertNull(result[2], "Element at index equal to set size must be null");
    }

    /**
     * Group: Null sentinel conversion (set contains null)
     */
    @Test
    void toArrayStringSingleNullElement() {
        // given
        // internal sentinel will be stored
        strSet.add(null);
        String[] supplied = new String[1];
        // when
        String[] result = strSet.toArray(supplied);
        // then
        assertSame(supplied, result, "Supplied array should be returned when size matches");
        assertEquals(1, result.length);
        assertNull(result[0], "The stored null sentinel must be converted back to a real null");
    }

    /**
     * Group: Generic type mismatch handling (different component type)
     */
    @Test
    void toArrayStringSetIntoObjectArray() {
        // given
        strSet.addAll(Arrays.asList("foo", "bar"));
        // component type is Object, which can hold Strings
        Object[] supplied = new Object[2];
        // when
        Object[] result = strSet.toArray(supplied);
        // then
        assertSame(supplied, result, "When the supplied array is large enough it should be reused even if component type differs");
        assertEquals(2, result.length);
        assertArrayEquals(new Object[] { "foo", "bar" }, result, "Elements must be correctly cast to the supplied component type");
    }

    /**
     * Group: Null array argument (should throw NullPointerException)
     */
    @Test
    void toArrayNullArrayArgumentThrowsNPE() {
        // given
        intSet.addAll(Arrays.asList(1, 2));
        // when / then
        assertThrows(NullPointerException.class, () -> intSet.toArray((Integer[]) null), "Passing a null array reference must throw NullPointerException");
    }

    /**
     * Group: Incompatible array component type (ArrayStoreException) – supplied array large enough
     */
    @Test
    void toArrayIntegerSetIntoStringArrayThrowsArrayStoreException() {
        // given
        ConcurrentSet<Integer> integerSet = new ConcurrentSet<>();
        integerSet.addAll(Arrays.asList(1, 2));
        String[] supplied = new String[2];
        // when / then
        assertThrows(ArrayStoreException.class, () -> integerSet.toArray(supplied), "Storing Integer values into a String[] must result in ArrayStoreException");
    }

    /**
     * Group: Incompatible array component type (ArrayStoreException) – array reallocation needed
     */
    @Test
    void toArrayDoubleSetIntoCharSequenceArrayThrowsArrayStoreException() {
        // given
        ConcurrentSet<Double> doubleSet = new ConcurrentSet<>();
        doubleSet.addAll(Arrays.asList(1.1, 2.2, 3.3));
        // length 0 forces reallocation
        CharSequence[] supplied = new CharSequence[0];
        // when / then
        assertThrows(ArrayStoreException.class, () -> doubleSet.toArray(supplied), "Reallocated CharSequence[] cannot hold Double values, should throw ArrayStoreException");
    }
}
