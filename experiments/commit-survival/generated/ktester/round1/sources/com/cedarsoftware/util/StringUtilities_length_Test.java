package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.CharBuffer;
import java.util.stream.Stream;

class StringUtilities_length_Test {

    /**
     * Provides normal test data (input CharSequence, expected int result).
     */
    static Stream<Arguments> lengthNormalProvider() {
        // Custom CharSequence returning a fixed length of 42
        CharSequence cs42 = new CharSequence() {

            @Override
            public int length() {
                return 42;
            }

            @Override
            public char charAt(int i) {
                return 'x';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "custom42";
            }
        };
        // Custom CharSequence returning Integer.MAX_VALUE
        CharSequence csMax = new CharSequence() {

            @Override
            public int length() {
                return Integer.MAX_VALUE;
            }

            @Override
            public char charAt(int i) {
                return 'x';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "max";
            }
        };
        // Custom CharSequence returning a negative length
        CharSequence csNeg = new CharSequence() {

            @Override
            public int length() {
                return -7;
            }

            @Override
            public char charAt(int i) {
                return 'y';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "negative";
            }
        };
        return Stream.of(// branch‑coverage cases (some already covered explicitly)
        Arguments.of((CharSequence) null, 0), Arguments.of("", 0), Arguments.of("hello", 5), Arguments.of(new StringBuilder("abcde"), 5), // additional cases
        Arguments.of(new StringBuffer("test"), 4), Arguments.of(CharBuffer.wrap(new char[] { 'a', 'b', 'c', 'd' }), 4), Arguments.of(cs42, 42), Arguments.of(csMax, Integer.MAX_VALUE), Arguments.of(csNeg, -7));
    }

    /**
     * Provides inputs that are expected to throw a specific exception when length() is invoked.
     */
    static Stream<Arguments> lengthExceptionProvider() {
        CharSequence illegalState = new CharSequence() {

            @Override
            public int length() {
                throw new IllegalStateException("boom");
            }

            @Override
            public char charAt(int i) {
                return 'z';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "exception";
            }
        };
        CharSequence nullPointer = new CharSequence() {

            @Override
            public int length() {
                throw new NullPointerException("null pointer");
            }

            @Override
            public char charAt(int i) {
                return 'x';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "npException";
            }
        };
        CharSequence unsupported = new CharSequence() {

            @Override
            public int length() {
                throw new UnsupportedOperationException("unsupported");
            }

            @Override
            public char charAt(int i) {
                return 'y';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "uoException";
            }
        };
        CharSequence runtime = new CharSequence() {

            @Override
            public int length() {
                throw new RuntimeException("runtime");
            }

            @Override
            public char charAt(int i) {
                return 'z';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "runtimeException";
            }
        };
        CharSequence assertionError = new CharSequence() {

            @Override
            public int length() {
                throw new AssertionError("assertion error");
            }

            @Override
            public char charAt(int i) {
                return 'a';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return this;
            }

            @Override
            public String toString() {
                return "assertError";
            }
        };
        return Stream.of(Arguments.of(illegalState, IllegalStateException.class), Arguments.of(nullPointer, NullPointerException.class), Arguments.of(unsupported, UnsupportedOperationException.class), Arguments.of(runtime, RuntimeException.class), Arguments.of(assertionError, AssertionError.class));
    }

    @Test
    @DisplayName("length(null) should return 0")
    void length_null_returnsZero() {
        assertEquals(0, StringUtilities.length(null), "Calling length with null should return 0");
    }

    @Test
    @DisplayName("length(empty String) should return 0")
    void length_emptyString_returnsZero() {
        assertEquals(0, StringUtilities.length(""), "Empty string should have length 0");
    }

    @Test
    @DisplayName("length(non‑empty String) should return correct length")
    void length_nonEmptyString_returnsCorrectLength() {
        String sample = "Hello, World!";
        assertEquals(sample.length(), StringUtilities.length(sample), "Length should match the underlying String length");
    }

    @Test
    @DisplayName("length(StringBuilder) should return correct length")
    void length_stringBuilder_returnsCorrectLength() {
        StringBuilder sb = new StringBuilder("StringBuilder content");
        assertEquals(sb.length(), StringUtilities.length(sb), "Length should match the underlying StringBuilder length");
    }

    @Test
    @DisplayName("length(custom CharSequence) should return correct length")
    void length_customCharSequence_returnsCorrectLength() {
        CharSequence custom = new CharSequence() {

            private final String data = "custom";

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
        assertEquals(custom.length(), StringUtilities.length(custom), "Length should match the custom CharSequence implementation");
    }

    /**
     * Normal (non‑exceptional) inputs – the method should simply return the value
     * produced by {@link CharSequence#length()} or {@code 0} for {@code null}.
     */
    @ParameterizedTest(name = "[{index}] length({0}) → {1}")
    @MethodSource("lengthNormalProvider")
    void length_normalCases_returnsExpected(CharSequence cs, int expected) {
        assertEquals(expected, StringUtilities.length(cs), () -> "Unexpected length for CharSequence: " + cs);
    }

    /**
     * Inputs whose {@code length()} method throws – the exception must propagate
     * unchanged from {@link StringUtilities#length(CharSequence)}.
     */
    @ParameterizedTest(name = "[{index}] length({0}) throws {1}")
    @MethodSource("lengthExceptionProvider")
    void length_exceptionPropagation_throwsExpected(CharSequence cs, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> StringUtilities.length(cs), () -> "Expected exception " + expectedException.getSimpleName() + " was not thrown");
    }
}
