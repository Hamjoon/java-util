package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class StringUtilities_levenshteinDistance_Test {

    /**
     * Provides a set of inputs together with the expected Levenshtein distance.
     *
     * <p>Both {@code CharSequence} arguments may be {@code null} or empty strings – the implementation
     * treats those as special cases, which we verify here.</p>
     */
    private static Stream<Arguments> levenshteinDistanceProvider() {
        return Stream.of(// Both inputs are null – treated as empty strings.
        Arguments.of(null, null, 0), // First argument null, second non‑empty.
        Arguments.of(null, "abc", 3), // Both strings empty.
        Arguments.of("", "", 0), // First empty, second non‑empty.
        Arguments.of("", "hello", 5), // Second empty, first non‑empty.
        Arguments.of("world", "", 5), // Identical strings.
        Arguments.of("test", "test", 0), // One substitution.
        Arguments.of("test", "tent", 1), // One insertion at the end.
        Arguments.of("test", "tests", 1), // One deletion at the end.
        Arguments.of("tests", "test", 1), // Classic example from literature.
        Arguments.of("kitten", "sitting", 3), // Two edits (delete + substitution).
        Arguments.of("flaw", "lawn", 2), // Unicode emoji – only the last emoji differs.
        Arguments.of("😀😃😄😁", "😀😃😄😆", 1), // Combining diacritic vs pre‑composed character.
        Arguments.of("àbc", "àbc", 1), // Long identical strings (10 characters).
        Arguments.of("aaaaaaaaaa", "aaaaaaaaaa", 0), // Long strings, all characters different.
        Arguments.of("aaaaaaaaaa", "bbbbbbbbbb", 10), // Mixed operations: one substitution and one insertion.
        Arguments.of("abcde", "abXdeY", 2));
    }

    @ParameterizedTest
    @MethodSource("levenshteinDistanceProvider")
    void testLevenshteinDistance(CharSequence s, CharSequence t, int expected) {
        int actual = StringUtilities.levenshteinDistance(s, t);
        assertEquals(expected, actual, () -> String.format("Levenshtein distance between \"%s\" and \"%s\" should be %d but was %d", s, t, expected, actual));
    }
}
