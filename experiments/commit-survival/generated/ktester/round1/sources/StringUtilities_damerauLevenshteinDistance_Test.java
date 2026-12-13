package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_damerauLevenshteinDistance_Test {

    static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(// both null
        Arguments.of(null, null, 0), // source null, target empty
        Arguments.of(null, "", 0), // source empty, target null
        Arguments.of("", null, 0), // both empty
        Arguments.of("", "", 0), // source null, target non‑empty
        Arguments.of(null, "abc", 3), // source non‑empty, target null
        Arguments.of("abc", null, 3));
    }

    static Stream<Arguments> identicalStringsProvider() {
        return Stream.of(Arguments.of("hello", "hello"), Arguments.of("", ""), Arguments.of("😀", "😀"));
    }

    static Stream<Arguments> insertionDeletionProvider() {
        return Stream.of(// insertion
        Arguments.of("test", "tests", 1), // deletion
        Arguments.of("tests", "test", 1));
    }

    static Stream<Arguments> substitutionProvider() {
        return Stream.of(// known example
        Arguments.of("kitten", "sitting", 3));
    }

    static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(Arguments.of("Test", "test", 1));
    }

    static Stream<Arguments> simpleTranspositionProvider() {
        return Stream.of(Arguments.of("ca", "ac", 1), Arguments.of("abcd", "abdc", 1), // already covered in explicit test, kept for completeness
        Arguments.of("abcd", "acbd", 1));
    }

    static Stream<Arguments> multipleEditsWithTranspositionProvider() {
        return Stream.of(Arguments.of("abcdef", "abcfde", 2));
    }

    static Stream<Arguments> unicodeCharactersProvider() {
        return Stream.of(Arguments.of("😀", "", 1), Arguments.of("😀", "😀", 0));
    }

    static Stream<Arguments> lengthDifferenceProvider() {
        return Stream.of(// two deletions
        Arguments.of("abcd", "ab", 2), // two insertions
        Arguments.of("ab", "abcd", 2));
    }

    @Test
    @DisplayName("Both source and target null should return 0")
    void bothNullReturnsZero() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
    }

    @Test
    @DisplayName("Source null, target non‑empty should return target length")
    void sourceNullTargetNonEmpty() {
        String target = "hello";
        assertEquals(target.length(), StringUtilities.damerauLevenshteinDistance(null, target));
    }

    @Test
    @DisplayName("Target null, source non‑empty should return source length")
    void targetNullSourceNonEmpty() {
        String source = "world";
        assertEquals(source.length(), StringUtilities.damerauLevenshteinDistance(source, null));
    }

    @Test
    @DisplayName("Empty source, non‑empty target should return target length")
    void emptySourceNonEmptyTarget() {
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("", "test"));
    }

    @Test
    @DisplayName("Empty target, non‑empty source should return source length")
    void emptyTargetNonEmptySource() {
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", ""));
    }

    @Test
    @DisplayName("Identical strings should have distance 0")
    void identicalStrings() {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("same", "same"));
    }

    @Test
    @DisplayName("Simple insertion/deletion – classic Levenshtein example")
    void insertionDeletionExample() {
        // "kitten" → "sitting" has distance 3 (substitution, insertion, insertion)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));
    }

    @Test
    @DisplayName("Single transposition should cost 1")
    void singleTransposition() {
        // "ca" → "ac" is a single adjacent swap
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
    }

    @Test
    @DisplayName("Transposition inside longer string")
    void transpositionInLongerString() {
        // "abcd" → "acbd" swaps 'b' and 'c'
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "acbd"));
    }

    @Test
    @DisplayName("Case‑sensitive comparison")
    void caseSensitiveComparison() {
        // 'a' vs 'A' are different characters
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("a", "A"));
    }

    @Test
    @DisplayName("Multiple operations including transposition")
    void complexExample() {
        // "example" → "samples" : expected distance 3
        // (e→s substitution, x→a substitution, transposition of m/e)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("example", "samples"));
    }

    /**
     * Group: null_and_empty_handling
     *
     * Covers all combinations where either argument is {@code null} or empty.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} => expected={2}")
    @MethodSource("nullAndEmptyProvider")
    void testNullAndEmptyHandling(String source, String target, int expected) {
        assertEquals(expected, StringUtilities.damerauLevenshteinDistance(source, target), () -> String.format("Failed for source='%s', target='%s'", source, target));
    }

    /**
     * Group: identical_strings
     *
     * Verifies that identical inputs yield distance zero.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1}")
    @MethodSource("identicalStringsProvider")
    void testIdenticalStrings(String source, String target) {
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(source, target), () -> "Identical strings should have distance 0");
    }

    /**
     * Group: insertion_deletion
     *
     * Simple one‑character insertions or deletions.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} => expected={2}")
    @MethodSource("insertionDeletionProvider")
    void testInsertionDeletion(String source, String target, int expected) {
        assertEquals(expected, StringUtilities.damerauLevenshteinDistance(source, target));
    }

    /**
     * Group: substitution
     *
     * Classic Levenshtein example without transpositions.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} => expected={2}")
    @MethodSource("substitutionProvider")
    void testSubstitution(String source, String target, int expected) {
        assertEquals(expected, StringUtilities.damerauLevenshteinDistance(source, target));
    }

    /**
     * Group: case_sensitivity
     *
     * Checks that differing case counts as a substitution.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} => expected={2}")
    @MethodSource("caseSensitivityProvider")
    void testCaseSensitivity(String source, String target, int expected) {
        assertEquals(expected, StringUtilities.damerauLevenshteinDistance(source, target));
    }

    /**
     * Group: simple_transposition
     *
     * Verifies that a single adjacent swap costs 1.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} => expected={2}")
    @MethodSource("simpleTranspositionProvider")
    void testSimpleTransposition(String source, String target, int expected) {
        assertEquals(expected, StringUtilities.damerauLevenshteinDistance(source, target));
    }

    /**
     * Group: multiple_edits_with_transposition
     *
     * More than one edit where at least one edit is a transposition.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} => expected={2}")
    @MethodSource("multipleEditsWithTranspositionProvider")
    void testMultipleEditsWithTransposition(String source, String target, int expected) {
        assertEquals(expected, StringUtilities.damerauLevenshteinDistance(source, target));
    }

    /**
     * Group: unicode_characters
     *
     * Ensures Unicode code points (e.g., emoji) are treated as single characters.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} => expected={2}")
    @MethodSource("unicodeCharactersProvider")
    void testUnicodeCharacters(String source, String target, int expected) {
        assertEquals(expected, StringUtilities.damerauLevenshteinDistance(source, target));
    }

    /**
     * Group: length_difference
     *
     * Pure insertions or deletions when strings differ in length.
     */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} => expected={2}")
    @MethodSource("lengthDifferenceProvider")
    void testLengthDifference(String source, String target, int expected) {
        assertEquals(expected, StringUtilities.damerauLevenshteinDistance(source, target));
    }
}
