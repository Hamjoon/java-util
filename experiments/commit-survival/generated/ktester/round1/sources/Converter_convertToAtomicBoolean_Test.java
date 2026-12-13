package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToAtomicBoolean_Test {

    /**
     * Supplies successful conversion scenarios.
     */
    static Stream<Arguments> successCases() {
        return Stream.of(
                // Boolean values
                Arguments.of(Boolean.TRUE, true, "Boolean.TRUE should map to true"),
                Arguments.of(Boolean.FALSE, false, "Boolean.FALSE should map to false"),
                // String variations
                Arguments.of("TrUe", true, "Mixed‑case string \"TrUe\" should be true"),
                Arguments.of("false", false, "Lower‑case string \"false\" should be false"),
                Arguments.of("  true  ", true, "String with surrounding whitespace should be trimmed and true"),
                Arguments.of("1", true, "Numeric string \"1\" should be interpreted as true"),
                // Numeric primitives and wrappers
                Arguments.of(1, true, "Integer 1 should be true"),
                Arguments.of(0, false, "Integer 0 should be false"),
                Arguments.of(0.0, false, "Floating‑point zero should be false"),
                Arguments.of(3.14, true, "Non‑zero double should be true"),
                Arguments.of(Long.valueOf(123L), true, "Non‑zero Long should be true"),
                Arguments.of(Long.valueOf(0L), false, "Zero Long should be false"),
                // Atomic types
                Arguments.of(new AtomicBoolean(true), true, "Existing AtomicBoolean(true) should return same instance (value true)"),
                Arguments.of(new AtomicBoolean(false), false, "Existing AtomicBoolean(false) should return same instance (value false)"),
                Arguments.of(new AtomicInteger(0), false, "AtomicInteger(0) should be false"),
                Arguments.of(new AtomicInteger(5), true, "AtomicInteger(5) should be true"),
                Arguments.of(new AtomicLong(0L), false, "AtomicLong(0) should be false"),
                Arguments.of(new AtomicLong(123L), true, "AtomicLong(123) should be true"),
                // BigInteger / BigDecimal
                Arguments.of(new BigInteger("0"), false, "BigInteger zero should be false"),
                Arguments.of(new BigInteger("42"), true, "BigInteger non‑zero should be true"),
                Arguments.of(new BigDecimal("0.0"), false, "BigDecimal zero should be false"),
                Arguments.of(new BigDecimal("2.718"), true, "BigDecimal non‑zero should be true")
        );
    }

    /**
     * Supplies inputs that are expected to raise {@code IllegalArgumentException}.
     */
    static Stream<Arguments> exceptionCases() {
        return Stream.of(
                Arguments.of("yes", "Unsupported textual value \"yes\" should cause IllegalArgumentException"),
                Arguments.of("", "Empty string should cause IllegalArgumentException"),
                Arguments.of("   ", "String containing only whitespace should cause IllegalArgumentException"),
                Arguments.of("null", "String literal \"null\" should cause IllegalArgumentException"),
                Arguments.of(Double.NaN, "Double.NaN should cause IllegalArgumentException"),
                Arguments.of(Float.NaN, "Float.NaN should cause IllegalArgumentException"),
                Arguments.of(new Object(), "Unsupported generic Object should cause IllegalArgumentException"),
                Arguments.of(new int[]{1, 2}, "Array type should cause IllegalArgumentException"),
                Arguments.of(Arrays.asList(true), "Collection (List) should cause IllegalArgumentException"),
                Arguments.of(DayOfWeek.MONDAY, "Enum type should cause IllegalArgumentException")
        );
    }

    @Test
    void convertNullReturnsNull() {
        AtomicBoolean result = Converter.convertToAtomicBoolean(null);
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertBooleanTrue() {
        AtomicBoolean result = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true when source is Boolean.TRUE");
    }

    @Test
    void convertBooleanFalse() {
        AtomicBoolean result = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false when source is Boolean.FALSE");
    }

    @Test
    void convertStringTrue() {
        AtomicBoolean result = Converter.convertToAtomicBoolean("true");
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true when source is the string \"true\"");
    }

    @Test
    void convertStringFalse() {
        AtomicBoolean result = Converter.convertToAtomicBoolean("false");
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false when source is the string \"false\"");
    }

    @Test
    void convertIntegerOne() {
        AtomicBoolean result = Converter.convertToAtomicBoolean(Integer.valueOf(1));
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true when source is integer 1");
    }

    @Test
    void convertIntegerZero() {
        AtomicBoolean result = Converter.convertToAtomicBoolean(Integer.valueOf(0));
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false when source is integer 0");
    }

    @Test
    void convertLongNonZero() {
        AtomicBoolean result = Converter.convertToAtomicBoolean(Long.valueOf(123L));
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should be true for any non‑zero long value");
    }

    @Test
    void convertLongZero() {
        AtomicBoolean result = Converter.convertToAtomicBoolean(Long.valueOf(0L));
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false for zero long value");
    }

    /**
     * Covers all conversions that should succeed and return a non‑null
     * {@link AtomicBoolean}. The expected boolean value is asserted via
     * {@link AtomicBoolean#get()}.
     */
    @ParameterizedTest(name = "{index}: convertToAtomicBoolean({0}) => {1}")
    @MethodSource("successCases")
    void convertToAtomicBoolean_success(Object input, Boolean expectedValue, String description) {
        AtomicBoolean result = Converter.convertToAtomicBoolean(input);
        assertNotNull(result, description);
        assertEquals(expectedValue, result.get(), description);
    }

    /**
     * Ensures that when the source is already an {@link AtomicBoolean},
     * the same instance is returned (identity equality).
     */
    @Test
    void convertAtomicBoolean_returnsSameInstance() {
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean result = Converter.convertToAtomicBoolean(original);
        assertSame(original, result, "Method should return the same AtomicBoolean instance");
    }

    /**
     * Verifies that unsupported inputs cause an {@link IllegalArgumentException}.
     */
    @ParameterizedTest(name = "{index}: convertToAtomicBoolean({0}) throws IllegalArgumentException")
    @MethodSource("exceptionCases")
    void convertToAtomicBoolean_throws(Object input, String description) {
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convertToAtomicBoolean(input),
                description);
    }
}