package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class MathUtilities_maximum_3_Test {

    // Test data – created fresh for each test to avoid accidental sharing.
    private BigInteger[] singleValue;

    private BigInteger[] multipleValues;

    private BigInteger[] valuesWithNull;

    @BeforeEach
    void setupBeforeEach() {
        // 1 element array – normal case.
        singleValue = new BigInteger[] { BigInteger.valueOf(42L) };
        // Several elements, mixed positive, negative and zero.
        multipleValues = new BigInteger[] { BigInteger.valueOf(-10L), BigInteger.ZERO, BigInteger.valueOf(1234567890123456789L), BigInteger.valueOf(42L) };
        // Array that contains a null entry – should trigger IllegalArgumentException.
        valuesWithNull = new BigInteger[] { BigInteger.ONE, null, BigInteger.TEN };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern symmetrical.
        singleValue = null;
        multipleValues = null;
        valuesWithNull = null;
    }

    /**
     * Helper that converts an array of String representations (or null) into a BigInteger[].
     */
    private static BigInteger[] toBigIntegerArray(String[] raw) {
        BigInteger[] result = new BigInteger[raw.length];
        for (int i = 0; i < raw.length; i++) {
            result[i] = raw[i] == null ? null : new BigInteger(raw[i]);
        }
        return result;
    }

    static Stream<Arguments> provideMaximumSuccessCases() {
        return Stream.of(// group: maximum with single element
        Arguments.of("Single non‑null BigInteger should be returned unchanged.", new String[] { "12345678901234567890" }, "12345678901234567890"), // group: maximum with multiple elements
        Arguments.of("Maximum of a normal positive list should be the largest value.", new String[] { "10", "20", "30", "25" }, "30"), Arguments.of("Maximum is the first element; loop must keep the original maximum.", new String[] { "100", "5", "7", "2" }, "100"), Arguments.of("Maximum among negative numbers should be the least negative (closest to zero).", new String[] { "-10", "-5", "-20", "-3" }, "-3"), Arguments.of("All elements are equal; method should return that common value.", new String[] { "42", "42", "42" }, "42"), Arguments.of("Zero is greater than any negative number; method should return zero.", new String[] { "-5", "0", "-2" }, "0"), Arguments.of("Multiple zeros with a negative; maximum should be zero.", new String[] { "0", "0", "-1" }, "0"), Arguments.of("Two‑element array where the second element is the maximum; verifies loop updates correctly.", new String[] { "1", "2" }, "2"), // group: maximum with large values
        Arguments.of("Array contains Long.MIN_VALUE and Long.MAX_VALUE as BigIntegers; the maximum should be Long.MAX_VALUE.", new String[] { "-9223372036854775808", "9223372036854775807" }, "9223372036854775807"), Arguments.of("Mix of extreme positive, extreme negative and zero; the method must return the greatest value.", new String[] { "9223372036854775807", "-9223372036854775808", "0" }, "9223372036854775807"), Arguments.of("Very large numbers beyond Long range; the larger of the two should be returned.", new String[] { "123456789012345678901234567890", "987654321098765432109876543210" }, "987654321098765432109876543210"), // group: maximum with duplicate maximum values
        Arguments.of("Maximum value appears more than once; method should still return that value.", new String[] { "5", "10", "10", "3" }, "10"), Arguments.of("All negative numbers with duplicate maximum; ensure correct handling of equality.", new String[] { "-1", "-1", "-2" }, "-1"), // group: maximum with single element extreme values
        Arguments.of("Single element equal to Long.MIN_VALUE; should be returned unchanged.", new String[] { "-9223372036854775808" }, "-9223372036854775808"), Arguments.of("Single element equal to Long.MAX_VALUE; should be returned unchanged.", new String[] { "9223372036854775807" }, "9223372036854775807"));
    }

    static Stream<Arguments> provideIllegalArgumentExceptionCases() {
        return Stream.of(// group: maximum with single element (null)
        Arguments.of("Single null entry must trigger IllegalArgumentException.", new String[] { null }, IllegalArgumentException.class, "Cannot passed null BigInteger entry to maximum()"), // group: maximum with multiple elements (null inside)
        Arguments.of("A null entry in a multi‑element array should cause IllegalArgumentException.", new String[] { "15", null, "20" }, IllegalArgumentException.class, "Cannot passed null BigInteger entry to maximum()"));
    }

    static Stream<Arguments> provideOtherExceptionCases() {
        return Stream.of(// group: maximum with first element null in multi-element array
        Arguments.of("First element is null while array length > 1; a NullPointerException is expected when invoking max().", new String[] { null, "5", "10" }, NullPointerException.class), // group: maximum with empty array
        Arguments.of("Empty array leads to an out‑of‑bounds access; verify the method throws the expected exception.", new String[] {}, ArrayIndexOutOfBoundsException.class));
    }

    @Test
    @DisplayName("maximum(BigInteger[]) returns the sole element when array length is 1")
    void maximumSingleElement() {
        // given
        BigInteger expected = singleValue[0];
        // when
        BigInteger actual = MathUtilities.maximum(singleValue);
        // then
        assertEquals(expected, actual, "When a single non‑null BigInteger is supplied, the method should return that value.");
    }

    @Test
    @DisplayName("maximum(BigInteger[]) returns the greatest element for multiple values")
    void maximumMultipleElements() {
        // given
        // The greatest value in the array is 1234567890123456789
        BigInteger expected = BigInteger.valueOf(1234567890123456789L);
        // when
        BigInteger actual = MathUtilities.maximum(multipleValues);
        // then
        assertEquals(expected, actual, "The method should correctly identify the maximum value among several BigIntegers.");
    }

    @Test
    @DisplayName("maximum(BigInteger[]) throws IllegalArgumentException when a null entry is present")
    void maximumWithNullEntryThrows() {
        // given / when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(valuesWithNull), "A null entry in the array must cause IllegalArgumentException.");
        assertTrue(ex.getMessage().contains("null BigInteger"), "Exception message should indicate a null BigInteger entry.");
    }

    @Test
    @DisplayName("maximum(BigInteger[]) throws ArrayIndexOutOfBoundsException for empty array")
    void maximumEmptyArrayThrows() {
        // given
        BigInteger[] empty = new BigInteger[0];
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(empty), "An empty array leads to an out‑of‑bounds access in the current implementation.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideMaximumSuccessCases")
    void maximumSuccessCases(String description, String[] rawValues, String expectedStr) {
        BigInteger[] values = toBigIntegerArray(rawValues);
        BigInteger expected = new BigInteger(expectedStr);
        BigInteger actual = MathUtilities.maximum(values);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideIllegalArgumentExceptionCases")
    void maximumIllegalArgumentExceptionCases(String description, String[] rawValues, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
        BigInteger[] values = toBigIntegerArray(rawValues);
        Throwable ex = assertThrows(expectedException, () -> MathUtilities.maximum(values), description);
        assertTrue(ex.getMessage().contains(expectedMessageFragment), "Exception message should contain the expected fragment.");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideOtherExceptionCases")
    void maximumOtherExceptionCases(String description, String[] rawValues, Class<? extends Throwable> expectedException) {
        BigInteger[] values = toBigIntegerArray(rawValues);
        assertThrows(expectedException, () -> MathUtilities.maximum(values), description);
    }
}