package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_isBigIntegerNotZero_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by the signature.
    mockConverter;

    private static Stream<Arguments> zeroAndNonZeroProvider() {
        return Stream.of(// Zero (the constant)
        Arguments.of(BigInteger.ZERO, null, false, "When the supplied BigInteger equals ZERO the method must return false."), // Positive non‑zero
        Arguments.of(BigInteger.ONE, null, true, "A positive non‑zero BigInteger should cause the method to return true."), // Negative non‑zero
        Arguments.of(new BigInteger("-987654321"), null, true, "A negative non‑zero BigInteger must also return true."), // Null reference for `from`
        Arguments.of(null, null, NullPointerException.class, "Passing a null reference for `from` leads to a NPE when `compareTo` is invoked."), // Wrong type (String) – cast failure
        Arguments.of("12345", null, ClassCastException.class, "If `from` is not a BigInteger (e.g., a String) the cast fails and a ClassCastException is thrown."));
    }

    private static Stream<Arguments> additionalCasesProvider() {
        // A mock converter for the single case that explicitly provides one.
        Converter mockedConverter = mock(Converter.class);
        return Stream.of(// Distinct instance representing zero
        Arguments.of(new BigInteger("0"), null, false, "A distinct BigInteger instance representing zero must be treated the same as BigInteger.ZERO and return false."), // Very large positive number
        Arguments.of(new BigInteger("123456789012345678901234567890"), null, true, "A very large positive BigInteger that is not zero should cause the method to return true."), // Negative -1
        Arguments.of(new BigInteger("-1"), null, true, "A negative BigInteger of value -1 (different from the previously tested large negative) must also return true."), // Zero with a non‑null (mocked) Converter – method should ignore the converter
        Arguments.of(new BigInteger("0"), mockedConverter, false, "Even when a non‑null Converter (mocked) is supplied, the method ignores it and still returns false for zero."), // Value larger than Long.MAX_VALUE
        Arguments.of(BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE), null, true, "A BigInteger that exceeds Long.MAX_VALUE but is non‑zero must return true."), // Absolute value of Long.MIN_VALUE (positive magnitude)
        Arguments.of(BigInteger.valueOf(Long.MIN_VALUE).negate(), null, true, "A BigInteger representing the absolute value of Long.MIN_VALUE (negative large magnitude) must return true."));
    }

    @Test
    void returnsFalseWhenBigIntegerIsZero() {
        // GIVEN
        BigInteger zero = BigInteger.ZERO;
        // WHEN
        boolean result = NumberConversions.isBigIntegerNotZero(zero, mockConverter);
        // THEN
        assertFalse(result, "Zero should be considered 'not zero' == false");
    }

    @Test
    void returnsTrueWhenBigIntegerIsPositiveNonZero() {
        // GIVEN
        BigInteger positive = new BigInteger("12345678901234567890");
        // WHEN
        boolean result = NumberConversions.isBigIntegerNotZero(positive, mockConverter);
        // THEN
        assertTrue(result, "Positive non‑zero BigInteger should return true");
    }

    @Test
    void returnsTrueWhenBigIntegerIsNegativeNonZero() {
        // GIVEN
        BigInteger negative = new BigInteger("-9876543210987654321");
        // WHEN
        boolean result = NumberConversions.isBigIntegerNotZero(negative, mockConverter);
        // THEN
        assertTrue(result, "Negative non‑zero BigInteger should return true");
    }

    @Test
    void throwsNullPointerExceptionWhenFromIsNull() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> NumberConversions.isBigIntegerNotZero(nullObj, mockConverter), "Passing null should result in NullPointerException");
    }

    /**
     * Group: “isBigIntegerNotZero - Zero and Non‑zero Values”.
     *
     * Covers:
     *   – zero value
     *   – positive non‑zero
     *   – negative non‑zero
     *   – null reference (expected NPE)
     *   – wrong type (expected ClassCastException)
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("zeroAndNonZeroProvider")
    void isBigIntegerNotZero_ZeroAndNonZeroValues(Object from, Converter converter, Object expected, String description) {
        if (expected instanceof Class) {
            // Expected an exception
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
            assertThrows(ex, () -> NumberConversions.isBigIntegerNotZero(from, converter), description);
        } else {
            // Expected a boolean result
            boolean actual = NumberConversions.isBigIntegerNotZero(from, converter);
            assertEquals((Boolean) expected, actual, description);
        }
    }

    /**
     * Group: “isBigIntegerNotZero - Additional Cases”.
     *
     * Covers a variety of extra scenarios such as distinct zero instances,
     * very large numbers, explicit mock converters, and edge‑case values.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("additionalCasesProvider")
    void isBigIntegerNotZero_AdditionalCases(Object from, Converter converter, Object expected, String description) {
        if (expected instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
            assertThrows(ex, () -> NumberConversions.isBigIntegerNotZero(from, converter), description);
        } else {
            boolean actual = NumberConversions.isBigIntegerNotZero(from, converter);
            assertEquals((Boolean) expected, actual, description);
        }
    }
}
