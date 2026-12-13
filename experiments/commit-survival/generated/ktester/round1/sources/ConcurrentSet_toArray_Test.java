package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// <-- added import
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_toArray_Test {

    private static Stream<Arguments> provideSimpleToArrayScenarios() {
        return Stream.of(// empty set
        Arguments.of("empty set", (Consumer<ConcurrentSet<Object>>) s -> {
        }, new Object[] {}), // only non‑null elements
        Arguments.of("only non‑null elements", (Consumer<ConcurrentSet<Object>>) s -> {
            s.addAll(Arrays.asList("alpha", "beta"));
        }, new Object[] { "alpha", "beta" }), // contains null element
        Arguments.of("contains null element", (Consumer<ConcurrentSet<Object>>) s -> {
            s.addAll(Arrays.asList(null, "gamma"));
        }, new Object[] { null, "gamma" }), // only null element
        Arguments.of("only null element", (Consumer<ConcurrentSet<Object>>) s -> {
            s.add(null);
        }, new Object[] { null }));
    }

    /* --------------------------------------------------------------------- *
     *  Test: toArray() on an empty ConcurrentSet                           *
     * --------------------------------------------------------------------- */
    @Test
    void testToArrayEmptySet() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        Object[] array = set.toArray();
        assertNotNull(array, "Returned array must not be null");
        assertEquals(0, array.length, "Array length must be 0 for an empty set");
    }

    /* --------------------------------------------------------------------- *
     *  Test: toArray() correctly converts the internal NullSentinel back to *
     *  a real null value.                                                   *
     * --------------------------------------------------------------------- */
    @Test
    void testToArrayConvertsSentinelToNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("a", null, "b"));
        // Verify the set really contains the null element via public API
        assertTrue(set.contains(null), "Set should contain a null element before toArray()");
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertEquals(3, set.size(), "Set size should be 3 before toArray()");
        // Call the method under test
        Object[] array = set.toArray();
        // Basic sanity checks
        assertNotNull(array, "toArray() must not return null");
        assertEquals(3, array.length, "Array length must match set size");
        // The array must contain exactly the same elements, including null
        Set<Object> expected = new HashSet<>(Arrays.asList("a", null, "b"));
        Set<Object> actual = new HashSet<>(Arrays.asList(array));
        assertEquals(expected, actual, "Array content must match the set, with null preserved");
    }

    /* --------------------------------------------------------------------- *
     *  Test: toArray() with only non‑null elements                           *
     * --------------------------------------------------------------------- */
    @Test
    void testToArrayOnlyNonNullElements() {
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        Collection<Integer> source = Arrays.asList(1, 2, 3, 4, 5);
        set.addAll(source);
        Object[] array = set.toArray();
        assertNotNull(array);
        assertEquals(source.size(), array.length, "Array length must equal number of added elements");
        // Verify each element is present
        for (Integer i : source) {
            assertTrue(Arrays.asList(array).contains(i), "Array must contain element " + i);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test: toArray(T[]) – generic overload – ensures the same null handling *
     *  behaviour as the raw toArray().                                      *
     * --------------------------------------------------------------------- */
    @Test
    void testGenericToArrayPreservesNull() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(null, "x", "y"));
        String[] result = set.toArray(new String[0]);
        assertNotNull(result);
        assertEquals(3, result.length, "Result array length must be 3");
        assertTrue(Arrays.asList(result).contains(null), "Result array must contain null");
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("x", "y")), "Result array must contain the non‑null elements");
    }

    /* --------------------------------------------------------------------- *
     *  Test: toArray() after clear() – should return an empty array          *
     * --------------------------------------------------------------------- */
    @Test
    void testToArrayAfterClear() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertEquals(3, set.size(), "Pre‑condition: set should contain 3 elements");
        set.clear();
        assertTrue(set.isEmpty(), "Set must be empty after clear()");
        Object[] array = set.toArray();
        assertNotNull(array, "Returned array must not be null");
        assertEquals(0, array.length, "Array must be empty after clear()");
    }

    /* --------------------------------------------------------------------- *
     *  Test: array independence – modifying the returned array must not affect *
     *  the underlying ConcurrentSet.                                         *
     * --------------------------------------------------------------------- */
    @Test
    void testArrayIndependence() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("alpha", "beta"));
        Object[] firstArray = set.toArray();
        // Mutate the returned array
        firstArray[0] = "modified";
        // Obtain a fresh array and verify the set's content is unchanged
        Object[] secondArray = set.toArray();
        assertTrue(Arrays.asList(secondArray).containsAll(Arrays.asList("alpha", "beta")), "Underlying set must remain unchanged after external array mutation");
        assertFalse(Arrays.asList(secondArray).contains("modified"), "Modified value must not appear in a new array snapshot");
    }

    /* --------------------------------------------------------------------- *
     *  Test: adding duplicate elements – Set semantics must eliminate duplicates *
     * --------------------------------------------------------------------- */
    @Test
    void testToArrayDuplicateElement() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("epsilon");
        // duplicate
        set.add("epsilon");
        assertEquals(1, set.size(), "Set size must be 1 after adding duplicate");
        Object[] array = set.toArray();
        assertEquals(1, array.length, "Array length must be 1");
        assertEquals("epsilon", array[0], "Array must contain the single unique element");
    }

    /* --------------------------------------------------------------------- *
     *  Test: adding the internal NullSentinel directly via reflection – the   *
     *  toArray() implementation must replace it with a real null.           *
     * --------------------------------------------------------------------- */
    @Test
    void testToArraySentinelAddedDirectly() throws Exception {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        // Obtain reference to the private Set field
        Field setField = ConcurrentSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Object> internalSet = (Set<Object>) setField.get(set);
        // Obtain reference to the private enum NullSentinel.NULL_ITEM
        Class<?> sentinelClass = Class.forName("com.cedarsoftware.util.ConcurrentSet$NullSentinel");
        Object sentinel = sentinelClass.getField("NULL_ITEM").get(null);
        // Insert the sentinel directly
        internalSet.add(sentinel);
        // Verify public API sees a null element
        assertTrue(set.contains(null), "Set should report containing null after sentinel insertion");
        Object[] array = set.toArray();
        assertEquals(1, array.length, "Array length must be 1");
        assertNull(array[0], "Sentinel must be converted to a real null in the returned array");
    }

    /* --------------------------------------------------------------------- *
     *  Test: internal `set` field is null – toArray() should throw NPE.       *
     * --------------------------------------------------------------------- */
    @Test
    void testToArrayNullInternalSet() throws Exception {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        // Force the private `set` field to null via reflection
        Field setField = ConcurrentSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        setField.set(set, null);
        // Expect a NullPointerException when invoking toArray()
        assertThrows(NullPointerException.class, set::toArray, "Calling toArray() with a null internal set must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     *  Test: internal Set's toArray() throws an exception – the exception must *
     *  propagate unchanged.                                                 *
     * --------------------------------------------------------------------- */
    @Test
    void testToArrayInternalSetThrowsException() throws Exception {
        // Create a mock Set whose toArray() throws UnsupportedOperationException
        @SuppressWarnings("unchecked")
        Set<Object> mockSet = Mockito.mock(Set.class);
        Mockito.when(mockSet.toArray()).thenThrow(new UnsupportedOperationException("forced"));
        ConcurrentSet<String> set = new ConcurrentSet<>();
        // Replace the private `set` field with the mock
        Field setField = ConcurrentSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        setField.set(set, mockSet);
        // Verify the exception propagates
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, set::toArray, "Exception from internal set should propagate");
        assertEquals("forced", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized test for groups that only differ by input description   *
     *  (empty set, only non‑null elements, contains null, only null element).*
     *  This demonstrates usage of @ParameterizedTest with a method source. *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("provideSimpleToArrayScenarios")
    void testSimpleScenarios(String description, Consumer<ConcurrentSet<Object>> setup, Object[] expected) {
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        setup.accept(set);
        Object[] result = set.toArray();
        assertArrayEquals(expected, result, description);
    }
}
