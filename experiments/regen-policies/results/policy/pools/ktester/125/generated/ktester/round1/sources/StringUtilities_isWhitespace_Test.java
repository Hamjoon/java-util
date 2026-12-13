package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.*;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_isWhitespace_Test {

    /**
     * Minimal {@link CharSequence} that simply wraps a {@code String}.
     * Used to verify that {@code isWhitespace} works with any CharSequence.
     */
    private static final class SimpleCharSequence implements CharSequence {

        private final String data;

        SimpleCharSequence(String data) {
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
     * CharSequence whose {@code length()} throws an {@link IllegalArgumentException}.
     */
    private static final class FaultyCharSequenceLength implements CharSequence {

        @Override
        public int length() {
            throw new IllegalArgumentException("length() is faulty");
        }

        @Override
        public char charAt(int index) {
            // never called in this test
            return 'x';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }
    }

    /**
     * CharSequence that reports a length of 2 but throws {@link IndexOutOfBoundsException}
     * when {@code charAt(1)} is accessed.
     */
    private static final class FaultyCharSequenceCharAtIndexOutOfBounds implements CharSequence {

        @Override
        public int length() {
            return 2;
        }

        @Override
        public char charAt(int index) {
            if (index == 1) {
                throw new IndexOutOfBoundsException("charAt(1) is out of bounds");
            }
            return ' ';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }
    }

    /**
     * CharSequence whose {@code charAt(int)} always throws {@link UnsupportedOperationException}.
     */
    private static final class FaultyCharSequenceCharAtUnsupported implements CharSequence {

        @Override
        public int length() {
            return 5;
        }

        @Override
        public char charAt(int index) {
            throw new UnsupportedOperationException("charAt unsupported");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }
    }

    /**
     * CharSequence that throws a custom {@link IllegalStateException} during iteration.
     */
    private static final class FaultyCharSequenceCharAtIllegalState implements CharSequence {

        @Override
        public int length() {
            return 3;
        }

        @Override
        public char charAt(int index) {
            throw new IllegalStateException("illegal state during charAt");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }
    }

    private static Stream<String> stringsWithAllWhitespace() {
        return Stream.of(// single space
        " ", // tab
        "\t", // line feed
        "\n", // carriage return
        "\r", // form feed
        "\f", // mixture of whitespace characters
        " \t\n\r\f", // EM SPACE (Unicode whitespace)
        "\u2003", // IDEOGRAPHIC SPACE (Unicode whitespace)
        "\u3000");
    }

    private static Stream<String> stringsWithContentOtherThanWhitespace() {
        return Stream.of(// single non‑whitespace character
        "a", // leading whitespace but content present
        " a", // trailing whitespace but content present
        "a ", // both leading and trailing whitespace
        " a ", // internal whitespace with content
        "foo bar", // non‑breaking space + content (NBSP is NOT whitespace)
        "\u00A0a", // content + EM SPACE
        "a\u2003", // numeric character
        "0", // word characters
        "null", // word characters
        "true");
    }

    /**
     * Provides {@link CharSequence} instances that are either whitespace‑only
     * or contain at least one non‑whitespace character.
     */
    private static Stream<Arguments> charSequenceWhitespaceProvider() {
        return Stream.of(// StringBuilder cases – all whitespace → true
        Arguments.of(new StringBuilder("   \t\n"), true), Arguments.of(new StringBuilder("\u2000\u3000"), true), // StringBuilder with mixed content → false
        Arguments.of(new StringBuilder("a\u2000"), false), Arguments.of(new StringBuilder("\u2000a"), false), Arguments.of(new StringBuilder("\u2000a\u2000"), false), // Raw String literals (treated as CharSequence) – true
        // line‑ and paragraph‑separator
        Arguments.of("\u2028\u2029", true), // vertical tab + C0 control whitespace
        Arguments.of("\u000B\u001C\u001D\u001E\u001F", true), // Zero‑width characters – false (not recognised by Character.isWhitespace)
        // ZERO WIDTH SPACE
        Arguments.of("\u200B", false), // ZERO WIDTH NO‑BREAK SPACE
        Arguments.of("\uFEFF", false), // Custom CharSequence implementation – true
        Arguments.of(new SimpleCharSequence("\t \n"), true));
    }

    /**
     * Provides faulty {@link CharSequence} implementations that throw
     * exceptions from {@code length()} or {@code charAt(int)}.
     */
    private static Stream<Arguments> charSequenceExceptionProvider() {
        return Stream.of(Arguments.of(IllegalArgumentException.class, new FaultyCharSequenceLength()), Arguments.of(IndexOutOfBoundsException.class, new FaultyCharSequenceCharAtIndexOutOfBounds()), Arguments.of(UnsupportedOperationException.class, new FaultyCharSequenceCharAtUnsupported()), Arguments.of(IllegalStateException.class, new FaultyCharSequenceCharAtIllegalState()));
    }

    @ParameterizedTest
    @MethodSource("stringsWithAllWhitespace")
    void testIsWhitespace_whenStringHasOnlyWhitespace_returnsTrue(String s) {
        assertTrue(StringUtilities.isWhitespace(s));
    }

    @ParameterizedTest
    @MethodSource("stringsWithContentOtherThanWhitespace")
    void testIsWhitespace_whenStringHasContent_returnsFalse(String s) {
        assertFalse(StringUtilities.isWhitespace(s));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testIsWhitespace_whenNullOrEmpty_returnsTrue(String s) {
        assertTrue(StringUtilities.isWhitespace(s));
    }

    @ParameterizedTest(name = "[{index}] cs={0} → expected={1}")
    @MethodSource("charSequenceWhitespaceProvider")
    void testIsWhitespace_withVariousCharSequences_returnsExpected(CharSequence cs, boolean expected) {
        if (expected) {
            assertTrue(StringUtilities.isWhitespace(cs));
        } else {
            assertFalse(StringUtilities.isWhitespace(cs));
        }
    }

    @ParameterizedTest(name = "[{index}] cs={0} → throws {1}")
    @MethodSource("charSequenceExceptionProvider")
    void testIsWhitespace_whenCharSequenceThrowsException_propagates(Class<? extends Throwable> expectedException, CharSequence cs) {
        assertThrows(expectedException, () -> StringUtilities.isWhitespace(cs));
    }
}
