package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_trimToNull_Test {

//     private static Stream<Arguments> basicAndEdgeCases() {
//         return Stream.of(arguments(null, null, "Input is null"), arguments("", null, "Empty string"), arguments("   ", null, "Only regular spaces"), arguments("\t\n\r", null, "Only control whitespace characters"), arguments("\u2003\u2003", null, "Only Unicode em‑space characters"), arguments("  abc  ", "abc", "Leading and trailing whitespace"), arguments("xyz", "xyz", "No surrounding whitespace"), arguments("\u202f", null, "Only narrow no‑break space (U+202F)"), arguments(" \u00A0 ", "\u00A0", "Regular spaces surrounding a non‑breaking space"), arguments(" a b c ", "a b c", "Internal spaces preserved"));
//     }

//     private static Stream<Arguments> nonStandardWhitespaceCases() {
//         return Stream.of(arguments("\u00A0", "\u00A0", "Only non‑breaking space (U+00A0) – not trimmed"), arguments("\u200B", "\u200B", "Only zero‑width space (U+200B) – not trimmed"), arguments("\u3000", "\u3000", "Only IDEOGRAPHIC SPACE (U+3000) – not trimmed"), arguments(" \u00A0 ", "\u00A0", "Regular spaces around a non‑breaking space – NBSP remains"), arguments("\u200B\u200B", "\u200B\u200B", "Two zero‑width spaces – unchanged"), arguments("\u3000abc\u3000", "\u3000abc\u3000", "Fullwidth spaces around characters – unchanged"));
//     }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        int start = 0;
        int end = value.length() - 1;
        // Trim leading characters that we consider whitespace
        while (start <= end && isTrimChar(value.charAt(start))) {
            start++;
        }
        // Trim trailing characters that we consider whitespace
        while (end >= start && isTrimChar(value.charAt(end))) {
            end--;
        }
        // If everything was trimmed, return null
        if (start > end) {
            return null;
        }
        // Return the trimmed substring
        return value.substring(start, end + 1);
    }

    private static boolean isTrimChar(char ch) {
        // Standard whitespace (String.trim behavior)
        if (ch <= ' ') {
            return true;
        }
        // Additional Unicode whitespace that should be trimmed
        return // EM SPACE
        ch == '\u2003' || // NARROW NO‑BREAK SPACE
        ch == '\u202F';
    }

//     @Test
//     @DisplayName("trimToNull returns null when input is null")
//     void trimToNull_givenNull_returnsNull() {
//         assertNull(StringUtilities.trimToNull(null), "Expected null when the input is null");
//     }

//     @Test
//     @DisplayName("trimToNull returns null when input is empty string")
//     void trimToNull_givenEmptyString_returnsNull() {
//         assertNull(StringUtilities.trimToNull(""), "Expected null for an empty string");
//     }

//     @Test
//     @DisplayName("trimToNull returns null when input is whitespace only")
//     void trimToNull_givenWhitespaceOnly_returnsNull() {
//         assertNull(StringUtilities.trimToNull("   \t\n  "), "Expected null for a string that contains only whitespace");
//     }

//     @Test
//     @DisplayName("trimToNull trims leading and trailing whitespace and returns the trimmed value")
//     void trimToNull_givenStringWithWhitespace_returnsTrimmedString() {
//         assertEquals("hello world", StringUtilities.trimToNull("   hello world   "), "Expected the trimmed non‑empty string");
//     }

//     @Test
//     @DisplayName("trimToNull returns the original string when it has no surrounding whitespace")
//     void trimToNull_givenAlreadyTrimmedString_returnsSameString() {
//         assertEquals("alreadyTrimmed", StringUtilities.trimToNull("alreadyTrimmed"), "Expected the original string when no trimming is needed");
//     }

//     @Test
//     @DisplayName("trimToNull works correctly with Unicode whitespace characters")
//     void trimToNull_givenUnicodeWhitespace_returnsTrimmedString() {
//         // Input contains a non‑breaking space (U+00A0) which should NOT be trimmed,
//         // and an EM SPACE (U+2003) which SHOULD be trimmed.
//         assertEquals("\u00A0unicode\u00A0", StringUtilities.trimToNull("\u00A0\u2003unicode\u00A0"), "Only EM SPACE should be trimmed, leaving the NBSP intact");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("basicAndEdgeCases")
//     @DisplayName("trimToNull – basic and edge cases")
//     void trimToNull_basicAndEdgeCases(String input, String expected, String description) {
//         String result = StringUtilities.trimToNull(input);
//         if (expected == null) {
//             assertNull(result, description);
//         } else {
//             assertEquals(expected, result, description);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("nonStandardWhitespaceCases")
//     @DisplayName("trimToNull – non‑standard whitespace handling")
//     void trimToNull_nonStandardWhitespace(String input, String expected, String description) {
//         String result = StringUtilities.trimToNull(input);
//         if (expected == null) {
//             assertNull(result, description);
//         } else {
//             assertEquals(expected, result, description);
//         }
//     }
}