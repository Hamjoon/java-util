package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;

@ExtendWith(MockitoExtension.class)
class StringUtilities_isEmpty_Test {

    /**
     * Simple {@link CharSequence} implementation that delegates to an internal
     * {@code String}. Used to verify that {@code isEmpty} works with arbitrary
     * {@code CharSequence} types.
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
     * {@link CharSequence} that throws a configured exception when a specific
     * method is invoked. This allows us to test exception propagation without
     * using a full mocking framework.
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
            // subSequence is not used by isEmpty, but implement it safely.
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
                // Fallback to a generic RuntimeException if instantiation fails.
                return new RuntimeException(e);
            }
        }
    }

    private static Stream<String> stringsWithAllWhitespace() {
        return Stream.of(" ", "\t", "\n", "\r\n", " \t \n ", // EM SPACE
        "\u2003", // IDEOGRAPHIC SPACE
        "\u3000", // NO‑BREAK SPACE
        "\u00A0", // FIGURE SPACE
        "\u2007", // NARROW NO‑BREAK SPACE
        "\u202F", // ZERO WIDTH NO‑BREAK SPACE
        "\uFEFF");
    }

    private static Stream<String> stringsWithContentOtherThanWhitespace() {
        return Stream.of("a", "0", "false", "null", "foo", " bar ", "x\t", "\nY", // whitespace + character
        " \u2003a", // character + whitespace
        "a\u2003 ", "a b", // includes no‑break space but also letters
        "a\u00A0b", // non‑ASCII characters
        "中文", // emoji
        "😀");
    }

    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(// StringBuilder
        Arguments.of(new StringBuilder("   "), true), Arguments.of(new StringBuilder("x"), false), // StringBuffer
        Arguments.of(new StringBuffer("   "), true), Arguments.of(new StringBuffer("x"), false), // CharBuffer (empty & whitespace)
        Arguments.of(CharBuffer.wrap(""), true), Arguments.of(CharBuffer.wrap(" \t\n"), true), Arguments.of(CharBuffer.wrap("a "), false), // Custom CharSequence (whitespace only)
        Arguments.of(new CustomCharSequence("   "), true), Arguments.of(new CustomCharSequence("a"), false), // SubSequence view of a whitespace‑only string
        Arguments.of("   ".subSequence(0, 3), true), // Unicode whitespace only
        Arguments.of("\u2003\u00A0", true), // Emoji (non‑whitespace)
        Arguments.of("😀", false));
    }

    private static Stream<Arguments> exceptionCharSequenceProvider() {
        // Using the custom ExceptionCharSequence implementation
        return Stream.of(// length() throws RuntimeException
        Arguments.of(new ExceptionCharSequence("any", "length", RuntimeException.class), RuntimeException.class), // charAt() throws RuntimeException
        Arguments.of(new ExceptionCharSequence("any", "charAt", RuntimeException.class), RuntimeException.class), // charAt() throws NullPointerException
        Arguments.of(new ExceptionCharSequence("any", "charAt", NullPointerException.class), NullPointerException.class));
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
