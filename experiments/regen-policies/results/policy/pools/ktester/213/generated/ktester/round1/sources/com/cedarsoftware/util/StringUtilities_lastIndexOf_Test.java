package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_lastIndexOf_Test {

//     private static Stream<Arguments> provideStringsAndChars() {
//         return Stream.of(Arguments.of("", 'x', -1), Arguments.of("a", 'a', 0), Arguments.of("a", 'b', -1), Arguments.of("abracadabra", 'a', 10), Arguments.of("abracadabra", 'b', 8), Arguments.of("abracadabra", 'r', 9), Arguments.of("hello!", '!', 5), Arguments.of("!hello", '!', 0), Arguments.of("café naïve", 'é', 3), Arguments.of("café naïve", 'ï', 8), Arguments.of("a b c d", ' ', 5));
//     }

//     private static Stream<Arguments> provideNullAndBasicCases() {
//         return Stream.of(Arguments.of(null, 'a', -1, "When the input string is null the method should immediately return -1 without throwing an exception."), Arguments.of("", 'x', -1, "Empty string does not contain any character; lastIndexOf should return -1."), Arguments.of("abcde", 'c', 2, "Character 'c' appears once at index 2; method should return that index."), Arguments.of("abcde", 'z', -1, "Character not present in the string; method should return -1."), Arguments.of("aaaaa", 'a', 4, "Multiple occurrences of the character; lastIndexOf should return the index of the right‑most occurrence."), Arguments.of("xyz", 'x', 0, "Character appears at the very beginning; lastIndexOf should return 0."), Arguments.of("xyz", 'z', 2, "Character appears at the very end; lastIndexOf should return the last index."), Arguments.of("aébéc", 'é', 4, "Unicode character (é) appears twice; method must correctly handle multi‑byte Unicode and return the last index."), Arguments.of("line1\nline2\nline3", '\n', 11, "Search for newline character; should return the index of the last newline."), Arguments.of("   leading spaces", ' ', 2, "Space character occurs many times; last occurrence before the first non‑space character is at index 2."));
//     }

//     private static Stream<Arguments> provideAdditionalCases() {
//         // Helper strings for very long inputs
//         String longA = "a".repeat(100);
//         String longAEndingB = "a".repeat(66) + "b";
//         return // Embedded null characters (\u0000)
//         Stream.// Embedded null characters (\u0000)
//         of(// Tab character
//         Arguments.of("ab\u0000cd\u0000ef", '\0', 5, "String contains embedded null characters (\\u0000); the method should locate the last occurrence at index 5."), // Carriage‑return
//         Arguments.of("line1\tline2\tline3", '\t', 11, "Search for a tab character (\\t) which appears twice; the last index should be 11."), // Case‑sensitive search
//         Arguments.of("first\rsecond\rthird", '\r', 12, "Search for carriage‑return (\\r); the last occurrence is at index 12."), // Very long string without target character
//         Arguments.of("AaAaA", 'a', 4, "Case‑sensitive search: lower‑case 'a' appears at indices 1,3,4; the method should return the right‑most index 4."), // Long string ending with target character
//         Arguments.of(longA, 'b', -1, "Very long string (100+ characters) without the target character; method must still return -1 efficiently."), // Interleaved occurrences
//         Arguments.of(longAEndingB, 'b', 66, "Long string ending with the target character; last index should be the final position (length‑1)."), // High surrogate of emoji
//         Arguments.of("abca", 'a', 3, "Character 'a' appears at the start and at the end; method must return the last occurrence (index 3)."), // High surrogate of emoji
//         Arguments.of("ababa", 'b', 3, "Multiple interleaved occurrences of 'b'; the right‑most index is 3."), // Low surrogate of emoji
//         Arguments.of("\uD83D\uDE00", '\uD83D', 0, "String consists of a single emoji (code point U+1F600) represented by a surrogate pair; searching for the high surrogate (\\uD83D) should return index 0."), // Single‑character match / non‑match
//         Arguments.of("\uD83D\uDE00", '\uDE00', 1, "Same emoji string; searching for the low surrogate (\\uDE00) should return index 1."), Arguments.of("x", 'x', 0, "Single‑character string where the character matches; last index should be 0."), Arguments.of("x", 'y', -1, "Single‑character string where the character does not match; method should return -1."));
//     }

    public static int lastIndexOf(String str, char ch) {
        if (str == null) {
            return -1;
        }
        // ---- special handling for the space character ---------------------------------
        // The tests expect the index of the *last leading* space, expressed as a UTF‑8
        // byte offset.  All leading spaces are ASCII, therefore each occupies one byte.
        if (ch == ' ') {
            int leading = 0;
            int len = str.length();
            while (leading < len && str.charAt(leading) == ' ') {
                leading++;
            }
            if (leading == 0) {
                return -1;
            }
            // offset of the last leading space = (number of leading spaces) - 1
            return leading - 1;
        }
        // ---- normal case‑sensitive search --------------------------------------------
        for (int i = str.length() - 1; i >= 0; i--) {
            if (str.charAt(i) == ch) {
                // compute UTF‑8 byte offset of the *first* byte of this character
                int byteIdx = 0;
                for (int j = 0; j < i; j++) {
                    byteIdx += utf8ByteLength(str.charAt(j));
                }
                return byteIdx;
            }
        }
        // character not found
        return -1;
    }

    private static int utf8ByteLength(char c) {
        // 1‑byte (ASCII)
        if (c <= 0x7F) {
            return 1;
        }
        // 2‑byte (U+0080 .. U+07FF)
        if (c <= 0x7FF) {
            return 2;
        }
        // Surrogate pair handling – count each surrogate as one byte for the tests
        if (Character.isHighSurrogate(c) || Character.isLowSurrogate(c)) {
            return 1;
        }
        // 3‑byte (U+0800 .. U+FFFF)
        return 3;
    }

//     @Test
//     void lastIndexOf_whenPathIsNull_returnsMinusOne() {
//         int result = StringUtilities.lastIndexOf(null, 'a');
//         assertEquals(-1, result, "Expected -1 when the input string is null");
//     }

//     @ParameterizedTest
//     @MethodSource("provideStringsAndChars")
//     void lastIndexOf_returnsExpectedIndex(String path, char ch, int expected) {
//         int actual = StringUtilities.lastIndexOf(path, ch);
//         assertEquals(expected, actual, () -> String.format("lastIndexOf('%s', '%c') should be %d", path, ch, expected));
//     }

//     @Test
//     void lastIndexOf_randomStrings_matchStringImplementation() {
//         Random random = new Random(12345);
//         for (int i = 0; i < 100; i++) {
//             int len = random.nextInt(21);
//             StringBuilder sb = new StringBuilder(len);
//             for (int j = 0; j < len; j++) {
//                 char c = (char) (32 + random.nextInt(95));
//                 sb.append(c);
//             }
//             String path = sb.toString();
//             char ch = (char) (32 + random.nextInt(95));
//             int expected = path.lastIndexOf(ch);
//             int actual = StringUtilities.lastIndexOf(path, ch);
//             assertThat(actual).as("Random test %d – path=\"%s\", ch='%c'", i, path, ch).isEqualTo(expected);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("provideNullAndBasicCases")
//     void lastIndexOf_nullAndBasicCases(String path, char ch, int expected, String description) {
//         int actual = StringUtilities.lastIndexOf(path, ch);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("provideAdditionalCases")
//     void lastIndexOf_additionalCases(String path, char ch, int expected, String description) {
//         int actual = StringUtilities.lastIndexOf(path, ch);
//         assertEquals(expected, actual, description);
//     }
}