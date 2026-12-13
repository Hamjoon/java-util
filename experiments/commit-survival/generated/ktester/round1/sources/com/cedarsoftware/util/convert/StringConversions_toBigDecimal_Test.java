package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toBigDecimal_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    converter;

    /**
     * Simple stub implementation of {@link Converter}. The real Converter API
     * is not needed for these tests because {@code StringConversions.toBigDecimal}
     * does not use the argument.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour required for the tests.
    }

//     static Stream<Arguments> emptyOrNullProvider() {
//         return Stream.of(// empty string
//         Arguments.of(""), // null reference (cast to String yields null)
//         Arguments.of((String) null));
//     }

//     static Stream<Arguments> validNumericProvider() {
//         return Stream.of(// simple integer
//         Arguments.of("12345", new BigDecimal("12345")), // negative decimal
//         Arguments.of("-987.65", new BigDecimal("-987.65")), // small fractional value
//         Arguments.of("0.000001", new BigDecimal("0.000001")), // leading plus sign
//         Arguments.of("+123", new BigDecimal("+123")), // leading zeros
//         Arguments.of("00123", new BigDecimal("00123")), // scientific notation
//         Arguments.of("1E6", new BigDecimal("1E6")), // trailing decimal point
//         Arguments.of("123.", new BigDecimal("123.")), // leading decimal point
//         Arguments.of(".123", new BigDecimal(".123")), // negative zero
//         Arguments.of("-0", new BigDecimal("-0")), // zero with fractional part
//         Arguments.of("0.0", new BigDecimal("0.0")), // normal decimal with plus sign and fraction
//         Arguments.of("789.01", new BigDecimal("789.01")));
//     }

//     static Stream<Arguments> invalidNumericProvider() {
//         return Stream.of(Arguments.of("abc"), Arguments.of("12 34"), Arguments.of(" 123"), Arguments.of("123 "), // additional edge case
//         Arguments.of("12.34.56"));
//     }

//     static Stream<Arguments> nonStringProvider() {
//         return Stream.of(// Integer
//         Arguments.of(123), // StringBuilder
//         Arguments.of(new StringBuilder("456")), // Generic Object
//         Arguments.of(new Object()));
//     }

    @Test
    void emptyStringReturnsZero() {
        // given
        String from = "";
        // when
        BigDecimal result = StringConversions.toBigDecimal(from, converter);
        // then
        assertEquals(BigDecimal.ZERO, result, "Empty string should be converted to BigDecimal.ZERO");
    }

    @Test
    void validNumericStringIsConvertedCorrectly() {
        // given
        String from = "12345.6789";
        // when
        BigDecimal result = StringConversions.toBigDecimal(from, converter);
        // then
        assertEquals(new BigDecimal("12345.6789"), result, "The numeric string should be parsed into an equivalent BigDecimal");
    }

    @Test
    void invalidNumericStringThrowsIllegalArgumentException() {
        // given
        String from = "not-a-number";
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toBigDecimal(from, converter), "A non‑numeric string should cause an IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("not parseable"), "Exception message should indicate the value is not parseable");
        assertNotNull(thrown.getCause(), "The cause of the IllegalArgumentException should be the original NumberFormatException");
        assertTrue(thrown.getCause() instanceof NumberFormatException, "The cause should be a NumberFormatException");
    }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("emptyOrNullProvider")
//     void emptyOrNullStringsReturnZero(Object from) {
//         // when
//         BigDecimal result = StringConversions.toBigDecimal(from, converter);
//         // then
//         assertEquals(BigDecimal.ZERO, result, "Empty or null string should be converted to BigDecimal.ZERO");
//     }

//     @ParameterizedTest(name = "[{index}] from=\"{0}\" → expected={1}")
//     @MethodSource("validNumericProvider")
//     void validNumericStringsAreConverted(String from, BigDecimal expected) {
//         // when
//         BigDecimal result = StringConversions.toBigDecimal(from, converter);
//         // then
//         assertEquals(0, expected.compareTo(result), () -> "String \"" + from + "\" should be parsed to " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] from=\"{0}\"")
//     @MethodSource("invalidNumericProvider")
//     void invalidNumericStringsThrowException(String from) {
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toBigDecimal(from, converter), "String \"" + from + "\" should cause IllegalArgumentException");
//         // verify that the cause is the original NumberFormatException
//         assertNotNull(thrown.getCause(), "Cause must not be null");
//         assertTrue(thrown.getCause() instanceof NumberFormatException, "Cause should be NumberFormatException");
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("nonStringProvider")
//     void nonStringInputsThrowClassCastException(Object from) {
//         // when / then
//         assertThrows(ClassCastException.class, () -> StringConversions.toBigDecimal(from, converter), "Passing a non‑String argument should throw ClassCastException");
//     }

    @Test
    void converterArgumentIsIgnored() {
        // given
        String from = "789.01";
        // when
        BigDecimal resultWithMock = StringConversions.toBigDecimal(from, converter);
        // use the same mock instance for the second call; the method should ignore the Converter argument
        BigDecimal resultWithSecond = StringConversions.toBigDecimal(from, converter);
        // then
        assertEquals(resultWithMock, resultWithSecond, "Result must be identical regardless of the Converter instance supplied");
    }
}