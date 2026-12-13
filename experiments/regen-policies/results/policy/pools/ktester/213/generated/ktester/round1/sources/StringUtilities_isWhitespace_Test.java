package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_isWhitespace_Test {

    /**
     * CharSequence whose {@code charAt} always throws a {@link RuntimeException}.
     */
    private static final class ExceptionThrowingCharSequence implements CharSequence {

        @Override
        public int length() {
            return 1;
        }

        @Override
        public char charAt(int index) {
            throw new RuntimeException("boom");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString() {
            return "X";
        }
    }

    /**
     * CharSequence whose {@code length} is larger than the actual data, causing {@code charAt} to throw {@link IndexOutOfBoundsException}.
     */
    private static final class InconsistentCharSequence implements CharSequence {

        private final String data = "ab";

        // lies about length
        @Override
        public int length() {
            return 5;
        }

        @Override
        public char charAt(int index) {
            if (index < 0 || index >= data.length()) {
                throw new IndexOutOfBoundsException("index " + index);
            }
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
     * CharSequence that does not support {@code charAt} and throws {@link UnsupportedOperationException}.
     */
    private static final class UnsupportedOperationCharSequence implements CharSequence {

        @Override
        public int length() {
            return 1;
        }

        @Override
        public char charAt(int index) {
            throw new UnsupportedOperationException("not supported");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString() {
            return "X";
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> stringsWithAllWhitespace() {
        return Stream.of(Arguments.of(" "), Arguments.of("\t"), Arguments.of("\n"), Arguments.of("\r\n"), Arguments.of(" \t \n "), // EM SPACE
        Arguments.of("\u2003"), // IDEOGRAPHIC SPACE
        Arguments.of("\u3000"));
    }

    private static Stream<Arguments> stringsWithContentOtherThanWhitespace() {
        return Stream.of(Arguments.of("a"), Arguments.of(" a"), Arguments.of("a "), Arguments.of("a b"), Arguments.of("foo"), Arguments.of("foo\n"), Arguments.of("\tbar"), Arguments.of("123"), Arguments.of("!@#"), // non‑ASCII characters
        Arguments.of("中文"));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> nullOrEmpty() {
        return Stream.of(Arguments.of((String) null), Arguments.of(""));
    }

    private static Stream<Arguments> onlyWhitespace() {
        return Stream.of(Arguments.of(" "), Arguments.of("\t"), Arguments.of("\n"), Arguments.of("\r\n"), Arguments.of(" \t \n "), // EM SPACE
        Arguments.of("\u2003"), // IDEOGRAPHIC SPACE
        Arguments.of("\u3000"), // NO‑BREAK SPACE
        Arguments.of("\u00A0"), // CR, LF, FF
        Arguments.of("\r\n\f"));
    }

    private static Stream<Arguments> containsNonWhitespace() {
        return Stream.of(Arguments.of("a"), Arguments.of(" a"), Arguments.of("a "), Arguments.of("a b"), Arguments.of("foo"), Arguments.of("foo\n"), Arguments.of("\tbar"), Arguments.of("123"), Arguments.of("!@#"), // non‑ASCII but not whitespace
        Arguments.of("中文"), // ZERO WIDTH SPACE – not recognised as whitespace
        Arguments.of("\u200B"), // NULL character – not whitespace
        Arguments.of("\u0000"), // trailing non‑whitespace
        Arguments.of(" \u2003X"), // leading non‑whitespace
        Arguments.of("X \t"), // middle non‑whitespace
        Arguments.of(" \tX"));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("stringsWithAllWhitespace")
    void testIsWhitespace_whenOnlyWhitespace_returnsTrue(String s) {
        assertTrue(StringUtilities.isWhitespace(s), () -> "Expected true for whitespace‑only string: [" + s + "]");
    }

    @ParameterizedTest
    @MethodSource("stringsWithContentOtherThanWhitespace")
    void testIsWhitespace_whenContainsNonWhitespace_returnsFalse(String s) {
        assertFalse(StringUtilities.isWhitespace(s), () -> "Expected false for string containing non‑whitespace: [" + s + "]");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testIsWhitespace_whenNullOrEmpty_returnsTrue(String s) {
        assertTrue(StringUtilities.isWhitespace(s), () -> "Expected true for null or empty input");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsWhitespace_withStringBuilderContainingOnlyWhitespace_returnsTrue() {
        CharSequence cs = new StringBuilder(" \t\n");
        assertTrue(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_withStringBuilderContainingNonWhitespace_returnsFalse() {
        CharSequence cs = new StringBuilder(" \tX\n");
        assertFalse(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_withCustomCharSequenceImplementation() {
        CharSequence cs = new CharSequence() {

            private final String data = " \r\n ";

            @Override
            public int length() {
                return data.length();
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
        };
        assertTrue(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_withCustomCharSequenceContainingNonWhitespace() {
        CharSequence cs = new CharSequence() {

            private final String data = " \rX\n ";

            @Override
            public int length() {
                return data.length();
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
        };
        assertFalse(StringUtilities.isWhitespace(cs));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("nullOrEmpty")
    void testIsWhitespace_nullOrEmpty_returnsTrue(String input) {
        assertTrue(StringUtilities.isWhitespace(input), () -> "Expected true for null or empty input, but got false for: " + input);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("onlyWhitespace")
    void testIsWhitespace_onlyWhitespace_returnsTrue(String input) {
        assertTrue(StringUtilities.isWhitespace(input), () -> "Expected true for whitespace‑only string: [" + input + "]");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("containsNonWhitespace")
    void testIsWhitespace_containsNonWhitespace_returnsFalse(String input) {
        assertFalse(StringUtilities.isWhitespace(input), () -> "Expected false for string containing non‑whitespace: [" + input + "]");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsWhitespace_withStringBuilderOnlyWhitespace_returnsTrue() {
        CharSequence cs = new StringBuilder(" \t\n");
        assertTrue(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_withEmptyStringBuilder_returnsTrue() {
        CharSequence cs = new StringBuilder();
        assertTrue(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_withCharBufferOnlyWhitespace_returnsTrue() {
        CharSequence cs = CharBuffer.wrap(" \t");
        assertTrue(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_withCharBufferContainingNonWhitespace_returnsFalse() {
        CharSequence cs = CharBuffer.wrap("test");
        assertFalse(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_withCustomCharSequenceOnlyWhitespace_returnsTrue() {
        CharSequence cs = new CharSequence() {

            private final String data = " \r\n ";

            @Override
            public int length() {
                return data.length();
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
        };
        assertTrue(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_withCustomCharSequenceContainingNonWhitespace_returnsFalse() {
        CharSequence cs = new CharSequence() {

            private final String data = " \rX\n ";

            @Override
            public int length() {
                return data.length();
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
        };
        assertFalse(StringUtilities.isWhitespace(cs));
    }

    @Test
    void testIsWhitespace_exceptionThrowingCharSequence_propagatesRuntimeException() {
        CharSequence cs = new ExceptionThrowingCharSequence();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.isWhitespace(cs), "Expected RuntimeException to be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void testIsWhitespace_inconsistentCharSequence_propagatesIndexOutOfBoundsException() {
        CharSequence cs = new InconsistentCharSequence();
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.isWhitespace(cs), "Expected IndexOutOfBoundsException to be propagated");
    }

    @Test
    void testIsWhitespace_unsupportedOperationCharSequence_propagatesUnsupportedOperationException() {
        CharSequence cs = new UnsupportedOperationCharSequence();
        assertThrows(UnsupportedOperationException.class, () -> StringUtilities.isWhitespace(cs), "Expected UnsupportedOperationException to be propagated");
    }
}