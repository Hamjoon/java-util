package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;

class Converter_convertToCharacter_Test {

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Null (already covered above, but kept for completeness)
        Arguments.of(null, null), // Direct Character
        Arguments.of('a', 'a'), // Single‑character String
        Arguments.of("b", 'b'), // Integer code points
        Arguments.of(65, 'A'), // null character
        Arguments.of(0, '\u0000'), // max char
        Arguments.of(65535, '\uFFFF'), // Long code points
        Arguments.of(66L, 'B'), // Floating‑point whole numbers
        Arguments.of(65.0, 'A'), // Byte‑like Integer within range
        Arguments.of(255, '\u00FF'), // Short‑like Integer within range
        Arguments.of(32767, '\u7FFF'), // BigInteger
        Arguments.of(new BigInteger("66"), 'B'), // BigDecimal (whole number)
        Arguments.of(new BigDecimal("67"), 'C'), // Whitespace string
        Arguments.of(" ", ' '), // Newline string
        Arguments.of("\n", '\n'));
    }

    static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// Multi‑character string (ambiguous)
        Arguments.of("ab"), // Negative integer
        Arguments.of(-1), // Integer > 65535
        Arguments.of(70000), // Long far beyond char range
        Arguments.of(1234567890123456789L), // Date representation (unsupported)
        Arguments.of(java.util.Date.from(java.time.Instant.parse("2023-01-01T00:00:00Z"))), // Calendar instance (unsupported)
        Arguments.of(java.util.Calendar.getInstance()));
    }

    @Test
    void convertNullReturnsNull() {
        assertNull(Converter.convertToCharacter(null), "Converting a null reference should yield null");
    }

    @Test
    void convertCharacterReturnsSameInstance() {
        Character input = 'Z';
        Character result = Converter.convertToCharacter(input);
        assertEquals(input, result, "A Character should be returned unchanged");
    }

    @Test
    void convertSingleCharStringReturnsCharacter() {
        assertEquals('x', Converter.convertToCharacter("x"));
    }

    @Test
    void convertMultiCharStringReturnsFirstCharacter() {
        // given
        String input = "abc";
        // when
        Character result = Converter.convertToCharacter(input);
        // then
        assertEquals('a', result, "When converting a String with more than one character, the first character should be used");
    }

    @Test
    void convertIntegerRepresentingUnicodeCodePoint() {
        assertEquals('A', Converter.convertToCharacter(65));
    }

    @Test
    void convertLongRepresentingUnicodeCodePoint() {
        assertEquals('B', Converter.convertToCharacter(66L));
    }

    @Test
    void convertBooleanIsNotSupportedAndReturnsNull() {
        // given
        Boolean input = Boolean.TRUE;
        // when
        Character result = Converter.convertToCharacter(input);
        // then
        // The library does not define a conversion from Boolean to Character,
        // so the expected result is null rather than an exception.
        assertNull(result);
    }

    @Test
    void convertByteArrayIsNotSupportedAndReturnsNull() {
        // given
        byte[] input = new byte[] { 67 };
        // when
        Character result = Converter.convertToCharacter(input);
        // then
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] convertToCharacter({0}) ⇒ ''{1}''")
    @MethodSource("validConversionProvider")
    void convertValidInputs(Object input, Character expected) {
        Character result = Converter.convertToCharacter(input);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] convertToCharacter({0}) ⇒ throws IllegalArgumentException")
    @MethodSource("invalidConversionProvider")
    void convertInvalidInputsThrows(Object input) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToCharacter(input), "Expected IllegalArgumentException for input: " + input);
    }

    @Test
    void convertNullExplicitlyReturnsNull() {
        assertNull(Converter.convertToCharacter(null), "Null source should result in a null return value");
    }

    @Test
    void convertMultiCharStringThrows() {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToCharacter("abc"), "Multi‑character strings should cause an IllegalArgumentException");
    }

    @Test
    void convertBooleanIsSupported() {
        // According to the current Converter implementation, true → '\u0001' and false → '\u0000'
        assertEquals('\u0001', Converter.convertToCharacter(Boolean.TRUE));
        assertEquals('\u0000', Converter.convertToCharacter(Boolean.FALSE));
    }

    @Test
    void convertByteArrayThrows() {
        byte[] input = new byte[] { 67 };
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToCharacter(input), "Byte arrays are not supported for Character conversion");
    }
}
