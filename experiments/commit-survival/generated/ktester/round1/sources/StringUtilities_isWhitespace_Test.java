package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class StringUtilities_isWhitespace_Test {

    /**
     * A CharSequence whose {@code charAt} method always throws a {@link RuntimeException}.
     */
    private static final class FaultyCharSequence implements CharSequence {

        private final String data;

        FaultyCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            throw new RuntimeException("Intentional failure in charAt");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * A CharSequence that reports a length larger than the actual data,
     * causing {@code charAt} to be invoked with an out‑of‑range index.
     */
    private static final class InconsistentCharSequence implements CharSequence {

        private final String data;

        InconsistentCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            // Report one extra character
            return data.length() + 1;
        }

        @Override
        public char charAt(int index) {
            // Let the underlying String throw IndexOutOfBoundsException for the bad index
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * A CharSequence whose {@code length} method throws an {@link IllegalStateException}.
     */
    private static final class LengthErrorCharSequence implements CharSequence {

        private final String data;

        LengthErrorCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            throw new IllegalStateException("Intentional failure in length()");
        }

        @Override
        public char charAt(int index) {
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * Converts the test data representation into a {@link CharSequence}.
     * The JSON test data may contain plain strings, {@code null},
     * or a map describing a custom {@link CharSequence} implementation.
     */
    private static CharSequence toCharSequence(Object input) {
        if (input == null) {
            return null;
        }
        if (input instanceof String) {
            return (String) input;
        }
        if (input instanceof StringBuilder) {
            return (StringBuilder) input;
        }
        // The JSON format uses a map with a "type" key for custom sequences.
        // In the test provider we construct those objects directly, so this
        // method will never be called for them. It exists for completeness.
        throw new IllegalArgumentException("Unsupported test input type: " + input);
    }

    /**
     * Supplies normal test cases (no exception expected).
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalCasesProvider() {
        return Stream.of(// Null input – should be treated as empty/whitespace
        org.junit.jupiter.params.provider.Arguments.of(null, true), // Empty string
        org.junit.jupiter.params.provider.Arguments.of("", true), // Single space
        org.junit.jupiter.params.provider.Arguments.of(" ", true), // Tab, space, newline, carriage‑return, form‑feed
        org.junit.jupiter.params.provider.Arguments.of("\t \n\r\f", true), // Unicode whitespace (EM SPACE, EN SPACE, FOUR‑PER‑EM SPACE)
        org.junit.jupiter.params.provider.Arguments.of("\u2003\u2002\u2005", true), // Non‑breaking space – NOT recognised by Character.isWhitespace
        org.junit.jupiter.params.provider.Arguments.of("\u00A0", false), // Single non‑whitespace character
        org.junit.jupiter.params.provider.Arguments.of("a", false), // Mixed whitespace and non‑whitespace
        org.junit.jupiter.params.provider.Arguments.of("  a  ", false), // StringBuilder containing only whitespace
        org.junit.jupiter.params.provider.Arguments.of(new StringBuilder(" \t\n"), true), // StringBuilder with mixed content
        org.junit.jupiter.params.provider.Arguments.of(new StringBuilder(" \tX"), false));
    }

    @Test
    void shouldReturnTrueForNull() {
        // given
        CharSequence cs = null;
        // when
        boolean result = StringUtilities.isWhitespace(cs);
        // then
        assertTrue(result, "null should be considered whitespace (empty)");
    }

    @Test
    void shouldReturnTrueForEmptyString() {
        // given
        CharSequence cs = "";
        // when
        boolean result = StringUtilities.isWhitespace(cs);
        // then
        assertTrue(result, "empty string should be considered whitespace");
    }

    @Test
    void shouldReturnTrueForStringContainingOnlyStandardWhitespace() {
        // given
        CharSequence cs = " \t\n\r\f";
        // when
        boolean result = StringUtilities.isWhitespace(cs);
        // then
        assertTrue(result, "string with only standard whitespace characters should be true");
    }

    @Test
    void shouldReturnTrueForStringContainingUnicodeWhitespace() {
        // given – EM SPACE (U+2003) and IDEOGRAPHIC SPACE (U+3000)
        CharSequence cs = "\u2003\u3000";
        // when
        boolean result = StringUtilities.isWhitespace(cs);
        // then
        assertTrue(result, "string with Unicode whitespace characters should be true");
    }

    @Test
    void shouldReturnFalseWhenNonWhitespaceCharacterIsPresent() {
        // given
        // leading space but contains 'a'
        CharSequence cs = " abc";
        // when
        boolean result = StringUtilities.isWhitespace(cs);
        // then
        assertFalse(result, "string containing any non‑whitespace character should be false");
    }

    @Test
    void shouldHandleStringBuilderAsCharSequence() {
        // given
        StringBuilder sb = new StringBuilder(" \t");
        // when
        boolean result = StringUtilities.isWhitespace(sb);
        // then
        assertTrue(result, "StringBuilder containing only whitespace should be true");
    }

    @Test
    void shouldReturnFalseForMixedWhitespaceAndNonWhitespaceInCharSequence() {
        // given
        CharSequence cs = new StringBuilder(" \tX\n");
        // when
        boolean result = StringUtilities.isWhitespace(cs);
        // then
        assertFalse(result, "mixed whitespace and non‑whitespace should be false");
    }

    /* ---------------------------------------------------------
     *  Parameterized tests for the normal (non‑exception) cases
     * --------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: isWhitespace({0}) → {1}")
    @MethodSource("normalCasesProvider")
    void shouldReturnExpectedResultForVariousInputs(Object input, boolean expected) {
        // given
        CharSequence cs = toCharSequence(input);
        // when
        boolean result = StringUtilities.isWhitespace(cs);
        // then
        assertEquals(expected, result, () -> "Unexpected result for input: " + (input == null ? "null" : input));
    }

    @Test
    void shouldPropagateRuntimeExceptionFromFaultyCharSequence() {
        // given
        CharSequence cs = new FaultyCharSequence("   ");
        // when / then
        assertThrows(RuntimeException.class, () -> StringUtilities.isWhitespace(cs), "Method should propagate RuntimeException thrown by charAt()");
    }

    @Test
    void shouldPropagateIndexOutOfBoundsExceptionFromInconsistentCharSequence() {
        // given
        CharSequence cs = new InconsistentCharSequence("   ");
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.isWhitespace(cs), "Method should propagate IndexOutOfBoundsException caused by mismatched length");
    }

    @Test
    void shouldPropagateIllegalStateExceptionFromLengthErrorCharSequence() {
        // given
        CharSequence cs = new LengthErrorCharSequence("   ");
        // when / then
        assertThrows(IllegalStateException.class, () -> StringUtilities.isWhitespace(cs), "Method should propagate IllegalStateException thrown by length()");
    }
}
