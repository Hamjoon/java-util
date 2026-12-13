package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toBigInteger_Test {

    /**
     * A (mocked) {@link Converter} instance – the method does not use it, but it must be supplied.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a mock because the conversion logic does not depend on the Converter implementation.
        converter = mock(Converter.class);
    }

    /**
     * Empty string and {@code null} inputs – both should yield {@code BigInteger.ZERO}.
     */
    static Stream<Arguments> emptyAndNullInputProvider() {
        return Stream.of(Arguments.of("", null, BigInteger.ZERO), Arguments.of(null, null, BigInteger.ZERO));
    }

    /**
     * Valid integer representations (including signs and leading zeros).
     */
    static Stream<Arguments> validIntegerStringsProvider() {
        return Stream.of(Arguments.of("12345", null, new BigInteger("12345")), Arguments.of("-987", null, new BigInteger("-987")), Arguments.of("+77", null, new BigInteger("77")), Arguments.of("0000123", null, new BigInteger("123")));
    }

    /**
     * Decimal strings – the fractional part must be discarded (truncation toward zero).
     */
    static Stream<Arguments> decimalTruncationProvider() {
        return Stream.of(Arguments.of("123.456", null, new BigInteger("123")), Arguments.of("-123.456", null, new BigInteger("-123")), Arguments.of(".5", null, new BigInteger("0")));
    }

    /**
     * Numbers that exceed the range of {@code long} – they must still be parsed correctly.
     */
    static Stream<Arguments> largeNumbersProvider() {
        return Stream.of(Arguments.of("123456789012345678901234567890", null, new BigInteger("123456789012345678901234567890")), Arguments.of("-999999999999999999999999999999", null, new BigInteger("-999999999999999999999999999999")));
    }

    /**
     * Scientific notation is accepted by {@link BigDecimal} and converted to an integer.
     */
    static Stream<Arguments> specialNumericFormatsProvider() {
        return Stream.of(Arguments.of("1E3", null, new BigInteger("1000")));
    }

    /**
     * Inputs that cannot be parsed as a number – an {@link IllegalArgumentException} is expected.
     */
    static Stream<Arguments> invalidFormatsProvider() {
        return Stream.of(Arguments.of("abc123", IllegalArgumentException.class), Arguments.of("+", IllegalArgumentException.class), Arguments.of("-", IllegalArgumentException.class), Arguments.of(" 42 ", IllegalArgumentException.class));
    }

    /**
     * Non‑String objects cause a {@link ClassCastException} before any parsing occurs.
     */
    static Stream<Arguments> nonStringInputProvider() {
        return Stream.of(Arguments.of(12345, ClassCastException.class));
    }

    @Test
    void whenNullString_thenReturnsZero() {
        // given
        Object source = null;
        // when
        BigInteger result = StringConversions.toBigInteger(source, converter);
        // then
        assertEquals(BigInteger.ZERO, result, "Null input should be converted to BigInteger.ZERO");
    }

    @Test
    void whenEmptyString_thenReturnsZero() {
        // given
        Object source = "";
        // when
        BigInteger result = StringConversions.toBigInteger(source, converter);
        // then
        assertEquals(BigInteger.ZERO, result, "Empty string should be converted to BigInteger.ZERO");
    }

    @Test
    void whenValidIntegerString_thenParsesCorrectly() {
        // given
        Object source = "12345678901234567890";
        // when
        BigInteger result = StringConversions.toBigInteger(source, converter);
        // then
        assertEquals(new BigInteger("12345678901234567890"), result);
    }

    @Test
    void whenValidDecimalString_thenTruncatesFraction() {
        // given
        Object source = "9876.54321";
        // when
        BigInteger result = StringConversions.toBigInteger(source, converter);
        // then
        // BigDecimal#toBigInteger discards the fractional part (does not round)
        assertEquals(new BigInteger("9876"), result);
    }

    @Test
    void whenInvalidNumberString_thenThrowsIllegalArgumentException() {
        // given
        Object source = "not-a-number";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toBigInteger(source, converter));
        assertTrue(ex.getMessage().contains("Value 'not-a-number' not parseable as a BigInteger value."), "Exception message should contain the original value");
        assertNotNull(ex.getCause(), "Cause of the exception should be the parsing exception");
    }

    @ParameterizedTest(name = "Empty/Null input: from={0}")
    @MethodSource("emptyAndNullInputProvider")
    void whenEmptyOrNullInput_thenReturnsZero(Object from, Converter conv, BigInteger expected) {
        // The method treats null and empty strings as “empty” via StringUtilities.isEmpty().
        BigInteger result = StringConversions.toBigInteger(from, conv);
        assertEquals(expected, result, () -> "Input [" + from + "] should be converted to BigInteger.ZERO");
    }

    @ParameterizedTest(name = "Decimal truncation: from={0}")
    @MethodSource("decimalTruncationProvider")
    void whenDecimalString_thenTruncatesFraction(Object from, Converter conv, BigInteger expected) {
        BigInteger result = StringConversions.toBigInteger(from, conv);
        assertEquals(expected, result, () -> "Decimal input [" + from + "] should be truncated to " + expected);
    }

    @ParameterizedTest(name = "Large number: from={0}")
    @MethodSource("largeNumbersProvider")
    void whenLargeNumberString_thenParsesCorrectly(Object from, Converter conv, BigInteger expected) {
        BigInteger result = StringConversions.toBigInteger(from, conv);
        assertEquals(expected, result, () -> "Large numeric input [" + from + "] should be parsed correctly");
    }

    @ParameterizedTest(name = "Special numeric format: from={0}")
    @MethodSource("specialNumericFormatsProvider")
    void whenSpecialNumericFormat_thenParsesCorrectly(Object from, Converter conv, BigInteger expected) {
        BigInteger result = StringConversions.toBigInteger(from, conv);
        assertEquals(expected, result, () -> "Scientific notation [" + from + "] should be converted to " + expected);
    }

    @ParameterizedTest(name = "Invalid format: from={0}")
    @MethodSource("invalidFormatsProvider")
    void whenInvalidFormat_thenThrowsIllegalArgumentException(String from, Class<? extends Throwable> exceptionClass) {
        Throwable ex = assertThrows(exceptionClass, () -> StringConversions.toBigInteger(from, null), () -> "Input [" + from + "] should cause an IllegalArgumentException");
        // Verify that the original parsing exception is wrapped.
        assertNotNull(ex.getCause(), "Cause of the IllegalArgumentException should be the parsing exception");
        assertTrue(ex.getMessage().contains("Value '" + from + "' not parseable as a BigInteger value."), "Exception message must contain the offending value");
    }

    @ParameterizedTest(name = "Non‑String input: from={0}")
    @MethodSource("nonStringInputProvider")
    void whenNonStringInput_thenThrowsClassCastException(Object from, Class<? extends Throwable> exceptionClass) {
        assertThrows(exceptionClass, () -> StringConversions.toBigInteger(from, null), () -> "Non‑String input [" + from + "] should cause a ClassCastException");
    }
}
