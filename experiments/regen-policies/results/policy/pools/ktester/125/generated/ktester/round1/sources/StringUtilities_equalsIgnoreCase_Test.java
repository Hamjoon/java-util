package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are actually required, but the template expects it
@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsIgnoreCase_Test {

    /**
     * A {@link CharSequence} implementation that can be configured to throw
     * unchecked exceptions from {@code length()} or {@code charAt(int)}.
     */
    private static final class FaultyCharSequence implements CharSequence {

        private final String delegate;

        private final boolean throwOnLength;

        private final boolean throwOnCharAt;

        FaultyCharSequence(String delegate, boolean throwOnLength, boolean throwOnCharAt) {
            this.delegate = delegate;
            this.throwOnLength = throwOnLength;
            this.throwOnCharAt = throwOnCharAt;
        }

        @Override
        public int length() {
            if (throwOnLength) {
                throw new IllegalStateException("length() failure");
            }
            return delegate.length();
        }

        @Override
        public char charAt(int index) {
            if (throwOnCharAt) {
                throw new IndexOutOfBoundsException("charAt() failure");
            }
            return delegate.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return delegate.subSequence(start, end);
        }

        @Override
        public String toString() {
            return delegate;
        }
    }

    private static Stream<Arguments> caseInsensitivePairs() {
        return Stream.of(Arguments.of("abc", "ABC"), Arguments.of("HelloWorld", "helloworld"), Arguments.of("MiXeD", "mixed"), Arguments.of(new StringBuilder("Test"), new StringBuilder("test")), Arguments.of(new StringBuilder("Java"), "java"), // numeric strings are equal irrespective of case
        Arguments.of("123", "123"));
    }

    private static Stream<Arguments> caseSensitivePairs() {
        return Stream.of(// trailing space
        Arguments.of("abc", "abC "), // extra character
        Arguments.of("Hello", "HellO!"), // space at end
        Arguments.of("Java", "JavA "), Arguments.of(new StringBuilder("Test1"), new StringBuilder("test2")), // different length after case‑insensitive match
        Arguments.of("Case", "casee"));
    }

    private static Stream<Arguments> additionalPairs() {
        return Stream.of(// single‑character case difference
        Arguments.of("a", "A", true), // String vs StringBuilder, different case
        Arguments.of("Unicode", new StringBuilder("unicode"), true), // CharBuffer vs String, mixed case
        Arguments.of(CharBuffer.wrap("MixedCASE"), "mixedcase", true), // Identical surrogate‑pair (😀)
        Arguments.of("\uD83D\uDE00", "\uD83D\uDE00", true), // Different surrogate‑pair (😀 vs 😁)
        Arguments.of("\uD83D\uDE00", "\uD83D\uDE01", false), // German sharp‑s vs \"SS\" (no locale‑specific folding)
        Arguments.of("ß", "SS", false), // Greek capital sigma vs small sigma (case‑folding matches)
        Arguments.of("Σ", "σ", true), // Greek capital sigma vs final sigma (distinct code points)
        Arguments.of("Σ", "ς", false), // Pre‑composed vs decomposed (À vs a + combining grave)
        Arguments.of("a\u0300", "À", false), // Empty StringBuilder vs empty literal
        Arguments.of(new StringBuilder(), "", true), // Strings with embedded null characters – identical
        Arguments.of("\0\0\0", "\0\0\0", true), // Strings with embedded null characters – differ in last char
        Arguments.of("\0\0\0", "\0\0\1", false));
    }

    @Test
    void testEqualsIgnoreCase_whenBothNull_returnsTrue() {
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));
    }

    @Test
    void testEqualsIgnoreCase_whenOneNull_returnsFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));
    }

    @Test
    void testEqualsIgnoreCase_whenSameReference_returnsTrue() {
        CharSequence cs = "SameReference";
        assertTrue(StringUtilities.equalsIgnoreCase(cs, cs));
    }

    @Test
    void testEqualsIgnoreCase_whenDifferentLengths_returnsFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase("short", "longer"));
        assertFalse(StringUtilities.equalsIgnoreCase("abcd", "abc"));
    }

    @ParameterizedTest
    @MethodSource("caseInsensitivePairs")
    void testEqualsIgnoreCase_caseInsensitiveTrue(CharSequence cs1, CharSequence cs2) {
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @ParameterizedTest
    @MethodSource("caseSensitivePairs")
    void testEqualsIgnoreCase_caseInsensitiveFalse(CharSequence cs1, CharSequence cs2) {
        assertFalse(StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @Test
    void testEqualsIgnoreCase_withStringAndStringBuilder() {
        CharSequence cs1 = "EdgeCase";
        CharSequence cs2 = new StringBuilder("edgecase");
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @Test
    void testEqualsIgnoreCase_withEmptyStrings() {
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertTrue(StringUtilities.equalsIgnoreCase(new StringBuilder(""), new StringBuilder("")));
    }

    @Test
    void testEqualsIgnoreCase_withWhitespaceOnlyStrings() {
        // Whitespace is considered a character; case does not affect it
        assertTrue(StringUtilities.equalsIgnoreCase("   ", "   "));
        assertFalse(StringUtilities.equalsIgnoreCase("   ", "  "));
    }

    @Test
    void testEqualsIgnoreCase_stringOverload_delegatesCorrectly() {
        assertTrue(StringUtilities.equalsIgnoreCase("FooBar", "foobar"));
        assertFalse(StringUtilities.equalsIgnoreCase("FooBar", "foo"));
    }

    @ParameterizedTest
    @MethodSource("additionalPairs")
    void testEqualsIgnoreCase_additionalCases(CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @Test
    void testEqualsIgnoreCase_exceptionFromLengthOnFirstArgument() {
        CharSequence cs1 = new FaultyCharSequence("any", true, false);
        CharSequence cs2 = "any";
        assertThrows(IllegalStateException.class, () -> StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @Test
    void testEqualsIgnoreCase_exceptionFromLengthOnSecondArgument() {
        CharSequence cs1 = "any";
        CharSequence cs2 = new FaultyCharSequence("any", true, false);
        assertThrows(IllegalStateException.class, () -> StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @Test
    void testEqualsIgnoreCase_exceptionFromCharAtOnFirstArgument() {
        // Lengths are equal, but charAt throws
        CharSequence cs1 = new FaultyCharSequence("same", false, true);
        CharSequence cs2 = "same";
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equalsIgnoreCase(cs1, cs2));
    }

    @Test
    void testEqualsIgnoreCase_exceptionFromCharAtOnSecondArgument() {
        // Lengths are equal, but charAt throws on cs2
        CharSequence cs1 = "same";
        CharSequence cs2 = new FaultyCharSequence("same", false, true);
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equalsIgnoreCase(cs1, cs2));
    }
}