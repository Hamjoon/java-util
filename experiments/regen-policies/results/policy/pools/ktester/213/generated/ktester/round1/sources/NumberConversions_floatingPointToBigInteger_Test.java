package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_floatingPointToBigInteger_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter is sufficient for these tests – it knows how to turn
        // Strings, Numbers, BigDecimal, etc. into a double.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    static Stream<Arguments> positiveNumberProvider() {
        return Stream.of(// 123.456 → 123
        Arguments.of(123.456, "123"), // 0.9 → 0
        Arguments.of(0.9, "0"));
    }

    static Stream<Arguments> negativeNumberProvider() {
        return Stream.of(// -123.456 → -123
        Arguments.of(-123.456, "-123"), // -0.9 → 0
        Arguments.of(-0.9, "0"));
    }

    @Test
    void shouldConvertPositiveDoubleByFlooring() {
        Double source = 123.456;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(123), result, "Positive double should be floored to the nearest whole number");
    }

    @Test
    void shouldConvertNegativeDoubleByCeiling() {
        Double source = -123.456;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(-123), result, "Negative double should be ceiled (rounded toward zero)");
    }

    @Test
    void shouldHandleZeroCorrectly() {
        Double source = 0.0;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.ZERO, result, "Zero should convert to BigInteger.ZERO");
    }

    @Test
    void shouldConvertStringRepresentingNumber() {
        String source = "987.65";
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(987), result, "String numeric value should be parsed, floored, and converted");
    }

    @Test
    void shouldConvertBigDecimal() {
        BigDecimal source = new BigDecimal("45.9");
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(45), result, "BigDecimal should be converted via double and then floored");
    }

    @Test
    void shouldConvertFloatWrapper() {
        Float source = 12.9f;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(12), result, "Float should be converted to double, floored, and turned into BigInteger");
    }

    @Test
    void shouldConvertLargePositiveDouble() {
        // Long.MAX_VALUE as double
        Double source = 9_223_372_036_854_775_807.0;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE), result, "Large positive double should be floored correctly");
    }

    @Test
    void shouldConvertNegativeWholeNumberWithoutChangingIt() {
        // Converter will turn this into -42.0 double
        Integer source = -42;
        BigInteger result = NumberConversions.floatingPointToBigInteger(source, converter);
        assertEquals(BigInteger.valueOf(-42), result, "Negative whole numbers should remain unchanged after conversion");
    }

    /**
     * Positive numbers – the method must apply {@code Math.floor}.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("positiveNumberProvider")
    void shouldFloorPositiveNumbers(Object from, String expected) {
        BigInteger result = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, () -> "Positive input " + from + " should be floored to " + expected);
    }

    /**
     * Zero – the else‑branch (Math.ceil) is taken, but the result is still 0.
     */
    @Test
    void shouldHandleZeroWithCeil() {
        BigInteger result = NumberConversions.floatingPointToBigInteger(0.0, converter);
        assertEquals(BigInteger.ZERO, result, "Zero should be converted to BigInteger.ZERO");
    }

    /**
     * Negative numbers – the method must apply {@code Math.ceil}.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("negativeNumberProvider")
    void shouldCeilNegativeNumbers(Object from, String expected) {
        BigInteger result = NumberConversions.floatingPointToBigInteger(from, converter);
        assertEquals(new BigInteger(expected), result, () -> "Negative input " + from + " should be ceiled to " + expected);
    }

    /**
     * Extreme finite value – {@code Double.MAX_VALUE}.
     */
    @Test
    void shouldConvertMaximumDouble() {
        // 1.7976931348623157E308
        double max = Double.MAX_VALUE;
        BigInteger result = NumberConversions.floatingPointToBigInteger(max, converter);
        String expectedString = "179769313486231570814527423731704356798070567525844996598917476803157260780028538760589558632766878171540458953514382464234321326889464182768467546703537516986049910576551282076245490090389328944075868508455133942304583236903222948165808559332123348274797826204144723168738177180919299881250404026184124858368";
        assertEquals(new BigInteger(expectedString), result, "Maximum double value should be converted to the exact large BigInteger");
    }

    /**
     * Special floating‑point values that cannot be turned into a {@link BigInteger}.
     */
    @ParameterizedTest(name = "[{index}] from={0} → throws NumberFormatException")
    @ValueSource(strings = { "NaN", "Infinity", "-Infinity" })
    void shouldThrowNumberFormatExceptionForSpecialValues(String special) {
        // The Converter can turn the string into the corresponding double (NaN, ±∞)
        assertThrows(NumberFormatException.class, () -> NumberConversions.floatingPointToBigInteger(special, converter), () -> "Converting '" + special + "' should throw NumberFormatException");
    }

    /**
     * Null source argument – the internal call to {@code toDouble} should NPE.
     */
    @Test
    void shouldPropagateNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> NumberConversions.floatingPointToBigInteger(null, converter), "Passing null as the source should result in NullPointerException");
    }
}
