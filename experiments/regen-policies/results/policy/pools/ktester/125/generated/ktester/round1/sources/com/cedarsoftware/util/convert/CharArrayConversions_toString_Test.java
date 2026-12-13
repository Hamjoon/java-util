package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toString_Test {

    @Mock
    private Converter // not used by the method under test
    mockConverter;

    /* --------------------------------------------------------------
     *  Parameterized tests for all *valid* conversion scenarios.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> validCharArrayProvider() {
        return Stream.of(// Typical non‑empty array
        Arguments.of(new char[] { 'h', 'e', 'l', 'l', 'o' }, "hello", null, "Converts a typical non‑empty char array to the expected String."), // Empty array
        Arguments.of(new char[] {}, "", null, "Converts an empty char array; result should be an empty String."), // Special Unicode characters (null char, max char, newline)
        Arguments.of(new char[] { '\u0000', '\uFFFF', '\n' }, "\u0000\uffff\n", null, "Handles special Unicode characters, including null character, max char value and newline."), // Large array (1000 zero chars)
        Arguments.of(createCharArray(1000, '\u0000'), generateString(1000, '\u0000'), null, "Processes a large char array (1000 elements) to verify performance and correctness."), // Single character
        Arguments.of(new char[] { 'Z' }, "Z", null, "Converts a char array containing a single element to the corresponding one‑character String."), // Surrogate pair (emoji 😀)
        Arguments.of(new char[] { '\uD83D', '\uDE00' }, "\uD83D\uDE00", null, "Ensures that a char array representing a Unicode surrogate pair (emoji) is correctly turned into the corresponding String."), // Control characters (CR, LF, TAB)
        Arguments.of(new char[] { '\r', '\n', '\t' }, "\r\n\t", null, "Verifies that carriage‑return, line‑feed and tab characters are preserved exactly in the resulting String."), // Non‑null Converter (should be ignored)
        Arguments.of(new char[] { 'a', 'b' }, "ab", mock(Converter.class), "The method does not use the Converter argument; passing a non‑null Converter should still produce the correct String."));
    }

    /**
     * Creates a {@code char[]} of the given length, filled with the supplied character.
     */
    private static char[] createCharArray(int length, char fill) {
        char[] arr = new char[length];
        for (int i = 0; i < length; i++) {
            arr[i] = fill;
        }
        return arr;
    }

    /**
     * Generates a {@code String} of the given length, consisting solely of the supplied character.
     */
    private static String generateString(int length, char ch) {
        char[] arr = new char[length];
        for (int i = 0; i < length; i++) {
            arr[i] = ch;
        }
        return new String(arr);
    }

    @Test
    void toString_convertsCharArrayToString() {
        // GIVEN
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        // WHEN
        String result = CharArrayConversions.toString(source, mockConverter);
        // THEN
        assertEquals("Java", result);
        // Verify that the converter was never touched.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_emptyCharArrayReturnsEmptyString() {
        // GIVEN
        char[] source = new char[0];
        // WHEN
        String result = CharArrayConversions.toString(source, mockConverter);
        // THEN
        assertEquals("", result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_nullInputThrowsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toString(source, mockConverter));
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("validCharArrayProvider")
    void toString_validConversions(char[] source, String expected, Converter converter, String _description) {
        // GIVEN
        Converter usedConverter = (converter != null) ? converter : mockConverter;
        // WHEN
        String result = CharArrayConversions.toString(source, usedConverter);
        // THEN
        assertEquals(expected, result, "String result does not match expected value.");
        // The method must never interact with the converter, even when it is non‑null.
        verifyNoInteractions(usedConverter);
    }

    /* --------------------------------------------------------------
     *  Tests for invalid / edge inputs that should raise exceptions.
     * -------------------------------------------------------------- */
    @Test
    void toString_nullFromThrowsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toString(source, mockConverter), "Passing a null reference for 'from' should result in a NullPointerException.");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_nonCharArrayThrowsClassCastException_string() {
        // GIVEN
        Object source = "not a char array";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toString(source, mockConverter), "Providing a String (not a char[]) should trigger a ClassCastException.");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_nonCharArrayThrowsClassCastException_characterObject() {
        // GIVEN
        Object source = Character.valueOf('a');
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toString(source, mockConverter), "Providing a Character object (not a char[]) should trigger a ClassCastException.");
        verifyNoInteractions(mockConverter);
    }

    /* --------------------------------------------------------------
     *  Immutability test – the returned String must not reflect later
     *  modifications of the original char array.
     * -------------------------------------------------------------- */
    @Test
    void toString_immutabilityAfterSourceModification() {
        // GIVEN
        char[] source = new char[] { 'x', 'y', 'z' };
        String before = CharArrayConversions.toString(source, mockConverter);
        assertEquals("xyz", before, "Pre‑condition failed: initial conversion incorrect.");
        // WHEN – mutate the original array
        source[0] = 'a';
        source[1] = 'b';
        source[2] = 'c';
        // THEN – the previously obtained String must stay unchanged
        assertEquals("xyz", before, "Returned String should be immutable and not reflect source modifications.");
        verifyNoInteractions(mockConverter);
    }
}
