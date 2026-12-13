package com.cedarsoftware.util;

import java.math.BigInteger;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_3_Test {

    static Stream<Arguments> provideMinimumSingleValue() {
        return Stream.of(arguments("Single non‑null BigInteger should be returned unchanged.", new BigInteger[] { new BigInteger("12345678901234567890") }, new BigInteger("12345678901234567890")), arguments("Single null entry must trigger IllegalArgumentException.", new BigInteger[] { null }, IllegalArgumentException.class));
    }

    static Stream<Arguments> provideMinimumMultipleValues() {
        return Stream.of(arguments("Multiple values: method should return the smallest BigInteger.", new BigInteger[] { new BigInteger("99999999999999999999"), new BigInteger("12345678901234567890"), new BigInteger("-9876543210987654321"), new BigInteger("0") }, new BigInteger("-9876543210987654321")), arguments("All equal values – the minimum is the same as any element.", new BigInteger[] { new BigInteger("0"), new BigInteger("0"), new BigInteger("0") }, new BigInteger("0")), arguments("Null entry at index 1 (or later) must cause IllegalArgumentException.", new BigInteger[] { new BigInteger("100"), null, new BigInteger("50") }, IllegalArgumentException.class), arguments("First element is null; code does not check it explicitly, leading to NPE when min() is invoked.", new BigInteger[] { null, new BigInteger("100"), new BigInteger("200") }, NullPointerException.class), arguments("Empty array causes access to values[0] and throws ArrayIndexOutOfBoundsException.", new BigInteger[] {}, ArrayIndexOutOfBoundsException.class));
    }

    static Stream<Arguments> provideMinimumFirstElementIsMin() {
        return Stream.of(arguments("Minimum value is the first element; method should return that element unchanged.", new BigInteger[] { new BigInteger("-500"), new BigInteger("0"), new BigInteger("250"), new BigInteger("1000") }, new BigInteger("-500")));
    }

    static Stream<Arguments> provideMinimumLastElementIsMin() {
        return Stream.of(arguments("Minimum value is the last element; method should correctly identify and return it.", new BigInteger[] { new BigInteger("100"), new BigInteger("200"), new BigInteger("300"), new BigInteger("-1") }, new BigInteger("-1")));
    }

    static Stream<Arguments> provideMinimumTwoElements() {
        return Stream.of(arguments("Two‑element array where the second element is smaller; verifies simple pairwise comparison.", new BigInteger[] { new BigInteger("42"), new BigInteger("24") }, new BigInteger("24")), arguments("Two identical large negative numbers; result should be that value.", new BigInteger[] { new BigInteger("-99999999999999999999"), new BigInteger("-99999999999999999999") }, new BigInteger("-99999999999999999999")));
    }

    static Stream<Arguments> provideMinimumMultipleNullsFirstNull() {
        return Stream.of(arguments("Both first and second entries are null; the method should detect the null at index 1 and throw IllegalArgumentException.", new BigInteger[] { null, null }, IllegalArgumentException.class), arguments("All entries are null; after the first iteration the null check at index 1 triggers IllegalArgumentException.", new BigInteger[] { null, null, null }, IllegalArgumentException.class));
    }

    @Test
    void shouldReturnOnlyElementWhenSingleArgumentProvided() {
        BigInteger value = new BigInteger("12345678901234567890");
        assertEquals(value, MathUtilities.minimum(value));
    }

    @Test
    void shouldReturnMinimumOfMultiplePositiveAndNegativeValues() {
        BigInteger a = new BigInteger("-100");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("100");
        assertEquals(a, MathUtilities.minimum(a, b, c));
        // Different ordering
        assertEquals(a, MathUtilities.minimum(c, b, a));
    }

    @Test
    void shouldHandleLargeBigIntegersIncludingConstants() {
        BigInteger min = MathUtilities.minimum(MathUtilities.BIG_INT_LONG_MAX, MathUtilities.BIG_INT_LONG_MIN, new BigInteger("0"));
        assertEquals(MathUtilities.BIG_INT_LONG_MIN, min);
    }

    @Test
    void shouldWorkWithArrayPassedViaVarargs() {
        BigInteger[] values = { new BigInteger("45"), new BigInteger("-13"), new BigInteger("123213123") };
        assertEquals(new BigInteger("-13"), MathUtilities.minimum(values));
    }

    @Test
    void shouldThrowWhenFirstArgumentIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum((BigInteger) null));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    @Test
    void shouldThrowWhenAnyArgumentIsNull() {
        BigInteger good = new BigInteger("10");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(good, null, good));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    @Test
    void shouldThrowWhenArrayContainsOnlyNulls() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum((BigInteger) null, (BigInteger) null));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    @Test
    void shouldThrowWhenNoArgumentsProvided() {
        // The method is var‑args; calling with no arguments yields an empty array.
        // The implementation will try to access values[0] and throw an
        // ArrayIndexOutOfBoundsException – we verify that behaviour.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new BigInteger[0]));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideMinimumSingleValue")
    void testMinimumSingleValue(String description, BigInteger[] input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> MathUtilities.minimum(input), description);
        } else {
            assertEquals(expected, MathUtilities.minimum(input), description);
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideMinimumMultipleValues")
    void testMinimumMultipleValues(String description, BigInteger[] input, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> MathUtilities.minimum(input), description);
        } else {
            assertEquals(expected, MathUtilities.minimum(input), description);
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideMinimumFirstElementIsMin")
    void testMinimumFirstElementIsMin(String description, BigInteger[] input, BigInteger expected) {
        assertEquals(expected, MathUtilities.minimum(input), description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideMinimumLastElementIsMin")
    void testMinimumLastElementIsMin(String description, BigInteger[] input, BigInteger expected) {
        assertEquals(expected, MathUtilities.minimum(input), description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideMinimumTwoElements")
    void testMinimumTwoElements(String description, BigInteger[] input, BigInteger expected) {
        assertEquals(expected, MathUtilities.minimum(input), description);
    }

    // --------------------------------------------------------------------- //
    @Test
    void testMinimumFirstNullSecondNonNull() {
        BigInteger[] input = { null, new BigInteger("12345678901234567890") };
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum(input), "First element is null, second is non‑null; after entering the loop the code calls min() on a null current, causing NPE.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void testMinimumAllNullExceptFirst() {
        BigInteger[] input = { new BigInteger("987654321"), null, null };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(input));
        assertTrue(ex.getMessage().contains("null BigInteger"));
    }

    // --------------------------------------------------------------------- //
    @Test
    void testMinimumNullArrayReference() {
        // Passing a null var‑args array triggers a NPE when the method accesses length.
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((BigInteger[]) null));
    }

    // --------------------------------------------------------------------- //
    @Test
    void testMinimumLargeValues() {
        BigInteger[] input = { // Long.MAX_VALUE + 1
        new BigInteger("9223372036854775808"), // 2^64‑1
        new BigInteger("18446744073709551615"), // -(2^64)
        new BigInteger("-9223372036854775809"), new BigInteger("-18446744073709551616") };
        assertEquals(new BigInteger("-18446744073709551616"), MathUtilities.minimum(input));
    }

    // --------------------------------------------------------------------- //
    @Test
    void testMinimumImmutability() {
        BigInteger[] original = { new BigInteger("5"), new BigInteger("10"), new BigInteger("15") };
        // Keep a copy for later comparison
        BigInteger[] copy = original.clone();
        BigInteger result = MathUtilities.minimum(original);
        assertEquals(new BigInteger("5"), result);
        // Verify the original array has not been altered
        assertArrayEquals(copy, original, "The input array must remain unchanged after the call.");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideMinimumMultipleNullsFirstNull")
    void testMinimumMultipleNullsFirstNull(String description, BigInteger[] input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MathUtilities.minimum(input), description);
    }
}
