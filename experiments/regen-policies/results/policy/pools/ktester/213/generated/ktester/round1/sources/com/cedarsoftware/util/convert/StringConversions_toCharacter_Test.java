package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class StringConversions_toCharacter_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // No real Converter instance is needed – the method under test ignores this argument.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> successfulProvider() {
        return Stream.of(// Empty string → null character
        Arguments.of("Empty String returns '\\u0000'", "", '\u0000'), // Single‑character strings
        Arguments.of("Single character 'x' returns 'x'", "x", 'x'), Arguments.of("Single newline character returns '\\n'", "\n", '\n'), // All‑digits strings – successful numeric parse
        Arguments.of("Digits \"65\" → 'A'", "65", 'A'), Arguments.of("Digits with surrounding whitespace \"  97  \" → 'a'", "  97  ", 'a'), // Leading zeros are ignored by the numeric parser
        Arguments.of("Leading zeros \"00065\" → 'A'", "00065", 'A'), // Edge of char range
        Arguments.of("Maximum char value \"65535\" → '\\uFFFF'", "65535", '\uFFFF'), Arguments.of("Out‑of‑range numeric \"65536\" → '\\u0000' (truncation)", "65536", '\u0000'), // Valid Unicode escape sequences
        Arguments.of("Unicode escape \"\\\\u0042\" → 'B'", "\\u0042", 'B'), Arguments.of("Unicode escape \"\\\\u03A9\" → 'Ω'", "\\u03A9", 'Ω'), Arguments.of("Unicode escape with lowercase hex \"\\\\u00e9\" → 'é'", "\\u00e9", 'é'), // Direct Unicode character (single‑char string)
        Arguments.of("Single Unicode character \"Ω\" returns 'Ω'", "Ω", 'Ω'));
    }

    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(// Non‑numeric, multi‑character strings
        Arguments.of("Non‑numeric string \"12AB\" throws IllegalArgumentException", "12AB"), // Numeric string that overflows Integer
        Arguments.of("Overflow numeric string throws IllegalArgumentException", "999999999999999999999999"), // Digits‑only check fails because of a non‑digit character
        Arguments.of("String with embedded letters \"12a34\" throws IllegalArgumentException", "12a34"), // Unicode escape related failures
        Arguments.of("Malformed Unicode escape \"\\\\uXYZ\" throws IllegalArgumentException", "\\uXYZ"), Arguments.of("String not a Unicode escape \"notAUnicode\" throws IllegalArgumentException", "notAUnicode"), Arguments.of("Unicode escape with insufficient digits \"\\\\u123\" throws IllegalArgumentException", "\\u123"), Arguments.of("Unicode escape with no digits \"\\\\u\" throws IllegalArgumentException", "\\u"), Arguments.of("Unicode escape with too many digits \"\\\\u12345\" throws IllegalArgumentException", "\\u12345"), Arguments.of("Unicode escape with leading whitespace \" \\u0042\" throws IllegalArgumentException", " \\u0042"), Arguments.of("Unicode escape followed by extra characters \"\\\\u0042extra\" throws IllegalArgumentException", "\\u0042extra"), Arguments.of("Unicode escape using lowercase hex but malformed \"\\\\u00g1\" throws IllegalArgumentException", "\\u00g1"), // Whitespace‑only string
        Arguments.of("Whitespace‑only string \"   \" throws IllegalArgumentException", "   "), // Signed digits – leading '+' or '-'
        Arguments.of("Signed digits string \"+65\" throws IllegalArgumentException", "+65"), Arguments.of("Signed digits string \"-65\" throws IllegalArgumentException", "-65"), // Numeric strings with surrounding whitespace (only one side)
        Arguments.of("Numeric string with leading whitespace \" 65\" throws IllegalArgumentException", " 65"), Arguments.of("Numeric string with trailing whitespace \"65 \" throws IllegalArgumentException", "65 "), // Decimal point in numeric string
        Arguments.of("Decimal digits string \"65.0\" throws IllegalArgumentException", "65.0"), // Surrogate pair representation (invalid for this method)
        Arguments.of("Surrogate pair string \"\\\\uD83D\\\\uDE00\" throws IllegalArgumentException", "\\uD83D\\uDE00"));
    }

    @Test
    void emptyStringReturnsZeroChar() {
        char result = StringConversions.toCharacter("", converter);
        assertEquals('\u0000', result, "Empty string should convert to the null character");
    }

    @Test
    void singleCharacterStringReturnsThatChar() {
        char result = StringConversions.toCharacter("Z", converter);
        assertEquals('Z', result, "Single‑character string should return the same character");
    }

    @Test
    void numericStringIsParsedToChar() {
        // "65" -> 'A'
        char result = StringConversions.toCharacter("65", converter);
        assertEquals('A', result, "Numeric string \"65\" should be parsed to character 'A'");
    }

    @Test
    void numericStringWithWhitespaceIsParsedToChar() {
        // "  66  " -> 'B'
        char result = StringConversions.toCharacter("  66  ", converter);
        assertEquals('B', result, "Numeric string with surrounding whitespace should be parsed correctly");
    }

    @Test
    void invalidNumericStringThrowsIllegalArgumentException() {
        // "12AB" is not a pure number and not a single character – should cause an exception.
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toCharacter("12AB", converter), "Non‑numeric, multi‑character strings should cause IllegalArgumentException");
    }

    @Test
    void unicodeEscapeStringIsConvertedToCorrespondingChar() {
        // The private parseUnicodeEscape handles strings like "\u0043" → 'C'.
        // Provide the escape sequence without the leading backslash escaped for Java string literals.
        char result = StringConversions.toCharacter("\\u0043", converter);
        assertEquals('C', result, "Unicode escape \"\\u0043\" should be converted to character 'C'");
    }

    /* --------------------------------------------------------------
     *  Successful conversions – the method returns a concrete char.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("successfulProvider")
    void testSuccessfulConversions(String description, String input, char expected) {
        // The converter argument is irrelevant for the current implementation,
        // therefore we pass {@code null} (as the JSON test cases do).
        char result = StringConversions.toCharacter(input, null);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  IllegalArgumentException cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("illegalArgumentProvider")
    void testIllegalArgumentExceptions(String description, String input) {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toCharacter(input, null), description);
    }

    /* --------------------------------------------------------------
     *  Specific exception types not covered by the generic provider.
     * -------------------------------------------------------------- */
    @Test
    void testNullInputThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toCharacter(null, null), "Passing null as the source object should throw NullPointerException");
    }

    @Test
    void testNonStringInputThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toCharacter(123, null), "Providing a non‑String object should throw ClassCastException");
    }
}
