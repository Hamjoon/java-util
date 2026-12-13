package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toBoolean_Test {

    @Mock
    Converter // injected by MockitoExtension
    mockConverter;

    // -----------------------------------------------------------------
    private static Stream<Arguments> trueCases() {
        return Stream.of(arguments((char) 1, "Control character '\\u0001'"), arguments('t', "Lowercase 't'"), arguments('T', "Uppercase 'T'"), arguments('1', "Digit '1'"), arguments('y', "Lowercase 'y'"), arguments('Y', "Uppercase 'Y'")).map(// keep only the char
        arg -> arguments((char) arg.get()[0]));
    }

    private static Stream<Arguments> falseCases() {
        return Stream.of(arguments('f', "Lowercase 'f'"), arguments('F', "Uppercase 'F'"), arguments('0', "Digit '0'"), arguments('n', "Lowercase 'n'"), arguments('N', "Uppercase 'N'"), arguments('2', "Digit '2'"), arguments(' ', "Space character"), arguments('\0', "Null character '\\u0000'"), arguments('\uFFFF', "Maximum char value '\\uFFFF'"), arguments('z', "Arbitrary letter 'z'")).map(// keep only the char
        arg -> arguments((char) arg.get()[0]));
    }

    private static Stream<Arguments> invalidSourceCases() {
        return Stream.of(arguments(1, "Integer 1"), arguments(Boolean.TRUE, "Boolean true"), arguments(new Object(), "Plain Object"), arguments(Byte.valueOf((byte) 1), "Byte value 1"), arguments(Short.valueOf((short) 2), "Short value 2"), arguments(Long.valueOf(3L), "Long value 3L"), arguments(Float.valueOf(4.5f), "Float value 4.5f"), arguments(Double.valueOf(5.5), "Double value 5.5"), arguments("a", "String \"a\" (length 1)"));
    }

    /**
     * Returns a printable representation for a character, handling control
     * characters specially so that assertion messages stay readable.
     */
    private static String printableChar(char c) {
        switch(c) {
            case 1:
                return "\\u0001";
            case 0:
                return "\\u0000";
            case '\uFFFF':
                return "\\uFFFF";
            case ' ':
                return "' ' (space)";
            default:
                return Character.toString(c);
        }
    }

    // -----------------------------------------------------------------
    @Test
    void toBoolean_returnsTrue_forControlCharOne() {
        char input = (char) 1;
        assertTrue(CharacterConversions.toBoolean(input, mockConverter), "Control character '\\u0001' should be true");
    }

    @Test
    void toBoolean_returnsTrue_forLowercaseT() {
        assertTrue(CharacterConversions.toBoolean('t', mockConverter));
    }

    @Test
    void toBoolean_returnsTrue_forUppercaseT() {
        assertTrue(CharacterConversions.toBoolean('T', mockConverter));
    }

    @Test
    void toBoolean_returnsTrue_forDigitOne() {
        assertTrue(CharacterConversions.toBoolean('1', mockConverter));
    }

    @Test
    void toBoolean_returnsTrue_forLowercaseY() {
        assertTrue(CharacterConversions.toBoolean('y', mockConverter));
    }

    @Test
    void toBoolean_returnsTrue_forUppercaseY() {
        assertTrue(CharacterConversions.toBoolean('Y', mockConverter));
    }

    // -----------------------------------------------------------------
    @Test
    void toBoolean_returnsFalse_forLowercaseF() {
        assertFalse(CharacterConversions.toBoolean('f', mockConverter));
    }

    @Test
    void toBoolean_returnsFalse_forUppercaseF() {
        assertFalse(CharacterConversions.toBoolean('F', mockConverter));
    }

    @Test
    void toBoolean_returnsFalse_forDigitZero() {
        assertFalse(CharacterConversions.toBoolean('0', mockConverter));
    }

    @Test
    void toBoolean_returnsFalse_forLowercaseN() {
        assertFalse(CharacterConversions.toBoolean('n', mockConverter));
    }

    @Test
    void toBoolean_returnsFalse_forUppercaseN() {
        assertFalse(CharacterConversions.toBoolean('N', mockConverter));
    }

    @Test
    void toBoolean_returnsFalse_forArbitraryLetter() {
        assertFalse(CharacterConversions.toBoolean('a', mockConverter));
    }

    // -----------------------------------------------------------------
    @Test
    void toBoolean_doesNotInteractWithConverter() {
        // No interactions should occur; the mock remains untouched.
        CharacterConversions.toBoolean('t', mockConverter);
        verifyNoInteractions(mockConverter);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: ''{0}'' should be true")
    @MethodSource("trueCases")
    void toBoolean_returnsTrue_forTrueCharacters(char input) {
        assertTrue(CharacterConversions.toBoolean(input, mockConverter), () -> "Character '" + printableChar(input) + "' should be true");
        verifyNoInteractions(mockConverter);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: ''{0}'' should be false")
    @MethodSource("falseCases")
    void toBoolean_returnsFalse_forFalseCharacters(char input) {
        assertFalse(CharacterConversions.toBoolean(input, mockConverter), () -> "Character '" + printableChar(input) + "' should be false");
        verifyNoInteractions(mockConverter);
    }

    // -----------------------------------------------------------------
    @Test
    void toBoolean_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharacterConversions.toBoolean(null, mockConverter));
        verifyNoInteractions(mockConverter);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("invalidSourceCases")
    void toBoolean_invalidSource_throwsClassCastException(Object input, String description) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toBoolean(input, mockConverter), () -> "Expected ClassCastException for input: " + description);
        verifyNoInteractions(mockConverter);
    }
}
