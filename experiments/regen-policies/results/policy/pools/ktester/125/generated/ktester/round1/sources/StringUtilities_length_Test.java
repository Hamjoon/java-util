package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.cedarsoftware.util.StringUtilities.length;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link StringUtilities#length(CharSequence)}.
 *
 * The method is null‑safe and simply returns {@code cs.length()} when {@code cs} is not {@code null}.
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_length_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialization required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void length_null_returnsZero() {
        assertEquals(0, length(null), "length(null) should return 0");
    }

    @Test
    void length_emptyString_returnsZero() {
        assertEquals(0, length(""), "length(\"\") should return 0");
    }

    @Test
    void length_nonEmptyString_returnsCorrectLength() {
        String s = "Hello, World!";
        assertEquals(s.length(), length(s), "length should match String.length()");
    }

    @Test
    void length_stringBuilder_returnsCorrectLength() {
        StringBuilder sb = new StringBuilder("StringBuilder");
        assertEquals(sb.length(), length(sb), "length should work with StringBuilder");
    }

    @Test
    void length_stringBuffer_returnsCorrectLength() {
        StringBuffer sb = new StringBuffer("StringBuffer");
        assertEquals(sb.length(), length(sb), "length should work with StringBuffer");
    }

    @Test
    void length_customCharSequence_returnsCorrectLength() {
        CharSequence cs = new CharSequence() {
            private final String data = "CustomSeq";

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
        assertEquals(cs.length(), length(cs), "length should work with any CharSequence implementation");
    }

    // -------------------------------------------------------------------------
    // Parameterized tests covering a range of CharSequence implementations and
    // edge cases (null, empty, whitespace, etc.).
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("provideCharSequences")
    void length_variousCharSequences_returnsExpected(CharSequence input, int expected) {
        assertEquals(expected, length(input));
    }

    private static Stream<Arguments> provideCharSequences() {
        return Stream.of(
                Arguments.of(null, 0),
                Arguments.of("", 0),
                Arguments.of(" ", 1),
                Arguments.of("abc", 3),
                Arguments.of(new StringBuilder("builder"), 7),
                Arguments.of(new StringBuffer("buffer"), 6),
                Arguments.of(new CharSequence() { // anonymous CharSequence of length 5
                    @Override public int length() { return 5; }
                    @Override public char charAt(int index) { return 'x'; }
                    @Override public CharSequence subSequence(int start, int end) { return this; }
                }, 5)
        );
    }
}