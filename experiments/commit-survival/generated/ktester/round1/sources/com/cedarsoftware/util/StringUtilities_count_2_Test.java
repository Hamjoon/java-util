package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_count_2_Test {

    /* -----------------------------------------------------------------------
     *  Helper class for the custom CharSequence test case.
     * ----------------------------------------------------------------------- */
    private static final class MyCharSeq implements CharSequence {

        private final String data;

        MyCharSeq(String data) {
            this.data = data;
        }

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
    }

    static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(Arguments.of("Content is null, should return 0 regardless of token.", null, "a", 0), Arguments.of("Token is null, should return 0 regardless of content.", "abc", null, 0), Arguments.of("Both parameters are null, should return 0.", null, null, 0), Arguments.of("Content is empty string, should return 0.", "", "a", 0), Arguments.of("Token is empty string, should return 0.", "abc", "", 0), Arguments.of("Both content and token are empty strings, should return 0.", "", "", 0));
    }

    static Stream<Arguments> noOccurrenceProvider() {
        return Stream.of(Arguments.of("Token does not exist in content, should return 0.", "hello world", "xyz", 0), Arguments.of("Token longer than content, cannot be found, should return 0.", "abc", "abcd", 0));
    }

    static Stream<Arguments> nonOverlappingProvider() {
        return Stream.of(Arguments.of("Token \"na\" appears twice non‑overlapping in \"banana\".", "banana", "na", 2), Arguments.of("Token \"ab\" appears three times in \"ababab\".", "ababab", "ab", 3), Arguments.of("Token \"abc\" appears three times consecutively.", "abcabcabc", "abc", 3));
    }

    static Stream<Arguments> overlappingProvider() {
        return Stream.of(Arguments.of("Overlapping token \"aa\" in \"aaaa\" should be counted three times (positions 0,1,2).", "aaaa", "aa", 3), Arguments.of("Overlapping token \"aa\" in \"aaa\" should be counted twice (positions 0 and 1).", "aaa", "aa", 2));
    }

    static Stream<Arguments> startEndProvider() {
        return Stream.of(Arguments.of("Token equals entire content, count should be 1.", "test", "test", 1), Arguments.of("Token appears at the very beginning of the content.", "prefixsuffix", "prefix", 1), Arguments.of("Token appears at the very end of the content.", "prefixsuffix", "suffix", 1));
    }

    static Stream<Arguments> charSequenceImplProvider() {
        return Stream.of(Arguments.of("Content provided as a StringBuilder should behave like a normal string.", new StringBuilder("StringBuilderExample"), new StringBuilder("Builder"), 1), Arguments.of("Content provided as a StringBuffer should be handled correctly.", new StringBuffer("StringBufferTest"), new StringBuffer("Buffer"), 1));
    }

    static Stream<Arguments> unicodeSpecialProvider() {
        return Stream.of(Arguments.of("Unicode character \"é\" appears twice.", "café café", "é", 2), Arguments.of("Newline character appears twice.", "line1\nline2\nline3", "\n", 2), Arguments.of("Special character \"$\" appears three times.", "a$b$c$", "$", 3));
    }

    static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(Arguments.of("Method is case‑sensitive; token differs only by case must not be counted.", "HelloWorld", "helloworld", 0), Arguments.of("Token equals content except for case; should return 0 because matching is case‑sensitive.", "Test", "test", 0));
    }

    static Stream<Arguments> singleCharProvider() {
        return Stream.of(Arguments.of("Counting occurrences of a single‑character token; each 'c' should be counted.", "abcabc", "c", 2), Arguments.of("All characters are the token; verifies that the loop counts each position correctly.", "aaaaa", "a", 5));
    }

    static Stream<Arguments> overlapLongerTokenProvider() {
        return Stream.of(Arguments.of("Token 'aba' overlaps in 'ababa' (positions 0 and 2); ensures overlapping logic works for longer tokens.", "ababa", "aba", 2), Arguments.of("Three overlapping occurrences of 'aba' in 'abababa' (positions 0, 2, 4).", "abababa", "aba", 3));
    }

    static Stream<Arguments> emojiProvider() {
        return Stream.of(Arguments.of("Emoji are represented by surrogate pairs; the method should treat them as ordinary characters and count each occurrence.", "😀😀😁😀", "😀", 3));
    }

    static Stream<Arguments> nullCharProvider() {
        // Java strings can contain the null character '\0'.
        return Stream.of(Arguments.of("The string contains embedded null characters; the method must count them like any other character.", "a\u0000b\u0000c", "\u0000", 2));
    }

    static Stream<Arguments> whitespaceProvider() {
        return Stream.of(Arguments.of("Space character as token; verifies that whitespace is not treated specially.", "a b  c", " ", 3));
    }

    static Stream<Arguments> builderProvider() {
        return Stream.of(Arguments.of("Content and token supplied as StringBuilder instances; toString() conversion should yield the same result as plain strings.", new StringBuilder("banana"), new StringBuilder("na"), 2), Arguments.of("StringBuffer implementation of CharSequence works correctly for token at the end.", new StringBuffer("prefixsuffix"), new StringBuffer("suffix"), 1));
    }

    static Stream<Arguments> charBufferProvider() {
        return Stream.of(Arguments.of("Uses CharBuffer (a non‑String CharSequence) to ensure the method works with any CharSequence implementation.", CharBuffer.wrap("banana"), CharBuffer.wrap("na"), 2));
    }

    static Stream<Arguments> customCharSeqProvider() {
        return Stream.of(Arguments.of("A user‑defined CharSequence (MyCharSeq) is passed; the method should rely only on toString() and indexOf, counting correctly.", new MyCharSeq("abcabc"), new MyCharSeq("ab"), 2));
    }

    static Stream<Arguments> longerTokenSamePrefixProvider() {
        return Stream.of(Arguments.of("Token starts with content but is longer; should not be found.", "ab", "abc", 0));
    }

    @Test
    void countReturnsZeroWhenContentIsNull() {
        assertEquals(0, StringUtilities.count(null, "token"));
    }

    @Test
    void countReturnsZeroWhenTokenIsNull() {
        assertEquals(0, StringUtilities.count("some content", null));
    }

    @Test
    void countReturnsZeroWhenBothArgumentsAreNull() {
        assertEquals(0, StringUtilities.count(null, null));
    }

    @Test
    void countReturnsZeroWhenContentIsEmpty() {
        assertEquals(0, StringUtilities.count("", "any"));
    }

    @Test
    void countReturnsZeroWhenTokenIsEmpty() {
        assertEquals(0, StringUtilities.count("non‑empty", ""));
    }

    @Test
    void countReturnsZeroWhenTokenIsLongerThanContent() {
        assertEquals(0, StringUtilities.count("short", "much longer token"));
    }

    @Test
    void countFindsSingleOccurrence() {
        assertEquals(1, StringUtilities.count("hello world", "world"));
    }

    @Test
    void countFindsMultipleNonOverlappingOccurrences() {
        assertEquals(3, StringUtilities.count("cat dog cat dog cat", "cat"));
    }

    @Test
    void countFindsNoOccurrences() {
        assertEquals(0, StringUtilities.count("abcdef", "xyz"));
    }

    @Test
    void countHandlesOverlappingOccurrencesCorrectly() {
        // "aaa" contains "aa" at positions 0‑1 and 1‑2 → two overlapping matches.
        assertEquals(2, StringUtilities.count("aaa", "aa"));
    }

    @Test
    void countWorksWithUnicodeCharacters() {
        String content = "😀😃😀😃😀";
        String token = "😀";
        assertEquals(3, StringUtilities.count(content, token));
    }

    @Test
    void countIsCaseSensitive() {
        assertEquals(1, StringUtilities.count("CaseSensitive", "Sensitive"));
        assertEquals(0, StringUtilities.count("CaseSensitive", "sensitive"));
    }

    @Test
    void countWorksWithStringBuilderAsCharSequence() {
        StringBuilder sbContent = new StringBuilder("builder builder builder");
        StringBuilder sbToken = new StringBuilder("builder");
        assertEquals(3, StringUtilities.count(sbContent, sbToken));
    }

    // ---------- Null and Empty Checks ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndEmptyProvider")
    void count_nullAndEmptyChecks(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- No Occurrence ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("noOccurrenceProvider")
    void count_noOccurrence(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Single and Multiple Non‑Overlapping Occurrences ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonOverlappingProvider")
    void count_nonOverlapping(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Overlapping Occurrences ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overlappingProvider")
    void count_overlapping(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Token at Start or End ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("startEndProvider")
    void count_startOrEnd(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Different CharSequence Implementations ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("charSequenceImplProvider")
    void count_charSequenceImplementations(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Unicode and Special Characters ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unicodeSpecialProvider")
    void count_unicodeAndSpecial(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Case Sensitivity ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("caseSensitivityProvider")
    void count_caseSensitivity(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Single‑Character Token ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("singleCharProvider")
    void count_singleCharToken(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Overlapping with Longer Token ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overlapLongerTokenProvider")
    void count_overlappingLongerToken(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Unicode Surrogate Pairs (Emoji) ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("emojiProvider")
    void count_emoji(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Null Character Handling ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullCharProvider")
    void count_nullCharacter(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Whitespace Token ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("whitespaceProvider")
    void count_whitespaceToken(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- StringBuilder / StringBuffer as CharSequence ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("builderProvider")
    void count_builderAndBuffer(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- CharBuffer Implementation ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("charBufferProvider")
    void count_charBuffer(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Custom CharSequence Implementation ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("customCharSeqProvider")
    void count_customCharSequence(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }

    // ---------- Token Longer Than Content with Same Prefix ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("longerTokenSamePrefixProvider")
    void count_longerTokenSamePrefix(String description, CharSequence content, CharSequence token, int expected) {
        assertEquals(expected, StringUtilities.count(content, token), description);
    }
}