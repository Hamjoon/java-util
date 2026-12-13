package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.swing.text.Segment;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_length_Test {

    private static Stream<Arguments> nonNullCharSequences() {
        return Stream.of(// Plain String
        Arguments.of("hello", 5), // Empty String
        Arguments.of("", 0), // StringBuilder (mutable CharSequence)
        Arguments.of(new StringBuilder("builder"), 7), // StringBuffer
        Arguments.of(new StringBuffer("buffered"), 8), // CharBuffer (direct CharSequence)
        Arguments.of(java.nio.CharBuffer.wrap("charbuf".toCharArray()), 7), // Segment (used elsewhere in the project)
        Arguments.of(new javax.swing.text.Segment("segment".toCharArray(), 0, 7), 7), // Custom CharSequence implementation
        Arguments.of(new CharSequence() {

            private final String inner = "custom";

            @Override
            public int length() {
                return inner.length();
            }

            @Override
            public char charAt(int index) {
                return inner.charAt(index);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return inner.subSequence(start, end);
            }

            @Override
            public String toString() {
                return inner;
            }
        }, 6));
    }

    /**
     * Normal (non‑exceptional) {@link CharSequence} values together with the
     * expected length returned by {@link StringUtilities#length(CharSequence)}.
     */
    private static Stream<Arguments> normalCharSequences() {
        return Stream.of(// Plain String
        Arguments.of("hello", 5), // Empty String
        Arguments.of("", 0), // StringBuilder (mutable CharSequence)
        Arguments.of(new StringBuilder("builder"), 7), // StringBuffer
        Arguments.of(new StringBuffer("buffered"), 8), // CharBuffer (direct CharSequence)
        Arguments.of(CharBuffer.wrap("charbuf".toCharArray()), 7), // Segment (Swing text component)
        Arguments.of(new Segment("segment".toCharArray(), 0, 7), 7), // Custom CharSequence returning length 3
        Arguments.of(new CharSequence() {

            private final String inner = "xyz";

            @Override
            public int length() {
                return 3;
            }

            @Override
            public char charAt(int index) {
                return inner.charAt(index);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return inner.subSequence(start, end);
            }

            @Override
            public String toString() {
                return inner;
            }
        }, 3), // Custom CharSequence returning Integer.MAX_VALUE
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return Integer.MAX_VALUE;
            }

            @Override
            public char charAt(int index) {
                return '\0';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "";
            }
        }, Integer.MAX_VALUE), // Emoji (surrogate pair) – length is 2 UTF‑16 code units
        Arguments.of("😀", 2), // Custom CharSequence returning a negative length
        Arguments.of(new CharSequence() {

            @Override
            public int length() {
                return -5;
            }

            @Override
            public char charAt(int index) {
                return 'a';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "neg";
            }
        }, -5));
    }

    /**
     * {@link CharSequence} implementations that throw an exception from {@code length()}.
     * The test verifies that the exception is propagated unchanged.
     */
    private static Stream<Arguments> exceptionCharSequences() {
        return Stream.of(Arguments.of(new CharSequence() {

            @Override
            public int length() {
                throw new IllegalStateException("len error");
            }

            @Override
            public char charAt(int index) {
                return 'a';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "ex";
            }
        }, IllegalStateException.class), Arguments.of(new CharSequence() {

            @Override
            public int length() {
                throw new UnsupportedOperationException("unsupported length");
            }

            @Override
            public char charAt(int index) {
                return 'x';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "unsupported";
            }
        }, UnsupportedOperationException.class), Arguments.of(new CharSequence() {

            @Override
            public int length() {
                throw new RuntimeException("runtime failure");
            }

            @Override
            public char charAt(int index) {
                return 'y';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "runtime";
            }
        }, RuntimeException.class), Arguments.of(new CharSequence() {

            @Override
            public int length() {
                throw new NullPointerException("null in length");
            }

            @Override
            public char charAt(int index) {
                return 'z';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "nullptr";
            }
        }, NullPointerException.class), Arguments.of(new CharSequence() {

            @Override
            public int length() {
                throw new AssertionError("assertion error");
            }

            @Override
            public char charAt(int index) {
                return 'a';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "error";
            }
        }, AssertionError.class));
    }

    @Test
    void length_nullCharSequence_returnsZero() {
        assertEquals(0, StringUtilities.length(null), "length(null) should return 0");
    }

    @ParameterizedTest
    @MethodSource("nonNullCharSequences")
    void length_nonNullCharSequence_returnsActualLength(CharSequence cs, int expected) {
        assertEquals(expected, StringUtilities.length(cs), () -> "Unexpected length for CharSequence: " + cs);
    }

    @ParameterizedTest(name = "length throws {1} for {0}")
    @MethodSource("exceptionCharSequences")
    void length_charSequenceThrowsException_propagates(CharSequence cs, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> StringUtilities.length(cs), () -> "Expected " + expectedException.getSimpleName() + " to be propagated");
    }
}
