package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_isEmpty_Test {

    /**
     * Simple {@link CharSequence} implementation that delegates to an internal {@code String}.
     */
    private static final class CustomCharSequence implements CharSequence {

        private final String data;

        CustomCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int i) {
            return data.charAt(i);
        }

        @Override
        public CharSequence subSequence(int s, int e) {
            return data.subSequence(s, e);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * {@link CharSequence} that throws a configured exception when a specific
     * method is invoked. Used to verify that {@code isEmpty} propagates exceptions.
     */
    private static final class ExceptionCharSequence implements CharSequence {

        private final String value;

        // "length" or "charAt"
        private final String methodToThrow;

        private final Class<? extends Throwable> exceptionClass;

        ExceptionCharSequence(String value, String methodToThrow, Class<? extends Throwable> exceptionClass) {
            this.value = value;
            this.methodToThrow = methodToThrow;
            this.exceptionClass = exceptionClass;
        }

        @Override
        public int length() {
            if ("length".equals(methodToThrow)) {
                throw instantiateException();
            }
            return value.length();
        }

        @Override
        public char charAt(int index) {
            if ("charAt".equals(methodToThrow)) {
                throw instantiateException();
            }
            return value.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return value.subSequence(start, end);
        }

        @Override
        public String toString() {
            return value;
        }

        private RuntimeException instantiateException() {
            try {
                return (RuntimeException) exceptionClass.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                return new RuntimeException(e);
            }
        }
    }

    private static Stream<String> stringsWithAllWhitespace() {
        return Stream.of(// ordinary space
        " ", // tab
        "\t", // line feed
        "\n", // CRLF
        "\r\n", // mixed whitespace
        " \t \n ", // EM SPACE
        "\u2003", // IDEOGRAPHIC SPACE
        "\u3000", // NO‑BREAK SPACE
        "\u00A0", // FIGURE SPACE
        "\u2007", // NARROW NO‑BREAK SPACE
        "\u202F", // ZERO‑WIDTH NO‑BREAK SPACE
        "\uFEFF");
    }

    private static Stream<String> stringsWithContentOtherThanWhitespace() {
        return Stream.of("a", "0", "false", "null", "foo", " bar ", "x\t", "\nY", " \u2003a", "a\u2003 ", "a b", "a\u00A0b", "中文", "😀");
    }

    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of(new StringBuilder("   "), true), Arguments.of(new StringBuilder("x"), false), Arguments.of(new StringBuffer("   "), true), Arguments.of(new StringBuffer("x"), false), Arguments.of(CharBuffer.wrap(""), true), Arguments.of(CharBuffer.wrap(" \t\n"), true), Arguments.of(CharBuffer.wrap("a "), false), Arguments.of(new CustomCharSequence("   "), true), Arguments.of(new CustomCharSequence("a"), false), Arguments.of("   ".subSequence(0, 3), true), Arguments.of("\u2007\u00A0", true), Arguments.of("😀", false));
    }

    private static Stream<Arguments> exceptionCharSequenceProvider() {
        return Stream.of(Arguments.of(new ExceptionCharSequence("any", "length", RuntimeException.class), RuntimeException.class), Arguments.of(new ExceptionCharSequence("any", "charAt", RuntimeException.class), RuntimeException.class), Arguments.of(new ExceptionCharSequence("any", "charAt", NullPointerException.class), NullPointerException.class));
    }

    /**
     * Checks if a {@link CharSequence} is {@code null}, empty (""), or consists
     * solely of whitespace characters.  Whitespace is defined as any character
     * for which {@link Character#isWhitespace(char)} or
     * {@link Character#isSpaceChar(char)} returns {@code true}, plus the
     * ZERO‑WIDTH NO‑BREAK SPACE (U+FEFF) which Java does not classify as
     * whitespace but is treated as such by this library.
     *
     * @param cs the {@link CharSequence} to test; may be {@code null}
     * @return {@code true} if {@code cs} is {@code null}, empty, or only whitespace
     */
//     public static boolean isEmpty(CharSequence cs) {
//         return isEmpty((CharSequence) s);
//     }

    /**
     * Overload that accepts a {@link String}.  Delegates to the {@code CharSequence}
     * version for consistency.
     *
     * @param s the {@link String} to test; may be {@code null}
     * @return {@code true} if {@code s} is {@code null}, empty, or only whitespace
     */
    public static boolean isEmpty(String s) {
        return isEmpty((CharSequence) s);
    }

    public static int length(CharSequence cs) {
        return cs == null ? 0 : cs.length();
    }

    public static String trimToEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testIsEmpty_whenNullOrEmpty_returnsTrue(String input) {
        assertTrue(StringUtilities.isEmpty(input), () -> "Expected isEmpty to return true for null or empty input, but got false for: " + input);
    }

    @ParameterizedTest
    @MethodSource("stringsWithAllWhitespace")
    void testIsEmpty_whenOnlyWhitespace_returnsTrue(String input) {
        assertTrue(StringUtilities.isEmpty(input), () -> "Expected isEmpty to return true for whitespace‑only input, but got false for: [" + input + "]");
    }

    @ParameterizedTest
    @MethodSource("stringsWithContentOtherThanWhitespace")
    void testIsEmpty_whenContainsNonWhitespace_returnsFalse(String input) {
        assertFalse(StringUtilities.isEmpty(input), () -> "Expected isEmpty to return false for input containing non‑whitespace characters, but got true for: [" + input + "]");
    }

    @ParameterizedTest
    @MethodSource("charSequenceProvider")
    void testIsEmpty_variousCharSequenceImplementations(CharSequence cs, boolean expected) {
        assertEquals(expected, StringUtilities.isEmpty(cs), () -> "isEmpty returned unexpected result for CharSequence [" + cs + "]");
    }

    @ParameterizedTest
    @MethodSource("exceptionCharSequenceProvider")
    void testIsEmpty_propagatesExceptions(CharSequence cs, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> StringUtilities.isEmpty(cs), () -> "Expected exception " + expectedException.getSimpleName() + " to be propagated");
    }
}