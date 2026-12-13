package com.cedarsoftware.util;

import java.math.BigInteger;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_3_Test {

    /**
     * Helper that converts a {@code String[]} (as supplied by the JSON) into a
     * {@code BigInteger[]} handling the {@code null} literal.
     */
    private static BigInteger[] toBigIntegerArray(String[] raw) {
        if (raw == null) {
            return null;
        }
        BigInteger[] result = new BigInteger[raw.length];
        for (int i = 0; i < raw.length; i++) {
            result[i] = raw[i] == null ? null : new BigInteger(raw[i]);
        }
        return result;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumSingleValue() {
        return Stream.of(// Single non‑null value
        Arguments.of("Single non‑null BigInteger should be returned unchanged.", toBigIntegerArray(new String[] { "12345678901234567890" }), new BigInteger("12345678901234567890")), // Single null entry
        Arguments.of("Single null entry must trigger IllegalArgumentException.", toBigIntegerArray(new String[] { null }), IllegalArgumentException.class));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesAllPositive() {
        return Stream.of(Arguments.of("Array of several positive BigIntegers; the largest (second element) should be returned.", toBigIntegerArray(new String[] { "12345678901234567890", "98765432109876543210", "55555555555555555555" }), new BigInteger("98765432109876543210")));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesWithNegativeAndZero() {
        return Stream.of(Arguments.of("Array contains negative numbers and zero; zero is the maximum.", toBigIntegerArray(new String[] { "-99999999999999999999", "0", "-1", "-50000000000000000000" }), BigInteger.ZERO));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesMaxAtFirst() {
        return Stream.of(Arguments.of("Maximum value is the first element; method should still return it.", toBigIntegerArray(new String[] { "99999999999999999999", "12345678901234567890", "55555555555555555555", "77777777777777777777" }), new BigInteger("99999999999999999999")));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesMaxAtLast() {
        return Stream.of(Arguments.of("Maximum value is the last element; method should correctly identify it.", toBigIntegerArray(new String[] { "11111111111111111111", "22222222222222222222", "33333333333333333333", "44444444444444444444" }), new BigInteger("44444444444444444444")));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesDuplicateMax() {
        return Stream.of(Arguments.of("Array contains duplicate maximum values; method should return that value.", toBigIntegerArray(new String[] { "77777777777777777777", "77777777777777777777", "55555555555555555555" }), new BigInteger("77777777777777777777")));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesAllEqual() {
        return Stream.of(Arguments.of("All entries are equal; any entry (the first) is returned as the maximum.", toBigIntegerArray(new String[] { "33333333333333333333", "33333333333333333333", "33333333333333333333" }), new BigInteger("33333333333333333333")));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesContainsNullMid() {
        return Stream.of(Arguments.of("Array contains a null element (not at first position); method must throw IllegalArgumentException.", toBigIntegerArray(new String[] { "12345678901234567890", null, "98765432109876543210" }), IllegalArgumentException.class));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesEmptyArray() {
        return Stream.of(Arguments.of("Calling maximum with an empty var‑args array leads to an out‑of‑bounds access; verify that the method throws ArrayIndexOutOfBoundsException.", new BigInteger[0], ArrayIndexOutOfBoundsException.class));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumMultipleValuesUsingLongBoundaryConstants() {
        return Stream.of(Arguments.of("Array mixes the defined LONG_MIN and LONG_MAX constants with another large negative number; LONG_MAX should be returned.", toBigIntegerArray(new String[] { // Long.MIN_VALUE
        "-9223372036854775808", // Long.MAX_VALUE
        "9223372036854775807", "-12345678901234567890" }), new BigInteger("9223372036854775807")));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sourceMaximumNullArray() {
        return Stream.of(Arguments.of("Passing a null var‑args array should result in NullPointerException.", null, NullPointerException.class));
    }

    @Test
    void testMaximumSingleElement() {
        BigInteger value = new BigInteger("12345678901234567890");
        assertEquals(value, MathUtilities.maximum(value), "Maximum of a single non‑null element should be the element itself");
    }

    @Test
    void testMaximumMultipleElements() {
        BigInteger a = new BigInteger("-99999999999999999999");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("99999999999999999999");
        BigInteger d = new BigInteger("12345678901234567890");
        assertEquals(c, MathUtilities.maximum(a, b, c, d), "Maximum should be the greatest BigInteger among the arguments");
    }

    @Test
    void testMaximumAllNegativeValues() {
        BigInteger a = new BigInteger("-10");
        BigInteger b = new BigInteger("-20");
        BigInteger c = new BigInteger("-5");
        assertEquals(a, MathUtilities.maximum(a, b, c), "Maximum should correctly handle all‑negative values");
    }

    @Test
    void testMaximumWithDuplicates() {
        BigInteger max = new BigInteger("42");
        assertEquals(max, MathUtilities.maximum(max, max, max), "Maximum of identical values should be that value");
    }

    @Test
    void testMaximumNullElementThrows() {
        BigInteger a = new BigInteger("1");
        BigInteger b = null;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(a, b), "Passing a null entry must result in IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null BigInteger entry"));
    }

    @Test
    void testMaximumSingleNullThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum((BigInteger) null), "A single null argument must result in IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null BigInteger entry"));
    }

    @Test
    void testMaximumEmptyArrayThrowsArrayIndexOutOfBounds() {
        // The implementation accesses values[0] without checking length,
        // therefore an empty var‑args call leads to ArrayIndexOutOfBoundsException.
        // Calling with an explicit empty array removes the ambiguity with the
        // overloaded BigDecimal version.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(new BigInteger[0]), "Calling maximum() with no arguments should throw ArrayIndexOutOfBoundsException");
    }

    @Test
    void testMaximumNullArrayThrowsNullPointerException() {
        // Explicitly passing a null var‑args array (not the same as an empty array)
        assertThrows(NullPointerException.class, () -> MathUtilities.maximum((BigInteger[]) null), "Passing a null var‑args array should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumSingleValue")
    void testMaximumSingleValue(String description, BigInteger[] values, Object expected) {
        if (expected instanceof Class) {
            // Expect an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> MathUtilities.maximum(values), description);
        } else {
            // Expect a concrete result
            BigInteger expectedValue = (BigInteger) expected;
            assertEquals(expectedValue, MathUtilities.maximum(values), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesAllPositive")
    void testMaximumMultipleValuesAllPositive(String description, BigInteger[] values, BigInteger expected) {
        assertEquals(expected, MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesWithNegativeAndZero")
    void testMaximumMultipleValuesWithNegativeAndZero(String description, BigInteger[] values, BigInteger expected) {
        assertEquals(expected, MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesMaxAtFirst")
    void testMaximumMultipleValuesMaxAtFirst(String description, BigInteger[] values, BigInteger expected) {
        assertEquals(expected, MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesMaxAtLast")
    void testMaximumMultipleValuesMaxAtLast(String description, BigInteger[] values, BigInteger expected) {
        assertEquals(expected, MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesDuplicateMax")
    void testMaximumMultipleValuesDuplicateMax(String description, BigInteger[] values, BigInteger expected) {
        assertEquals(expected, MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesAllEqual")
    void testMaximumMultipleValuesAllEqual(String description, BigInteger[] values, BigInteger expected) {
        assertEquals(expected, MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesContainsNullMid")
    void testMaximumMultipleValuesContainsNullMid(String description, BigInteger[] values, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesEmptyArray")
    void testMaximumMultipleValuesEmptyArray(String description, BigInteger[] values, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumMultipleValuesUsingLongBoundaryConstants")
    void testMaximumMultipleValuesUsingLongBoundaryConstants(String description, BigInteger[] values, BigInteger expected) {
        assertEquals(expected, MathUtilities.maximum(values), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourceMaximumNullArray")
    void testMaximumNullArray(String description, BigInteger[] values, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MathUtilities.maximum(values), description);
    }
}
