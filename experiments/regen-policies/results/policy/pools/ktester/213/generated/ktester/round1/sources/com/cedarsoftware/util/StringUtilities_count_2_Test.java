package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.CharBuffer;
import org.mockito.junit.jupiter.MockitoExtension;

// no mocks are used but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_count_2_Test {

    private static Stream<Arguments> nullOrEmptyArguments() {
        return Stream.of(Arguments.of(null, "a"), Arguments.of("abc", null), Arguments.of(null, null), Arguments.of("", "a"), Arguments.of("abc", ""), Arguments.of("", ""));
    }

    private static Stream<Arguments> nonStringCharSequenceArguments() {
        // Using StringBuilder for content and token
        StringBuilder sbContent = new StringBuilder("abcabc");
        StringBuilder sbToken = new StringBuilder("abc");
        // Using CharBuffer for content and token
        CharBuffer cbContent = CharBuffer.wrap("xyz");
        CharBuffer cbToken = CharBuffer.wrap("y");
        return Stream.of(// Both arguments are CharSequence implementations (StringBuilder)
        Arguments.of(sbContent, sbToken, 2), // Content is CharBuffer, token is CharBuffer
        Arguments.of(cbContent, cbToken, 1));
    }

    private static Stream<Arguments> edgeCaseArguments() {
        return Stream.of(// Token longer than content – already tested, but included for completeness
        Arguments.of("hi", "hello", 0, "Token longer than content – no match."), // Content equals token
        Arguments.of("test", "test", 1, "Content equals token – exactly one occurrence."), // Token appears three times with no overlap
        Arguments.of("testtesttest", "test", 3, "Token appears three times with no overlap."), // Whitespace token
        Arguments.of("a b c", " ", 2, "Token is a whitespace character; appears twice."), // Unicode emoji token appears twice (already covered, but kept)
        Arguments.of("😀😁😀", "😀", 2, "Unicode emoji token appears twice."), // Overlapping numeric token
        Arguments.of("11111", "11", 4, "Overlapping numeric token '11' in a string of five '1's."));
    }

    @ParameterizedTest
    @MethodSource("nullOrEmptyArguments")
    void count_whenContentOrTokenIsNullOrEmpty_returnsZero(CharSequence content, CharSequence token) {
        assertEquals(0, StringUtilities.count(content, token));
    }

    @ParameterizedTest
    @CsvSource({ "'abcabc', a, 2", "'abcabc', abc, 2", "'hello world', l, 3", "'hello world', lo, 1", "'12345', 6, 0" })
    void count_simpleCases(String content, String token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token));
    }

    @Test
    void count_overlappingOccurrences_areCounted() {
        // "aaa" contains "aa" starting at index 0 and 1 → 2 occurrences
        assertEquals(2, StringUtilities.count("aaa", "aa"));
        // "abababa" contains "aba" at 0, 2 and 4 → 3 occurrences
        assertEquals(3, StringUtilities.count("abababa", "aba"));
        // "aaaa" contains "aa" at 0,1,2 → 3 occurrences (from JSON)
        assertEquals(3, StringUtilities.count("aaaa", "aa"));
        // numeric overlapping: "11111" contains "11" four times
        assertEquals(4, StringUtilities.count("11111", "11"));
    }

    @Test
    void count_tokenLongerThanContent_returnsZero() {
        assertEquals(0, StringUtilities.count("short", "muchLongerToken"));
        assertEquals(0, StringUtilities.count("hi", "hello"));
    }

    @Test
    void count_handlesUnicodeCharacters() {
        // Emoji 😀 appears 3 times
        assertEquals(3, StringUtilities.count("😀😀😃😀", "😀"));
        // Emoji 😀 appears 2 times (different string)
        assertEquals(2, StringUtilities.count("😀😁😀", "😀"));
    }

    @Test
    void count_handlesSpecialRegexLikeCharacters() {
        // The method does not treat the token as a regex, it is a plain substring
        String content = "a+b+a+b+";
        assertEquals(2, StringUtilities.count(content, "+"));
        assertEquals(2, StringUtilities.count(content, "a+"));
    }

    @ParameterizedTest
    @MethodSource("nonStringCharSequenceArguments")
    void count_nonStringCharSequence_cases(CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token));
    }

    @ParameterizedTest
    @MethodSource("edgeCaseArguments")
    void count_edgeCases(String content, String token, int expected, String description) {
        // The description is only used for readability in the test report
        assertEquals(expected, StringUtilities.count(content, token), description);
    }
}