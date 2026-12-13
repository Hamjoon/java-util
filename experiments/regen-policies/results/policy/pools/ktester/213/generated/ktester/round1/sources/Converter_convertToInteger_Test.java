package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToInteger_Test {

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> nullAndSimpleProvider() {
        return Stream.of(// null → null
        Arguments.of(null, null), // Integer already → same value
        Arguments.of(123, 123));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> numericProvider() {
        return Stream.of(// Long within range
        Arguments.of(42L, 42), // Long equal to Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // Long > Integer.MAX_VALUE – overflow (int narrowing)
        Arguments.of(2147483648L, -2147483648), // Double with fraction – truncation toward zero
        Arguments.of(3.14, 3), // Negative Double – truncation toward zero
        Arguments.of(-7.9, -7), // Byte (promoted)
        Arguments.of((byte) 127, 127), // Short within range
        Arguments.of((short) 32000, 32000), // BigInteger exceeding int range – lower 32 bits kept
        Arguments.of(new BigInteger("1234567890123456789"), -1317624576), // BigDecimal with fraction – truncation
        Arguments.of(new BigDecimal("12345.6789"), 12345));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> stringExceptionProvider() {
        return Stream.of(Arguments.of("abc"), Arguments.of("2147483648"), Arguments.of(""));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of(Boolean.TRUE), Arguments.of(new int[] { 1, 2, 3 }));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> specialNumericEdgeProvider() {
        return Stream.of(Arguments.of("NaN"), Arguments.of("Infinity"), Arguments.of("-Infinity"));
    }

    @Test
    void convertNullReturnsNull() {
        Integer result = Converter.convertToInteger(null);
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertIntegerReturnsSameValue() {
        Integer source = 42;
        Integer result = Converter.convertToInteger(source);
        assertEquals(source, result, "Converting an Integer should return the same value");
    }

    @Test
    void convertStringNumericReturnsInteger() {
        String source = "12345";
        Integer result = Converter.convertToInteger(source);
        assertEquals(12345, result);
    }

    @Test
    void convertStringWithWhitespaceIsTrimmed() {
        String source = "   77  ";
        Integer result = Converter.convertToInteger(source);
        assertEquals(77, result);
    }

    @Test
    void convertStringNonNumericReturnsNull() {
        String source = "abc123";
        Integer result = Converter.convertToInteger(source);
        // The Converter returns null when a String cannot be parsed as a number.
        assertNull(result, "Non‑numeric String should result in null");
    }

    @Test
    void convertDoubleIsRoundedTowardsZero() {
        Double source = 12.9;
        Integer result = Converter.convertToInteger(source);
        assertEquals(12, result, "Double should be truncated toward zero");
    }

    @Test
    void convertFloatIsRoundedTowardsZero() {
        Float source = -7.4f;
        Integer result = Converter.convertToInteger(source);
        assertEquals(-7, result, "Float should be truncated toward zero");
    }

    @Test
    void convertLongIsNarrowedCorrectly() {
        // exceeds Integer.MAX_VALUE, expect overflow handling
        Long source = 3_000_000_000L;
        Integer result = Converter.convertToInteger(source);
        // The built‑in conversion follows Java narrowing rules (high bits are discarded)
        assertEquals((int) (long) source, result);
    }

    @Test
    void convertBooleanTrueReturnsOne() {
        Boolean source = Boolean.TRUE;
        Integer result = Converter.convertToInteger(source);
        assertEquals(1, result);
    }

    @Test
    void convertBooleanFalseReturnsZero() {
        Boolean source = Boolean.FALSE;
        Integer result = Converter.convertToInteger(source);
        assertEquals(0, result);
    }

    @Test
    void convertUnsupportedTypeReturnsNull() {
        // No conversion rule for plain Object → Integer
        Object source = new Object();
        Integer result = Converter.convertToInteger(source);
        assertNull(result, "Unsupported source type should yield null");
    }

    @Test
    void convertCharDigitReturnsCorrespondingInteger() {
        Character source = '5';
        Integer result = Converter.convertToInteger(source);
        assertEquals(5, result);
    }

    @Test
    void convertCharNonDigitReturnsNull() {
        Character source = 'x';
        Integer result = Converter.convertToInteger(source);
        assertNull(result);
    }

    @Test
    void convertByteArrayIsNotSupportedAndReturnsNull() {
        byte[] source = { 1, 2, 3 };
        Integer result = Converter.convertToInteger(source);
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] convertToInteger({0}) => {1}")
    @MethodSource("nullAndSimpleProvider")
    void convertNullAndSimpleTypes(Object input, Integer expected) {
        Integer result = Converter.convertToInteger(input);
        assertEquals(expected, result, () -> "Converting " + (input == null ? "null" : input.getClass().getSimpleName()) + " should produce " + expected);
    }

    @ParameterizedTest(name = "[{index}] convertToInteger({0}) => {1}")
    @MethodSource("numericProvider")
    void convertNumericTypes(Object input, Integer expected) {
        Integer result = Converter.convertToInteger(input);
        assertEquals(expected, result, () -> "Numeric conversion of " + input.getClass().getSimpleName() + " should yield " + expected);
    }

    @ParameterizedTest(name = "[{index}] convertToInteger(\"{0}\") throws NumberFormatException")
    @MethodSource("stringExceptionProvider")
    void convertStringThrowsNumberFormatException(String input) {
        assertThrows(NumberFormatException.class, () -> Converter.convertToInteger(input), () -> "Parsing non‑numeric or overflow string \"" + input + "\" should throw NumberFormatException");
    }

    @ParameterizedTest(name = "[{index}] convertToInteger({0}) throws IllegalArgumentException")
    @MethodSource("unsupportedTypeProvider")
    void convertUnsupportedTypesThrowsIllegalArgumentException(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToInteger(input), () -> "Converting unsupported type " + input.getClass().getSimpleName() + " should throw IllegalArgumentException");
    }

    @ParameterizedTest(name = "[{index}] convertToInteger(\"{0}\") throws IllegalArgumentException")
    @MethodSource("specialNumericEdgeProvider")
    void convertSpecialNumericEdgeCasesThrowsIllegalArgumentException(String input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToInteger(input), () -> "Converting special numeric string \"" + input + "\" should throw IllegalArgumentException");
    }
}
