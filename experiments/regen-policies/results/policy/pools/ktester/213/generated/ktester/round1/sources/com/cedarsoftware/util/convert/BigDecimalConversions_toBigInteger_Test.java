package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The real Converter is not used by the method under test,
        // but we create one to satisfy the method signature for the simple tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    /**
     * Provides a stream of arguments covering every "Valid BigDecimal" case from the JSON spec.
     *
     * The {@code Converter} argument is either {@code null}, a real instance, or a Mockito mock
     * – the method under test ignores it, but we include the variations to mirror the spec.
     */
    private static Stream<Arguments> validConversionProvider() {
        // Helper to create a mock Converter (used in one of the edge cases)
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(// ----- Group: Valid BigDecimal conversions -----
        Arguments.of(new BigDecimal("0"), null, BigInteger.ZERO), Arguments.of(new BigDecimal("12345678901234567890"), null, new BigInteger("12345678901234567890")), Arguments.of(new BigDecimal("-987654321"), null, new BigInteger("-987654321")), // Fractional values are truncated toward zero
        Arguments.of(new BigDecimal("123.999"), null, new BigInteger("123")), Arguments.of(new BigDecimal("-45.678"), null, new BigInteger("-45")), // Scientific notation with positive exponent – integer after scaling
        Arguments.of(new BigDecimal("1E+10"), null, new BigInteger("10000000000")), // Very small negative value rounds to zero
        Arguments.of(new BigDecimal("-2E-3"), null, BigInteger.ZERO), // ----- Group: Valid BigDecimal edge cases -----
        Arguments.of(new BigDecimal("123.000"), null, new BigInteger("123")), Arguments.of(new BigDecimal("-0.0"), null, BigInteger.ZERO), Arguments.of(new BigDecimal("1.23E2"), null, new BigInteger("123")), Arguments.of(new BigDecimal("1.23E-2"), null, BigInteger.ZERO), // Very large exponent – we compute the expected value via BigDecimal itself
        Arguments.of(new BigDecimal("1E+1000"), null, new BigDecimal("1E+1000").toBigInteger()), // Very small exponent – truncates to zero
        Arguments.of(new BigDecimal("1E-1000"), null, BigInteger.ZERO), // Huge integer with a non‑null (mock) Converter – converter is ignored
        Arguments.of(new BigDecimal("99999999999999999999999999999999999999"), mockConverter, new BigInteger("99999999999999999999999999999999999999")));
    }

    /**
     * Supplies the invalid‑input test cases defined in the JSON document.
     */
    private static Stream<Arguments> invalidConversionProvider() {
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(// Null source – regardless of converter
        Arguments.of(null, null, NullPointerException.class), Arguments.of(null, mockConverter, NullPointerException.class), // Wrong type – Integer
        Arguments.of(Integer.valueOf(42), null, ClassCastException.class), // Wrong type – String
        Arguments.of("not a number", mockConverter, ClassCastException.class));
    }

    @Test
    void toBigInteger_positiveValue() {
        // given
        BigDecimal source = new BigDecimal("12345678901234567890");
        // when
        BigInteger result = BigDecimalConversions.toBigInteger(source, converter);
        // then
        assertEquals(new BigInteger("12345678901234567890"), result);
    }

    @Test
    void toBigInteger_zeroValue() {
        // given
        BigDecimal source = BigDecimal.ZERO;
        // when
        BigInteger result = BigDecimalConversions.toBigInteger(source, converter);
        // then
        assertEquals(BigInteger.ZERO, result);
    }

    @Test
    void toBigInteger_negativeValue() {
        // given
        BigDecimal source = new BigDecimal("-98765432109876543210");
        // when
        BigInteger result = BigDecimalConversions.toBigInteger(source, converter);
        // then
        assertEquals(new BigInteger("-98765432109876543210"), result);
    }

    @Test
    void toBigInteger_nullSource_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toBigInteger(source, converter));
    }

    @Test
    void toBigInteger_invalidType_throwsClassCastException() {
        // given
        Object source = "not a BigDecimal";
        // when / then
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toBigInteger(source, converter));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toBigInteger_validScenarios(BigDecimal from, Converter conv, BigInteger expected) {
        // when
        BigInteger result = BigDecimalConversions.toBigInteger(from, conv);
        // then
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidConversionProvider")
    void toBigInteger_invalidScenarios(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toBigInteger(from, conv));
    }

    @Test
    void toBigInteger_veryLargeExponent_lengthCheck() {
        // given
        BigDecimal source = new BigDecimal("1E+1000");
        // when
        BigInteger result = BigDecimalConversions.toBigInteger(source, converter);
        // then – the string representation should be "1" followed by 1000 zeros
        String resultStr = result.toString();
        assertEquals(1001, resultStr.length(), "Result should have 1 digit plus 1000 zeros");
        assertTrue(resultStr.matches("^1[0]+$"), "Result should consist of a leading 1 and only zeros thereafter");
    }
}
