package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toBigInteger_Test {

    /**
     * The Converter is not used by the method under test, but the signature requires it.
     */
    @Mock
    Converter mockConverter;

    private static Stream<org.junit.jupiter.params.provider.Arguments> validIntegerConversions() {
        return Stream.of(arguments("Plain integer BigDecimal", new BigDecimal("123"), BigInteger.valueOf(123)), arguments("Zero value", new BigDecimal("0"), BigInteger.ZERO), arguments("Negative integer", new BigDecimal("-987654321"), new BigInteger("-987654321")));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validFractionalConversions() {
        return Stream.of(arguments("Positive fractional – fraction discarded", new BigDecimal("123.999"), BigInteger.valueOf(123)), arguments("Negative fractional – truncates toward zero", new BigDecimal("-45.67"), BigInteger.valueOf(-45)));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validVeryLargeNumbers() {
        return Stream.of(arguments("Number far beyond primitive range", new BigDecimal("123456789012345678901234567890"), new BigInteger("123456789012345678901234567890")));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validScientificNotation() {
        return Stream.of(arguments("Positive exponent", new BigDecimal("1.23E3"), BigInteger.valueOf(1230)), arguments("Negative sign & lower‑case exponent", new BigDecimal("-4.56e2"), BigInteger.valueOf(-456)), arguments("Explicit leading plus sign", new BigDecimal("+789"), BigInteger.valueOf(789)));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validZeroVariations() {
        return Stream.of(arguments("Zero with positive scale", new BigDecimal("0.0000"), BigInteger.ZERO), arguments("Negative zero representation", new BigDecimal("-0.0"), BigInteger.ZERO));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validBeyondLongRange() {
        return Stream.of(arguments("One greater than Long.MAX_VALUE", new BigDecimal("9223372036854775808"), new BigInteger("9223372036854775808")), arguments("One less than Long.MIN_VALUE", new BigDecimal("-9223372036854775809"), new BigInteger("-9223372036854775809")));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> invalidNullSource() {
        return Stream.of(arguments("Casting null to BigDecimal then invoking toBigInteger() throws NPE", null));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> invalidNonBigDecimal() {
        return Stream.of(arguments("Integer source", Integer.valueOf(42)), arguments("String source", "some string"), arguments("Boolean source", Boolean.TRUE));
    }

    @Test
    @DisplayName("toBigInteger returns exact integer value for a whole‑number BigDecimal")
    void toBigInteger_WholeNumber() {
        // given
        BigDecimal from = new BigDecimal("123456789");
        BigInteger expected = new BigInteger("123456789");
        // when
        BigInteger actual = BigDecimalConversions.toBigInteger(from, mockConverter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("toBigInteger truncates fractional part of a BigDecimal")
    void toBigInteger_FractionalNumber() {
        // given
        BigDecimal from = new BigDecimal("98765.4321");
        // BigDecimal.toBigInteger() discards the fraction
        BigInteger expected = new BigInteger("98765");
        // when
        BigInteger actual = BigDecimalConversions.toBigInteger(from, mockConverter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("toBigInteger throws ClassCastException when the source object is not a BigDecimal")
    void toBigInteger_NonBigDecimal() {
        // given
        Object notABigDecimal = "not a number";
        // when / then
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toBigInteger(notABigDecimal, mockConverter));
    }

    @Test
    @DisplayName("toBigInteger throws NullPointerException when the source object is null")
    void toBigInteger_NullSource() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toBigInteger(nullSource, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validIntegerConversions")
    @DisplayName("Valid conversions – integer values")
    void toBigInteger_ValidInteger(String description, BigDecimal from, BigInteger expected) {
        // when
        BigInteger actual = BigDecimalConversions.toBigInteger(from, null);
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validFractionalConversions")
    @DisplayName("Valid conversions – fractional values (truncation toward zero)")
    void toBigInteger_ValidFractional(String description, BigDecimal from, BigInteger expected) {
        BigInteger actual = BigDecimalConversions.toBigInteger(from, null);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validVeryLargeNumbers")
    @DisplayName("Valid conversions – very large numbers")
    void toBigInteger_VeryLarge(String description, BigDecimal from, BigInteger expected) {
        BigInteger actual = BigDecimalConversions.toBigInteger(from, null);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validScientificNotation")
    @DisplayName("Valid conversions – scientific notation and explicit sign")
    void toBigInteger_ScientificNotation(String description, BigDecimal from, BigInteger expected) {
        BigInteger actual = BigDecimalConversions.toBigInteger(from, null);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validZeroVariations")
    @DisplayName("Valid conversions – zero variations with scale")
    void toBigInteger_ZeroVariations(String description, BigDecimal from, BigInteger expected) {
        BigInteger actual = BigDecimalConversions.toBigInteger(from, null);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validBeyondLongRange")
    @DisplayName("Valid conversions – magnitude beyond primitive long range")
    void toBigInteger_BeyondLongRange(String description, BigDecimal from, BigInteger expected) {
        BigInteger actual = BigDecimalConversions.toBigInteger(from, null);
        assertEquals(expected, actual, description);
    }

    @Test
    @DisplayName("Valid conversion – non‑null converter argument (mocked)")
    void toBigInteger_WithMockConverter() {
        // given
        BigDecimal from = new BigDecimal("777");
        // when
        BigInteger actual = BigDecimalConversions.toBigInteger(from, mockConverter);
        // then
        assertEquals(BigInteger.valueOf(777), actual);
    }

    @Test
    @DisplayName("Valid conversion – converter that would throw if used")
    void toBigInteger_WithThrowingConverter() {
        // given a Converter mock that throws on any call (should never be invoked)
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new IllegalStateException("Converter should not be called")).when(throwingConverter).convert(Mockito.any(), Mockito.any());
        BigDecimal from = new BigDecimal("42");
        // when
        BigInteger actual = BigDecimalConversions.toBigInteger(from, throwingConverter);
        // then
        assertEquals(BigInteger.valueOf(42), actual);
    }
}
