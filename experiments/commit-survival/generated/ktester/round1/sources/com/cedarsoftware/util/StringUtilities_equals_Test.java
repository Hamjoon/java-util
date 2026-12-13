package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equals_Test {

    /**
     * A CharSequence whose {@code length()} method always throws
     * {@link IllegalStateException}.  Used to verify that {@code equals}
     * propagates exceptions from the length check.
     */
    private static class ThrowingLengthCharSequence implements CharSequence {

        @Override
        public int length() {
            throw new IllegalStateException("length() failure");
        }

        @Override
        public char charAt(int index) {
            return 0;
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return "";
        }

        @Override
        public String toString() {
            return "";
        }
    }

    /**
     * A CharSequence that throws {@link IndexOutOfBoundsException} when
     * {@code charAt} is called with a specific index.
     */
    private static class ThrowingCharAtCharSequence implements CharSequence {

        private final String data;

        private final int failingIndex;

        ThrowingCharAtCharSequence(String data, int failingIndex) {
            this.data = data;
            this.failingIndex = failingIndex;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            if (index == failingIndex) {
                throw new IndexOutOfBoundsException("charAt failure at index " + index);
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
     * A CharSequence that pretends to have a given length but internally
     * truncates its backing data after a certain number of characters,
     * causing {@code charAt} to throw {@link IndexOutOfBoundsException}
     * when the loop accesses beyond the truncated size.
     */
    private static class MutatingCharSequence implements CharSequence {

        private final String original;

        // exclusive index after which charAt fails
        private final int truncateAfter;

        MutatingCharSequence(String original, int truncateAfter) {
            this.original = original;
            this.truncateAfter = truncateAfter;
        }

        @Override
        public int length() {
            return original.length();
        }

        @Override
        public char charAt(int index) {
            if (index >= truncateAfter) {
                throw new IndexOutOfBoundsException("Mutated sequence: index " + index + " out of bounds");
            }
            return original.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            if (end > truncateAfter) {
                throw new IndexOutOfBoundsException("Mutated subSequence out of bounds");
            }
            return original.subSequence(start, end);
        }

        @Override
        public String toString() {
            return original;
        }
    }

    /**
     * Provides a stream of arguments covering all normal test cases described in the
     * JSON specification.  Each {@link Arguments} entry contains:
     * <ul>
     *   <li>first CharSequence</li>
     *   <li>second CharSequence</li>
     *   <li>expected boolean result</li>
     *   <li>human readable description (used as the display name)</li>
     * </ul>
     */
    private static Stream<Arguments> normalEqualityCases() {
        return Stream.of(// identity & null handling
        Arguments.of(null, null, true, "Both null → true (identity shortcut)"), Arguments.of("test", "test", true, "Same String reference → true (cs1 == cs2)"), Arguments.of(null, "test", false, "cs1 null, cs2 non‑null → false"), Arguments.of("test", null, false, "cs1 non‑null, cs2 null → false"), // length mismatch
        Arguments.of("abc", "abcd", false, "Different lengths → false"), // String‑specific branch
        Arguments.of("abc", "abx", false, "Both Strings, same length, different content → false"), Arguments.of("abc", "abc", true, "Both Strings, identical content → true"), // Non‑String CharSequence implementations (StringBuilder)
        Arguments.of(new StringBuilder("abc"), new StringBuilder("abc"), true, "Two distinct StringBuilders with same content → true"), Arguments.of(new StringBuilder("abc"), new StringBuilder("abx"), false, "Two distinct StringBuilders with differing last char → false"), // Empty CharSequences
        Arguments.of("", new StringBuilder(), true, "Empty String vs empty StringBuilder → true"), Arguments.of("", "", true, "Two empty Strings → true"), // Mixed concrete types, same single character
        Arguments.of("a", new StringBuilder("a"), true, "String and StringBuilder, same single char → true"), Arguments.of("a", new StringBuilder("b"), false, "String and StringBuilder, different char → false"), // Distinct StringBuilder instances with identical content
        Arguments.of(new StringBuilder("xyz"), new StringBuilder("xyz"), true, "Distinct StringBuilders, identical content → true"), // Same reference passed twice
        Arguments.of(sameReference(new StringBuilder("xyz")), sameReference(new StringBuilder("xyz")), true, "Same StringBuilder reference passed twice → true"), // Distinct String objects with same content
        Arguments.of(new String("abc"), new String("abc"), true, "Distinct String objects, same content → true"), // Different CharSequence implementations
        Arguments.of(CharBuffer.wrap("abc"), new StringBuilder("abc"), true, "CharBuffer vs StringBuilder, same content → true"), Arguments.of(CharBuffer.wrap("abc"), new StringBuilder("abx"), false, "CharBuffer vs StringBuilder, differing content → false"), // Length mismatch with non‑String CharSequences
        Arguments.of(new StringBuilder("ab"), new StringBuilder("abc"), false, "StringBuilder lengths differ → false"), Arguments.of(new StringBuilder("abc"), new StringBuilder("xbc"), false, "StringBuilder same length, first char differs → false"), // Empty StringBuilder instances
        Arguments.of(new StringBuilder(), new StringBuilder(), true, "Two empty StringBuilders (different objects) → true"), // Same empty StringBuilder reference
        Arguments.of(sameReference(new StringBuilder()), sameReference(new StringBuilder()), true, "Same empty StringBuilder reference passed twice → true"), // Very long empty strings (generated via repeat)
        Arguments.of("".repeat(1000), "".repeat(1000), true, "Two long empty strings (repeat 1000) → true"), // Very long identical strings
        Arguments.of("a".repeat(1000), "a".repeat(1000), true, "Two long strings of 1000 'a's → true"), // Long strings differing at the last character
        Arguments.of("a".repeat(1000), "a".repeat(999) + "b", false, "Long strings, last character differs → false"));
    }

    /**
     * Helper that returns the same reference that is passed in.  Used to create
     * a {@code cs1 == cs2} situation for reference‑equality tests.
     */
    private static <T> T sameReference(T obj) {
        return obj;
    }

    @Test
    void bothNullShouldReturnTrue() {
        assertTrue(StringUtilities.equals(null, null), "Both arguments null should be considered equal");
    }

    @Test
    void oneNullShouldReturnFalse() {
        assertFalse(StringUtilities.equals(null, "abc"), "Null vs non‑null should be false");
        assertFalse(StringUtilities.equals("abc", null), "Non‑null vs null should be false");
    }

    @Test
    void sameReferenceShouldReturnTrue() {
        StringBuilder sb = new StringBuilder("same");
        assertTrue(StringUtilities.equals(sb, sb), "Same object reference should be equal");
    }

    @Test
    void differentLengthsShouldReturnFalse() {
        assertFalse(StringUtilities.equals("abc", "abcd"), "Different lengths must return false");
    }

    @Test
    void stringInstancesUseStringEquals() {
        // distinct instance
        String s1 = new String("test");
        String s2 = new String("test");
        assertTrue(StringUtilities.equals(s1, s2), "Two distinct String objects with same content should be equal");
    }

    @Test
    void charSequenceDifferentContentShouldReturnFalse() {
        StringBuilder sb1 = new StringBuilder("hello");
        StringBuilder sb2 = new StringBuilder("world");
        assertFalse(StringUtilities.equals(sb1, sb2), "Different CharSequence contents should be false");
    }

    @Test
    void charSequenceSameContentShouldReturnTrue() {
        StringBuilder sb1 = new StringBuilder("match");
        StringBuilder sb2 = new StringBuilder("match");
        assertTrue(StringUtilities.equals(sb1, sb2), "Different CharSequence objects with same content should be true");
    }

    @Test
    void mixedCharSequenceTypesWithSameContentShouldReturnTrue() {
        String s = "mixed";
        StringBuilder sb = new StringBuilder("mixed");
        assertTrue(StringUtilities.equals(s, sb), "String and StringBuilder with same content should be equal");
        assertTrue(StringUtilities.equals(sb, s), "StringBuilder and String with same content should be equal");
    }

    @Test
    void emptyCharSequencesShouldBeEqual() {
        assertTrue(StringUtilities.equals("", ""), "Two empty strings should be equal");
        assertTrue(StringUtilities.equals(new StringBuilder(), new StringBuilder()), "Two empty StringBuilders should be equal");
        assertTrue(StringUtilities.equals("", new StringBuilder()), "Empty String and empty StringBuilder should be equal");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalEqualityCases")
    void testEqualsNormal(CharSequence cs1, CharSequence cs2, boolean expected, String description) {
        assertEquals(expected, StringUtilities.equals(cs1, cs2), description);
    }

    @Test
    void equalsThrowsWhenLengthFailsOnFirstArgument() {
        CharSequence cs1 = new ThrowingLengthCharSequence();
        CharSequence cs2 = "test";
        assertThrows(IllegalStateException.class, () -> StringUtilities.equals(cs1, cs2), "Exception from cs1.length() should propagate");
    }

    @Test
    void equalsThrowsWhenLengthFailsOnSecondArgument() {
        CharSequence cs1 = "test";
        CharSequence cs2 = new ThrowingLengthCharSequence();
        assertThrows(IllegalStateException.class, () -> StringUtilities.equals(cs1, cs2), "Exception from cs2.length() should propagate");
    }

    @Test
    void equalsThrowsWhenCharAtFailsOnFirstArgument() {
        CharSequence cs1 = new ThrowingCharAtCharSequence("abcd", 2);
        CharSequence cs2 = "abcd";
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equals(cs1, cs2), "Exception from cs1.charAt() should propagate");
    }

    @Test
    void equalsThrowsWhenCharAtFailsOnSecondArgument() {
        CharSequence cs1 = "abcd";
        CharSequence cs2 = new ThrowingCharAtCharSequence("abcd", 1);
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equals(cs1, cs2), "Exception from cs2.charAt() should propagate");
    }

    @Test
    void equalsThrowsWhenMutatingSequenceTruncatesFirstArgument() {
        CharSequence cs1 = new MutatingCharSequence("abcde", 2);
        CharSequence cs2 = "abcde";
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equals(cs1, cs2), "Mutating CharSequence should cause IndexOutOfBoundsException during iteration");
    }

    @Test
    void equalsThrowsWhenMutatingSequenceTruncatesSecondArgument() {
        CharSequence cs1 = "abcde";
        CharSequence cs2 = new MutatingCharSequence("abcde", 1);
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equals(cs1, cs2), "Mutating CharSequence should cause IndexOutOfBoundsException during iteration");
    }
}
