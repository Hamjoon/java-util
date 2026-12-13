package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class StringConversions_toCharacter_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; we create an anonymous concrete instance.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the Converter does not hold external resources.
        converter = null;
    }

    private static Stream<Arguments> provideValidConversions() {
        return Stream.of(// Unicode escape for 'B'
        Arguments.of("\\u0042", 'B'), // Numeric string that maps to 'a' (97)
        Arguments.of("97", 'a'));
    }

    private static Stream<Arguments> provideInvalidInputs() {
        return Stream.of(// Numeric string that exceeds int range -> IllegalArgumentException (wrapped)
        Arguments.of("9999999999", IllegalArgumentException.class), // Non‑digit string that is not a valid Unicode escape -> IllegalArgumentException
        Arguments.of("abc", IllegalArgumentException.class), // Malformed Unicode escape with non‑hex character
        Arguments.of("\\u00G1", IllegalArgumentException.class), // Unicode escape with insufficient hex digits
        Arguments.of("\\u123", IllegalArgumentException.class));
    }

    @Test
    void emptyStringReturnsNullChar() {
        char result = StringConversions.toCharacter("", converter);
        assertEquals('\u0000', result, "Empty string should be converted to the null character");
    }

    @Test
    void singleCharacterStringIsReturnedUnchanged() {
        char result = StringConversions.toCharacter("Z", converter);
        assertEquals('Z', result, "A single‑character string should be returned unchanged");
    }

    @Test
    void numericStringIsParsedAsUnicodeCodePoint() {
        // "65" -> 'A'
        char result = StringConversions.toCharacter("65", converter);
        assertEquals('A', result, "Numeric string \"65\" should be converted to the character 'A'");
    }

    @Test
    void numericStringWithWhitespaceIsTrimmedBeforeParsing() {
        // "  66  " -> 'B'
        char result = StringConversions.toCharacter("  66  ", converter);
        assertEquals('B', result, "Whitespace should be ignored when parsing a numeric string");
    }

    @Test
    void nonNumericStringThatIsNotSingleCharThrowsIllegalArgumentException() {
        // The implementation falls back to parseUnicodeEscape which throws
        // IllegalArgumentException for an invalid escape sequence.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toCharacter("xyz", converter));
        assertTrue(ex.getMessage().contains("Unable to parse"), "Exception message should indicate an inability to parse the value");
    }

    @Test
    void unicodeEscapeSequenceIsConvertedToCorrespondingChar() {
        // The private parseUnicodeEscape method recognises the pattern "\u005c\u0075XXXX"
        // (i.e., the literal string "\\uXXXX").
        // 0x0043 == 'C'
        char result = StringConversions.toCharacter("\\u0043", converter);
        assertEquals('C', result, "Unicode escape \"\\u0043\" should be converted to 'C'");
    }

    @Test
    void numericStringThatIsNotAValidIntegerThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toCharacter("12a3", converter));
        assertTrue(ex.getMessage().contains("Unable to parse"), "Exception should be thrown when the numeric string cannot be parsed as an integer");
    }

    /**
     * Parameterized test for additional successful conversions.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\" → ''{1}''")
    @MethodSource("provideValidConversions")
    void validConversions(String input, char expected) {
        char result = StringConversions.toCharacter(input, converter);
        assertEquals(expected, result, () -> "Input \"" + input + "\" should be converted to character '" + expected + "'");
    }

    /**
     * Parameterized test covering all inputs that must result in an exception.
     */
    @ParameterizedTest(name = "[{index}] Input \"{0}\" throws {1}")
    @MethodSource("provideInvalidInputs")
    void invalidInputsThrow(String input, Class<? extends Throwable> expectedException) {
        Throwable ex = assertThrows(expectedException, () -> StringConversions.toCharacter(input, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: \"" + input + "\"");
        // For IllegalArgumentException we verify that the message mentions inability to parse.
        if (expectedException == IllegalArgumentException.class) {
            assertTrue(ex.getMessage().contains("Unable to parse") || ex.getMessage().contains("parseUnicodeEscape"), "Exception message should indicate a parsing problem");
        }
    }

    @Test
    void nullFromArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toCharacter(null, converter), "Passing null as the 'from' argument should cause NullPointerException");
    }

    @Test
    void nonStringFromArgumentThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toCharacter(123, converter), "Providing a non‑String object should cause ClassCastException");
    }
}
