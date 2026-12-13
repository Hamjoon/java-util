package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Random;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsIgnoreCase_Test {

    /**
     * A CharSequence whose {@code length()} method always throws {@link IllegalStateException}.
     */
    private static final class LengthThrowingCharSequence implements CharSequence {

        private final String delegate;

        LengthThrowingCharSequence(String delegate) {
            this.delegate = delegate;
        }

        @Override
        public int length() {
            throw new IllegalStateException("boom");
        }

        @Override
        public char charAt(int index) {
            // Not expected to be called in tests where length() already fails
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

    /**
     * A CharSequence whose {@code charAt(int)} throws {@link RuntimeException}
     * when the supplied index matches {@code explodeAt}.
     */
    private static final class CharAtThrowingCharSequence implements CharSequence {

        private final String delegate;

        private final int explodeAt;

        CharAtThrowingCharSequence(String delegate, int explodeAt) {
            this.delegate = delegate;
            this.explodeAt = explodeAt;
        }

        @Override
        public int length() {
            return delegate.length();
        }

        @Override
        public char charAt(int index) {
            if (index == explodeAt) {
                throw new RuntimeException("charAt explosion at index " + explodeAt);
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

    static Stream<Arguments> caseInsensitiveEqualityProvider() {
        return Stream.of(Arguments.of("Same characters differing only by case", "TestCase", "testcase", true), Arguments.of("Mixed‑case strings are equal ignoring case", "MiXeD CaSe", "mixed case", true), Arguments.of("German sharp‑s does NOT equal \"ss\" under simple case‑insensitive comparison", "ß", "ss", false));
    }

    static Stream<Arguments> caseSensitiveInequalityProvider() {
        return Stream.of(Arguments.of("Same length but differing characters beyond case", "Java", "JavA", false), Arguments.of("Identical except for punctuation", "hello!", "hello?", false));
    }

    static Stream<Arguments> emptyStringsProvider() {
        return Stream.of(Arguments.of("Both CharSequences are empty", "", "", true), Arguments.of("One empty, the other contains whitespace", "", "   ", false));
    }

    static Stream<Arguments> whitespaceHandlingProvider() {
        return Stream.of(Arguments.of("Both strings consist solely of whitespace characters", " \t\n", " \t\n", true), Arguments.of("Whitespace characters differ (line feed vs carriage return)", " \t\n", " \t\r", false));
    }

    static Stream<Arguments> nonStringCharSequenceProvider() {
        return Stream.of(Arguments.of("StringBuilder vs String, equal ignoring case", new StringBuilder("AbC"), "abc", true), Arguments.of("StringBuffer vs String, differing character", new StringBuffer("AbC"), "abD", false));
    }

    static Stream<Arguments> unicodeEdgeCasesProvider() {
        return Stream.of(Arguments.of("Turkish capital I with dot vs i + combining dot (should be false)", "İstanbul", "i\u0307stanbul", false), Arguments.of("Identical Gothic letters (outside BMP) – true", // 𝔘𝔫𝔦𝔠𝔬𝔡𝔢
        "\uD835\uDD5A\uD835\uDD5B\uD835\uDD5C\uD835\uDD5D\uD835\uDD5E\uD835\uDD5F", // same
        "\uD835\uDD5A\uD835\uDD5B\uD835\uDD5C\uD835\uDD5D\uD835\uDD5E\uD835\uDD5F", true));
    }

    static Stream<Arguments> surrogatePairProvider() {
        return Stream.of(Arguments.of("Same emoji (grinning face) – true", "\uD83D\uDE00", "\uD83D\uDE00", true), Arguments.of("Different emojis – false", "\uD83D\uDE00", "\uD83D\uDE01", false));
    }

    static Stream<Arguments> largeStringsProvider() {
        String a5000 = "A".repeat(5000);
        String b5000 = "B".repeat(5000);
        String aLower5000 = "a".repeat(5000);
        String bLower5000 = "b".repeat(5000);
        String c5000 = "c".repeat(5000);
        return Stream.of(Arguments.of("Two 10,000‑character strings differing only by case – true", a5000 + b5000, aLower5000 + bLower5000, true), Arguments.of("Large strings with a mismatched character in the middle – false", a5000 + c5000, aLower5000 + bLower5000, false));
    }

    @Test
    void whenBothReferencesAreIdentical_thenReturnTrue() {
        CharSequence cs = "SameReference";
        assertTrue(StringUtilities.equalsIgnoreCase(cs, cs), "Identical references should be considered equal");
    }

    @Test
    void whenBothArgumentsAreNull_thenReturnTrue() {
        assertTrue(StringUtilities.equalsIgnoreCase(null, null), "Two null arguments should be considered equal");
    }

    @Test
    void whenOneArgumentIsNull_thenReturnFalse() {
        assertFalse(StringUtilities.equalsIgnoreCase(null, "notNull"), "Null vs non‑null should be false");
        assertFalse(StringUtilities.equalsIgnoreCase("notNull", null), "Non‑null vs null should be false");
    }

    @Test
    void whenLengthsDiffer_thenReturnFalse() {
        CharSequence cs1 = "short";
        CharSequence cs2 = "muchLonger";
        assertFalse(StringUtilities.equalsIgnoreCase(cs1, cs2), "Different lengths must return false");
    }

    @Test
    void whenContentMatchesIgnoringCase_thenReturnTrue() {
        CharSequence cs1 = "AbCdEfG";
        CharSequence cs2 = "aBcDeFg";
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2), "Content that matches ignoring case should be true");
    }

    @Test
    void whenContentDiffersBeyondCase_thenReturnFalse() {
        CharSequence cs1 = "HelloWorld";
        // last character differs
        CharSequence cs2 = "HelloWorle";
        assertFalse(StringUtilities.equalsIgnoreCase(cs1, cs2), "Different characters (even if case‑insensitive) must return false");
    }

    @Test
    void whenEmptySequences_thenReturnTrue() {
        CharSequence empty1 = "";
        CharSequence empty2 = "";
        assertTrue(StringUtilities.equalsIgnoreCase(empty1, empty2), "Two empty CharSequences should be equal");
    }

    @Test
    void whenMixedTypesImplementCharSequence_thenReturnTrue() {
        // String implements CharSequence, StringBuilder also implements it
        CharSequence cs1 = new StringBuilder("MiXeD CaSe");
        CharSequence cs2 = "mixed case";
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2), "Different CharSequence implementations with equal content should be true");
    }

    @Test
    void whenUnicodeCharactersDifferOnlyByCase_thenReturnTrue() {
        // Greek capital sigma vs small sigma
        // Σ
        CharSequence cs1 = "\u03A3";
        // σ
        CharSequence cs2 = "\u03C3";
        assertTrue(StringUtilities.equalsIgnoreCase(cs1, cs2), "Unicode characters that differ only by case should be considered equal");
    }

    // ---------- Case‑Insensitive Equality (including German sharp‑s) ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("caseInsensitiveEqualityProvider")
    void caseInsensitiveEquality(String description, CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2), description);
    }

    // ---------- Case‑Sensitive Inequality ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("caseSensitiveInequalityProvider")
    void caseSensitiveInequality(String description, CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2), description);
    }

    // ---------- Empty Strings ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyStringsProvider")
    void emptyStrings(String description, CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2), description);
    }

    // ---------- Whitespace Handling ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("whitespaceHandlingProvider")
    void whitespaceHandling(String description, CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2), description);
    }

    // ---------- Non‑String CharSequence Implementations ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonStringCharSequenceProvider")
    void nonStringCharSequence(String description, CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2), description);
    }

    // ---------- Unicode Edge Cases ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unicodeEdgeCasesProvider")
    void unicodeEdgeCases(String description, CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2), description);
    }

    // ---------- Surrogate Pair Handling ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("surrogatePairProvider")
    void surrogatePairHandling(String description, CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2), description);
    }

    // ---------- Large Strings ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("largeStringsProvider")
    void largeStrings(String description, CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCase(cs1, cs2), description);
    }

    // ---------- Length Method Exception ----------
    @Test
    void lengthMethodExceptionPropagatedFromFirstArgument() {
        CharSequence exploding = new LengthThrowingCharSequence("Test");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringUtilities.equalsIgnoreCase(exploding, "Test"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void lengthMethodExceptionPropagatedFromSecondArgument() {
        CharSequence exploding = new LengthThrowingCharSequence("Test");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringUtilities.equalsIgnoreCase("Test", exploding));
        assertEquals("boom", ex.getMessage());
    }

    // ---------- CharAt Method Exception ----------
    @Test
    void charAtExceptionPropagatedFromFirstArgument() {
        CharSequence exploding = new CharAtThrowingCharSequence("Sample", 2);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.equalsIgnoreCase(exploding, "Sample"));
        assertEquals("charAt explosion at index 2", ex.getMessage());
    }

    @Test
    void charAtExceptionPropagatedFromSecondArgument() {
        CharSequence exploding = new CharAtThrowingCharSequence("Sample", 2);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.equalsIgnoreCase("Sample", exploding));
        assertEquals("charAt explosion at index 2", ex.getMessage());
    }

    // ---------- Reference Equality Bypasses Exceptions ----------
    @Test
    void referenceEqualityBypassesLengthException() {
        LengthThrowingCharSequence sameInstance = new LengthThrowingCharSequence("boom");
        // Both parameters reference the same object – shortcut should return true without calling length()
        assertTrue(StringUtilities.equalsIgnoreCase(sameInstance, sameInstance), "Reference equality should bypass the length() exception");
    }

    @Test
    void referenceEqualityBypassesCharAtException() {
        CharAtThrowingCharSequence sameInstance = new CharAtThrowingCharSequence("boom", 5);
        // Same instance, shortcut true, no charAt invoked
        assertTrue(StringUtilities.equalsIgnoreCase(sameInstance, sameInstance), "Reference equality should bypass the charAt() exception");
    }
}
