package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharacter_Test {

    @Mock
    private Converter // not used by toCharacter, but required by the signature
    converter;

    private static Stream<Arguments> successCases() {
        return Stream.of(// empty string → null character
        Arguments.of("", '\0', "Empty string should return the null character (char value 0)"), // single character string → same character
        Arguments.of("A", 'A', "Single‑character string should be returned unchanged"), // all‑digit string → parsed integer cast to char
        Arguments.of("65", 'A', "All‑digit string \"65\" should be parsed to character 'A'"), // numeric string with surrounding whitespace → trimmed then parsed
        Arguments.of(" 66 ", 'B', "Whitespace‑padded numeric string should be trimmed and parsed to 'B'"), // valid Unicode escape
        Arguments.of("\\u0043", 'C', "Unicode escape \"\\u0043\" should be converted to 'C'"), // maximum int value → low 16 bits become 0xFFFF
        Arguments.of("2147483647", '\uffff', "Maximum int value yields character '\\uffff'"), // zero numeric string
        Arguments.of("0", '\0', "String \"0\" should be parsed to the null character"), // Unicode escape with lower‑case hex digits
        Arguments.of("\\u00a9", '©', "Unicode escape \"\\u00a9\" should be converted to the © character"));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Number exceeds int range → NumberFormatException wrapped in IllegalArgumentException
        Arguments.of("9999999999", IllegalArgumentException.class, "Number exceeds int range; should wrap NumberFormatException"), // Non‑digit characters cause parseUnicodeEscape to fail
        Arguments.of("12a", IllegalArgumentException.class, "String contains non‑digit characters; should result in IllegalArgumentException"), // Unicode escape with extra trailing characters
        Arguments.of("\\u0041extra", IllegalArgumentException.class, "Extra characters after a valid Unicode escape should cause IllegalArgumentException"), // Unicode escape with extra leading characters
        Arguments.of("X\\u0041", IllegalArgumentException.class, "Extra characters before a valid Unicode escape should cause IllegalArgumentException"), // Unicode escape with fewer than four hex digits
        Arguments.of("\\u41", IllegalArgumentException.class, "Unicode escape with fewer than four hex digits is invalid"), // Unicode escape containing a non‑hex character
        Arguments.of("\\u00G1", IllegalArgumentException.class, "Unicode escape containing non‑hex character 'G' should cause IllegalArgumentException"), // Unicode escape with more than four hex digits
        Arguments.of("\\u12345", IllegalArgumentException.class, "Unicode escape containing more than four hex digits is invalid"), // Leading minus sign – not all‑digits, parseUnicodeEscape fails
        Arguments.of("-65", IllegalArgumentException.class, "Numeric string with leading minus sign should cause IllegalArgumentException"), // Leading plus sign – same reasoning as minus
        Arguments.of("+65", IllegalArgumentException.class, "Numeric string with leading plus sign should cause IllegalArgumentException"), // Multi‑character non‑digit string
        Arguments.of("AB", IllegalArgumentException.class, "Multi‑character non‑digit string should cause IllegalArgumentException"), // Whitespace‑only string (not empty, not all‑digits)
        Arguments.of("   ", IllegalArgumentException.class, "String consisting solely of whitespace should cause IllegalArgumentException"), // Valid Unicode escape surrounded by whitespace (parseUnicodeEscape does not trim)
        Arguments.of("  \\u0042  ", IllegalArgumentException.class, "Unicode escape surrounded by whitespace should cause IllegalArgumentException"), // Digits with surrounding whitespace – does not match all‑digits regex
        Arguments.of(" 123 ", IllegalArgumentException.class, "Digits with surrounding whitespace should cause IllegalArgumentException"), // Internal whitespace inside digits
        Arguments.of("12 34", IllegalArgumentException.class, "String with internal whitespace should cause IllegalArgumentException"), // Null source object
        Arguments.of(null, NullPointerException.class, "Null source object should result in NullPointerException"), // Non‑String input (e.g., Integer) – cast to String fails
        Arguments.of(123, ClassCastException.class, "Non‑String input should result in ClassCastException"));
    }

    @Test
    void emptyStringReturnsZeroChar() {
        char result = StringConversions.toCharacter("", converter);
        assertEquals('\0', result, "Empty string should be converted to the null character");
    }

    @Test
    void singleCharacterStringReturnsItself() {
        char result = StringConversions.toCharacter("Z", converter);
        assertEquals('Z', result, "Single‑character string should be returned unchanged");
    }

    @Test
    void numericStringIsParsedAsUnicodeCodePoint() {
        char result = StringConversions.toCharacter("65", converter);
        assertEquals('A', result, "String \"65\" should be parsed to character 'A'");
    }

    @Test
    void numericStringWithWhitespaceIsTrimmedAndParsed() {
        char result = StringConversions.toCharacter(" 66 ", converter);
        assertEquals('B', result, "Whitespace‑padded numeric string should be trimmed and parsed to 'B'");
    }

    @Test
    void unicodeEscapeStringIsConvertedCorrectly() {
        // The private parseUnicodeEscape handles strings like "\u0043"
        char result = StringConversions.toCharacter("\\u0043", converter);
        assertEquals('C', result, "Unicode escape \"\\u0043\" should be converted to 'C'");
    }

    @Test
    void invalidNumericStringThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toCharacter("9999999999", converter));
        assertTrue(ex.getMessage().contains("Unable to parse"), "Exception message should indicate inability to parse the value");
    }

    @Test
    void nonStringInputCausesClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toCharacter(123, converter), "Passing a non‑String should result in a ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successCases")
    void testToCharacterSuccess(String from, char expected, String description) {
        char result = StringConversions.toCharacter(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionCases")
    void testToCharacterExceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> StringConversions.toCharacter(from, converter), description);
    }

    @Test
    void invalidUnicodeEscapeThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toCharacter("\\u0041extra", converter));
        assertTrue(ex.getMessage().contains("Unable to parse") || ex.getMessage().contains("Unicode"), "Exception message should indicate inability to parse the Unicode escape");
    }
}
