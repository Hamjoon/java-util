package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.junit.jupiter.MockitoExtension.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_isEmpty_Test {

    private static Stream<Arguments> stringsWithAllWhitespace() {
        return Stream.of(Arguments.of(" "), Arguments.of("\t"), Arguments.of("\n"), Arguments.of("\r\n"), Arguments.of(" \t \n "), // EM SPACE
        Arguments.of("\u2003"), // IDEOGRAPHIC SPACE
        Arguments.of("\u3000"));
    }

    private static Stream<Arguments> stringsWithContentOtherThanWhitespace() {
        return Stream.of(Arguments.of("a"), Arguments.of(" a"), Arguments.of("a "), Arguments.of(" a "), Arguments.of("foo"), Arguments.of("\tfoo"), Arguments.of("foo\n"), Arguments.of("foo bar"), Arguments.of("0"), Arguments.of("null"));
    }

    /**
     * CharSequence implementations that contain only whitespace characters.
     */
    private static Stream<Arguments> charSequencesWithOnlyWhitespace() {
        return Stream.of(// StringBuilder with spaces
        Arguments.of(new StringBuilder("   ")), // StringBuffer with tabs and newlines
        Arguments.of(new StringBuffer("\t\n\r")), // Custom CharSequence that returns a single tab
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return 1;
            }

            @Override
            public char charAt(int i) {
                return '\t';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "\t";
            }
        }), // Unicode whitespace only
        // EM SPACE + NO‑BREAK SPACE
        Arguments.of("\u2003\u00A0"));
    }

    /**
     * CharSequence implementations that contain at least one non‑whitespace character.
     */
    private static Stream<Arguments> charSequencesWithContent() {
        return Stream.of(Arguments.of(new StringBuilder(" a ")), Arguments.of(new StringBuffer("text")), Arguments.of("  a  "), Arguments.of("\tX\n"), Arguments.of("\u2003test\u00A0"));
    }

    /**
     * Edge‑case custom CharSequence implementations (zero length, all whitespace, mixed).
     */
    private static Stream<Arguments> customCharSequencesEdgeCases() {
        return Stream.of(// Length 0, toString empty
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return 0;
            }

            @Override
            public char charAt(int i) {
                throw new IndexOutOfBoundsException();
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "";
            }
        }, true), // Mixed whitespace + non‑whitespace
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return 2;
            }

            @Override
            public char charAt(int i) {
                return i == 0 ? '\n' : 'a';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "\na";
            }
        }, false), // All FOUR‑PER‑EM SPACE (Unicode whitespace)
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return 3;
            }

            @Override
            public char charAt(int i) {
                return '\u2005';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "\u2005\u2005\u2005";
            }
        }, true));
    }

    /**
     * CharSequence implementations that deliberately throw exceptions.
     */
    private static Stream<Arguments> exceptionThrowingCharSequences() {
        return Stream.of(// length() throws IllegalStateException
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                throw new IllegalStateException("length failure");
            }

            @Override
            public char charAt(int i) {
                return ' ';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "";
            }
        }, IllegalStateException.class), // charAt() throws IndexOutOfBoundsException
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return 2;
            }

            @Override
            public char charAt(int i) {
                throw new IndexOutOfBoundsException("charAt failure");
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "";
            }
        }, IndexOutOfBoundsException.class), // charAt() throws NullPointerException
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return 1;
            }

            @Override
            public char charAt(int i) {
                throw new NullPointerException("charAt NPE");
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "";
            }
        }, NullPointerException.class), // charAt() throws UnsupportedOperationException
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return 3;
            }

            @Override
            public char charAt(int i) {
                throw new UnsupportedOperationException("charAt unsupported");
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "";
            }
        }, UnsupportedOperationException.class));
    }

    @ParameterizedTest
    @MethodSource("stringsWithAllWhitespace")
    void testIsEmpty_whenStringHasOnlyWhitespace_returnsTrue(String s) {
        assertTrue(StringUtilities.isEmpty(s), () -> "Expected isEmpty to return true for whitespace‑only string: [" + s + "]");
    }

    @ParameterizedTest
    @MethodSource("stringsWithContentOtherThanWhitespace")
    void testIsEmpty_whenStringHasContent_returnsFalse(String s) {
        assertFalse(StringUtilities.isEmpty(s), () -> "Expected isEmpty to return false for non‑whitespace string: [" + s + "]");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testIsEmpty_whenNullOrEmpty_returnsTrue(String s) {
        assertTrue(StringUtilities.isEmpty(s), () -> "Expected isEmpty to return true for null or empty string: [" + s + "]");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest
    @MethodSource("charSequencesWithOnlyWhitespace")
    void testIsEmpty_withWhitespaceOnlyCharSequence_returnsTrue(CharSequence cs) {
        assertTrue(StringUtilities.isEmpty(cs), () -> "Expected isEmpty to return true for whitespace‑only CharSequence: [" + cs + "]");
    }

    @ParameterizedTest
    @MethodSource("charSequencesWithContent")
    void testIsEmpty_withContentCharSequence_returnsFalse(CharSequence cs) {
        assertFalse(StringUtilities.isEmpty(cs), () -> "Expected isEmpty to return false for CharSequence containing non‑whitespace: [" + cs + "]");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest
    @MethodSource("customCharSequencesEdgeCases")
    void testIsEmpty_customCharSequence_edgeCases(CharSequence cs, boolean expected) {
        if (expected) {
            assertTrue(StringUtilities.isEmpty(cs), () -> "Expected isEmpty to return true for custom CharSequence: [" + cs + "]");
        } else {
            assertFalse(StringUtilities.isEmpty(cs), () -> "Expected isEmpty to return false for custom CharSequence: [" + cs + "]");
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest
    @MethodSource("exceptionThrowingCharSequences")
    void testIsEmpty_exceptionPropagation(CharSequence cs, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> StringUtilities.isEmpty(cs), () -> "Expected isEmpty to propagate " + expectedException.getSimpleName());
    }

    // -----------------------------------------------------------------
    @Test
    void testIsEmpty_emptyStringBuilder_returnsTrue() {
        CharSequence emptyBuilder = new StringBuilder();
        assertTrue(StringUtilities.isEmpty(emptyBuilder), "Expected isEmpty to return true for an empty StringBuilder");
    }
}