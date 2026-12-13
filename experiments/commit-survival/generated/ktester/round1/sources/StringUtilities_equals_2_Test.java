package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equals_2_Test {

    private static Stream<Arguments> branchCoverageProvider() {
        // Prepare a shared instance for the “sameInstance” case
        String sameInstance = "sameInstance";
        return Stream.of(// Both null
        Arguments.of(null, null, true, "Both arguments are null – should be considered equal (reference equality branch)."), // First null, second non‑null
        Arguments.of(null, "nonNull", false, "First argument null, second non‑null – should return false (null‑check branch)."), // First non‑null, second null
        Arguments.of("nonNull", null, false, "Second argument null, first non‑null – should return false (null‑check branch)."), // Same object reference
        Arguments.of(sameInstance, sameInstance, true, "Both parameters refer to the same String object – triggers the reference‑equality shortcut."), // Different objects, same content
        Arguments.of("hello", "hello", true, "Different String objects but with identical content – exercises the character‑by‑character comparison branch that yields true."), // Same length, different content
        Arguments.of("hello", "world", false, "Same length strings with different characters – forces the loop to detect a mismatch and return false."), // Different lengths
        Arguments.of("short", "longer", false, "Strings of different lengths – the length‑check branch should return false without entering the character loop."), // Both empty
        Arguments.of("", "", true, "Both strings are empty – length is zero, loop body is skipped and equality is true."), // One empty, one non‑empty
        Arguments.of("", "nonEmpty", false, "One empty and one non‑empty string – length mismatch leads to false."));
    }

    private static Stream<Arguments> additionalCasesProvider() {
        // New String instance to break reference equality but keep content equality
        String newStringHello = new String("hello");
        // Emoji (surrogate pair) literals
        // 😀
        String emojiGrin = "\uD83D\uDE00";
        // 😁
        String emojiSmile = "\uD83D\uDE01";
        // Long strings differing only at the final character
        String longAAB = "aaaaaaaaaaaaaaaaaaaab";
        String longAAC = "aaaaaaaaaaaaaaaaaaaac";
        // Strings with embedded null character
        String nullEmbedded = "\0abc";
        String nullTrailing = "abc\0";
        return Stream.of(// Fresh String vs literal, same content
        Arguments.of(newStringHello, "hello", true, "One argument is a freshly created String object, the other is a literal with the same content – tests content equality without relying on reference equality."), // Same emoji (surrogate pair)
        Arguments.of(emojiGrin, emojiGrin, true, "Both strings contain the same Unicode emoji (a surrogate pair). Verifies that equality works for characters outside the BMP."), // Different emojis
        Arguments.of(emojiGrin, emojiSmile, false, "Different emojis – same length surrogate pairs but different code points, should be reported as unequal."), // Long strings with late mismatch
        Arguments.of(longAAB, longAAC, false, "Long strings share a long identical prefix; the mismatch occurs only at the final character, exercising the character‑by‑character loop after many iterations."), // Embedded null, same position
        Arguments.of(nullEmbedded, nullEmbedded, true, "Strings contain an embedded null character (\\0) at the same position; equality should still be true."), // Embedded null, different positions
        Arguments.of(nullEmbedded, nullTrailing, false, "Embedded null characters at different positions; the strings are not identical, so equality must be false."), // Same letters, different case
        Arguments.of("Test", "test", false, "Same letters with different case; equals is case‑sensitive, therefore the result should be false."));
    }

    @Test
    void equalsBothNullShouldReturnTrue() {
        assertTrue(StringUtilities.equals((String) null, (String) null), "Both arguments are null – should be considered equal");
    }

    @Test
    void equalsFirstNullSecondNonNullShouldReturnFalse() {
        assertFalse(StringUtilities.equals(null, "test"), "Null vs non‑null should not be equal");
    }

    @Test
    void equalsFirstNonNullSecondNullShouldReturnFalse() {
        assertFalse(StringUtilities.equals("test", null), "Non‑null vs null should not be equal");
    }

    @Test
    void equalsIdenticalStringsShouldReturnTrue() {
        assertTrue(StringUtilities.equals("hello", "hello"), "Identical strings must be equal");
    }

    @Test
    void equalsDifferentStringsShouldReturnFalse() {
        assertFalse(StringUtilities.equals("hello", "world"), "Different strings must not be equal");
    }

    @Test
    void equalsEmptyStringsShouldReturnTrue() {
        assertTrue(StringUtilities.equals("", ""), "Two empty strings must be equal");
    }

    @Test
    void equalsStringAndCharSequenceImplementationShouldReturnTrue() {
        // Using a StringBuilder (implements CharSequence) to ensure the overload works correctly
        StringBuilder sb = new StringBuilder("builder");
        assertTrue(StringUtilities.equals(sb.toString(), sb), "String and CharSequence with same content should be equal");
    }

    @Test
    void equalsStringWithDifferentCaseShouldReturnFalse() {
        assertFalse(StringUtilities.equals("Case", "case"), "Case‑sensitive equals should treat different case as not equal");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("branchCoverageProvider")
    void equalsBranchCoverage(String s1, String s2, boolean expected, String description) {
        assertEquals(expected, StringUtilities.equals(s1, s2), description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("additionalCasesProvider")
    void equalsAdditionalCases(String s1, String s2, boolean expected, String description) {
        assertEquals(expected, StringUtilities.equals(s1, s2), description);
    }
}
