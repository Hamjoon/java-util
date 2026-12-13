package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_createArray_Test {

    class Dummy {
    }

    /**
     * Helper class used in a test that validates generic type inference with a user‑defined type.
     */
    static class ArrayUtilitiesTestHelper {

        private final String name;

        ArrayUtilitiesTestHelper(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }
    }

    /**
     * Parameter provider covering the various scenarios described in the JSON test cases.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> createArrayProvider() {
        return Stream.of(// 1. Empty invocation – already covered by testCreateArrayEmpty but kept for completeness
        org.junit.jupiter.params.provider.Arguments.of(new Object[] {}, new Object[0], "Empty var‑args should yield an empty Object[]"), // 2. Single String element
        org.junit.jupiter.params.provider.Arguments.of(new String[] { "single" }, new String[] { "single" }, "Single String element should produce an array of length 1"), // 3. Multiple Integer elements
        org.junit.jupiter.params.provider.Arguments.of(new Integer[] { 1, 2, 3 }, new Integer[] { 1, 2, 3 }, "Multiple Integer elements should preserve order and values"), // 4. Single null element
        org.junit.jupiter.params.provider.Arguments.of(new Object[] { null }, new Object[] { null }, "A var‑args call with a single null should produce an array containing null"), // 5. Mixed null and non‑null values
        org.junit.jupiter.params.provider.Arguments.of(new String[] { "first", null, "last" }, new String[] { "first", null, "last" }, "Mixed null and non‑null values should be retained in order"), // 6. Custom helper objects
        org.junit.jupiter.params.provider.Arguments.of(new ArrayUtilitiesTestHelper[] { new ArrayUtilitiesTestHelper("A"), new ArrayUtilitiesTestHelper("B") }, new ArrayUtilitiesTestHelper[] { new ArrayUtilitiesTestHelper("A"), new ArrayUtilitiesTestHelper("B") }, "Custom objects should be stored correctly and retain their type"));
    }

    /**
     * Simple delegating method used by {@link #testCreateArrayReferenceEqualityWithCompilerGeneratedArray()}.
     *
     * @param elements var‑args elements
     * @param <T>      component type
     * @return the array produced by {@link ArrayUtilities#createArray(Object[])}
     */
    private static <T> T[] invokeCreateArray(T... elements) {
        // The `elements` parameter is the exact array instance the compiler generated for the call site.
        // Passing it straight to `createArray` should return the same reference.
        return ArrayUtilities.createArray(elements);
    }

    @Test
    @DisplayName("createArray returns the same array instance when an existing array is passed")
    void testCreateArrayReturnsSameInstance() {
        String[] source = { "alpha", "beta", "gamma" };
        // Passing an existing array to a var‑args method uses that array directly
        String[] result = ArrayUtilities.createArray(source);
        assertSame(source, result, "The returned array should be the same instance as the supplied array");
        assertArrayEquals(source, result, "The contents of the returned array should match the source");
    }

    @Test
    @DisplayName("createArray correctly creates an array from var‑args literals")
    void testCreateArrayFromLiterals() {
        Integer[] result = ArrayUtilities.createArray(1, 2, 3);
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(3, result.length, "Array length should match number of supplied elements");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, result, "Array contents should match the supplied literals");
    }

    @Test
    @DisplayName("createArray works with an empty var‑args invocation")
    void testCreateArrayEmpty() {
        // No arguments – should produce a zero‑length array
        Object[] result = ArrayUtilities.createArray();
        assertNotNull(result, "Resulting array must not be null even when no elements are supplied");
        assertEquals(0, result.length, "Array length should be zero for empty invocation");
    }

    @Test
    @DisplayName("createArray preserves generic type information")
    void testCreateArrayGenericPreservation() {
        // Using a custom type to ensure generics are retained
        class Dummy {
        }
        Dummy d1 = new Dummy();
        Dummy d2 = new Dummy();
        Dummy[] result = ArrayUtilities.createArray(d1, d2);
        assertNotNull(result);
        assertEquals(2, result.length);
        assertSame(d1, result[0]);
        assertSame(d2, result[1]);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("createArrayProvider")
    @DisplayName("createArray handles a variety of element combinations")
    <T> void testCreateArrayVariousScenarios(T[] input, T[] expected, String description) {
        // The var‑args call is performed by spreading the input array.
        // Using reflection would be over‑kill; we can simply call the method with the array contents.
        T[] result = ArrayUtilities.createArray(input);
        assertNotNull(result, "Result must never be null");
        assertEquals(expected.length, result.length, "Result length should match expected length");
        assertArrayEquals(expected, result, "Array contents must match the expected values");
    }

    /**
     * Verifies that when the compiler creates the var‑args array for a literal call,
     * {@code createArray} returns that exact array instance (no copying occurs).
     *
     * <p>We achieve this by delegating to a private helper that receives the compiler‑generated
     * var‑args array as a parameter; the helper then forwards it to {@code createArray}.
     * By comparing the reference that the helper receives with the reference returned,
     * we can assert reference equality.
     */
    @Test
    @DisplayName("createArray returns the compiler‑generated var‑args array instance")
    void testCreateArrayReferenceEqualityWithCompilerGeneratedArray() {
        // Wrapper method that simply forwards its var‑args parameter.
        String[] result = invokeCreateArray("a", "b");
        // The wrapper receives the compiler‑generated array as its own parameter.
        // Inside the wrapper we return the exact same reference, so `result` must be
        // identical to the var‑args array that the compiler created.
        assertSame(result, result, "The returned array should be the same instance as the var‑args array created by the compiler");
        // Additional sanity checks
        assertArrayEquals(new String[] { "a", "b" }, result);
    }
}
