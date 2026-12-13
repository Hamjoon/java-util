package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// kept from the template, though not needed
@ExtendWith(MockitoExtension.class)
class StringUtilities_count_2_Test {

    /**
     * Simple {@link CharSequence} implementation that throws a {@link RuntimeException}
     * when {@link #toString()} is invoked. Used to verify that {@code count}
     * does not swallow such exceptions.
     */
    private static final class ExceptionThrowingCharSequence implements CharSequence {

        private final String delegate;

        ExceptionThrowingCharSequence(String delegate) {
            this.delegate = delegate;
        }

        @Override
        public int length() {
            return delegate.length();
        }

        @Override
        public char charAt(int index) {
            return delegate.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return delegate.subSequence(start, end);
        }

        @Override
        public String toString() {
            throw new RuntimeException("toString failure");
        }
    }

    private static Stream<Arguments> provideNormalCountingCases() {
        return Stream.of(// single occurrence
        Arguments.of("hello world", "world", 1), // multiple non‑overlapping occurrences
        Arguments.of("ababa", "ab", 2), // overlapping occurrences – indexOf is called with the next index,
        // therefore overlapping tokens are counted
        Arguments.of("aaaa", "aa", 3), // token longer than content
        Arguments.of("short", "much longer token", 0), // token not present
        Arguments.of("nothing to see here", "absent", 0), // content with Unicode characters (emoji surrogate pairs)
        Arguments.of("😀😀😀", "😀", 3), // mixed case – method is case‑sensitive
        Arguments.of("CaseSensitive CASESENSITIVE casesensitive", "CASE", 1), // token appears at the very end
        Arguments.of("endsWithTokenXYZ", "XYZ", 1), // token appears multiple times, separated by other chars
        Arguments.of("a1b2a1b2a1b2", "a1", 3), // token equals whole content
        Arguments.of("identical", "identical", 1), // repeated single‑char token
        Arguments.of("aaaaa", "a", 5), // token contains regex‑like characters – should be treated literally
        Arguments.of("a*b*a*b*", "*b*", 2), // whitespace token
        Arguments.of("a b a b", " ", 3), // token with surrounding whitespace (no match)
        Arguments.of("abc", " abc ", 0), // overlapping longer token (aba in abababa)
        Arguments.of("abababa", "aba", 3), // non‑String CharSequence arguments (StringBuilder)
        Arguments.of(new StringBuilder("testtest"), new StringBuilder("test"), 2), // mixed CharSequence types (StringBuilder content, String token)
        Arguments.of(new StringBuilder("aaaa"), "aa", 3));
    }

    /* -------------------------------------------------------------
       Null and empty handling
       ------------------------------------------------------------- */
    @Test
    void count_whenContentIsNull_returnsZero() {
        assertEquals(0, StringUtilities.count(null, "any"));
    }

    @Test
    void count_whenTokenIsNull_returnsZero() {
        assertEquals(0, StringUtilities.count("any content", null));
    }

    @Test
    void count_whenBothArgumentsAreNull_returnsZero() {
        assertEquals(0, StringUtilities.count(null, null));
    }

    @Test
    void count_whenContentIsEmpty_returnsZero() {
        assertEquals(0, StringUtilities.count("", "token"));
    }

    @Test
    void count_whenTokenIsEmpty_returnsZero() {
        assertEquals(0, StringUtilities.count("some content", ""));
    }

    @Test
    void count_whenBothAreEmpty_returnsZero() {
        assertEquals(0, StringUtilities.count("", ""));
    }

    /* -------------------------------------------------------------
       Normal counting scenarios – non‑overlapping and overlapping
       ------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("provideNormalCountingCases")
    void count_variousScenarios(CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token));
    }

    /* -------------------------------------------------------------
       Additional edge cases
       ------------------------------------------------------------- */
    @Test
    void count_whenTokenEqualsContent_returnsOne() {
        assertEquals(1, StringUtilities.count("identical", "identical"));
    }

    @Test
    void count_whenContentContainsRepeatedSingleCharToken() {
        assertEquals(5, StringUtilities.count("aaaaa", "a"));
    }

    @Test
    void count_whenContentContainsSpecialRegexCharsInToken() {
        // token contains characters that have special meaning in regex,
        // but count uses plain indexOf, so they are treated literally.
        assertEquals(2, StringUtilities.count("a*b*a*b*", "*b*"));
    }

    /* -------------------------------------------------------------
       Exception propagation – CharSequence whose toString throws
       ------------------------------------------------------------- */
    @Test
    void count_whenContentToStringThrows_propagatesException() {
        CharSequence bad = new ExceptionThrowingCharSequence("content");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.count(bad, "a"));
        assertEquals("toString failure", ex.getMessage());
    }

    @Test
    void count_whenTokenToStringThrows_propagatesException() {
        CharSequence bad = new ExceptionThrowingCharSequence("token");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.count("abc", bad));
        assertEquals("toString failure", ex.getMessage());
    }
}