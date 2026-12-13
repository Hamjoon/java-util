package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toBigInteger_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Valid conversions – group “Valid conversions”
        Arguments.of("Positive whole-number BigDecimal", new BigDecimal("12345"), new BigInteger("12345")), Arguments.of("Positive BigDecimal with fractional part (truncation)", new BigDecimal("12345.678"), new BigInteger("12345")), Arguments.of("Negative BigDecimal with fractional part (truncation)", new BigDecimal("-9876.543"), new BigInteger("-9876")), Arguments.of("Zero value conversion", new BigDecimal("0"), new BigInteger("0")), Arguments.of("Very large BigDecimal (1E30)", new BigDecimal("1E30"), new BigInteger("1000000000000000000000000000000")), // Additional valid conversions – group “Additional valid conversions”
        Arguments.of("Trailing zeros after decimal point", new BigDecimal("12345.00"), new BigInteger("12345")), Arguments.of("Very small positive number (1E-10) truncates to zero", new BigDecimal("1E-10"), new BigInteger("0")), Arguments.of("Very small negative number (-1E-10) truncates to zero", new BigDecimal("-1E-10"), new BigInteger("0")), Arguments.of("Scientific notation with negative exponent (12345E-2 => 123.45)", new BigDecimal("12345E-2"), new BigInteger("123")), Arguments.of("Negative scientific notation with negative exponent (-12345E-2 => -123.45)", new BigDecimal("-12345E-2"), new BigInteger("-123")), Arguments.of("Value just beyond Long.MAX_VALUE", new BigDecimal("9223372036854775808"), new BigInteger("9223372036854775808")), Arguments.of("Negative value just beyond Long.MIN_VALUE", new BigDecimal("-9223372036854775809"), new BigInteger("-9223372036854775809")), Arguments.of("Positive decimal less than 1 truncates to zero", new BigDecimal("0.9999999999999999999999999999"), new BigInteger("0")), Arguments.of("Negative decimal with absolute value < 1 truncates to zero", new BigDecimal("-0.000000000000000000000001"), new BigInteger("0")));
    }

    static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// Invalid inputs – group “Invalid inputs”
        Arguments.of("Null source object", null, NullPointerException.class), Arguments.of("Non‑BigDecimal object (String)", "not a BigDecimal", ClassCastException.class), // Additional invalid inputs – group “Additional invalid inputs”
        Arguments.of("String object instead of BigDecimal", "not a BigDecimal", ClassCastException.class), Arguments.of("Generic Object instance", new Object(), ClassCastException.class));
    }

    @Test
    void toBigInteger_givenBigDecimalZero_returnsZero() {
        var from = java.math.BigDecimal.ZERO;
        var result = BigDecimalConversions.toBigInteger(from, converter);
        assertEquals(java.math.BigInteger.ZERO, result);
    }

    @Test
    void toBigInteger_givenPositiveBigDecimal_returnsCorrectBigInteger() {
        var from = new java.math.BigDecimal("12345678901234567890.987654321");
        var result = BigDecimalConversions.toBigInteger(from, converter);
        assertEquals(new java.math.BigInteger("12345678901234567890"), result);
    }

    @Test
    void toBigInteger_givenNegativeBigDecimal_returnsCorrectBigInteger() {
        var from = new java.math.BigDecimal("-9876543210.12345");
        var result = BigDecimalConversions.toBigInteger(from, converter);
        assertEquals(new java.math.BigInteger("-9876543210"), result);
    }

    @Test
    void toBigInteger_givenBigDecimalWithFractionalPartTruncatesTowardZero() {
        var from = new java.math.BigDecimal("42.999");
        var result = BigDecimalConversions.toBigInteger(from, converter);
        assertEquals(java.math.BigInteger.valueOf(42), result);
    }

    @Test
    void toBigInteger_givenBigDecimalWithNegativeFractionalPartTruncatesTowardZero() {
        var from = new java.math.BigDecimal("-42.999");
        var result = BigDecimalConversions.toBigInteger(from, converter);
        assertEquals(java.math.BigInteger.valueOf(-42), result);
    }

    @Test
    void toBigInteger_givenNull_throwsNullPointerException() {
        Object from = null;
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toBigInteger(from, converter));
    }

    @Test
    void toBigInteger_givenNonBigDecimal_throwsClassCastException() {
        Object from = "not a BigDecimal";
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toBigInteger(from, converter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toBigInteger_validConversions(String description, BigDecimal from, BigInteger expected) {
        // The Converter argument is deliberately passed as null to verify that the method
        // does not depend on it (the implementation ignores it).
        var result = BigDecimalConversions.toBigInteger(from, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionProvider")
    void toBigInteger_invalidInputs(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toBigInteger(from, null), description);
    }

//     @Test
//     void toBigInteger_givenNonNullConverter_stillConvertsCorrectly() {
//         // Using a real Converter instance (created with the no‑arg constructor)
//         Converter nonNullConverter = new Converter(new ConverterOptions());
//         var from = new BigDecimal("12345");
//         var result = BigDecimalConversions.toBigInteger(from, nonNullConverter);
//         assertEquals(new BigInteger("12345"), result);
//     }

    @Test
    void toBigInteger_givenNullConverterAndNullFrom_throwsNullPointerException() {
        // Both arguments null – the cast to BigDecimal fails before any method call.
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toBigInteger(null, null));
    }
}