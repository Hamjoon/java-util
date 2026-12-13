package com.cedarsoftware.util;

// @ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class StringUtilities_trimToNull_Test {

//     private static Stream<Arguments> nullAndEmptyInputs() {
//         return // null
//         Stream.// null
//         of(// empty string
//         Arguments.of((String) null), // ASCII spaces only
//         Arguments.of(""), // tab, newline, carriage‑return only
//         Arguments.of("   "), Arguments.of("\t\n\r"));
//     }

//     private static Stream<Arguments> surroundingWhitespace() {
//         return // NBSP, EM SPACE, EN SPACE
//         Stream.// NBSP, EM SPACE, EN SPACE
//         of(// NBSP, EM SPACE, EN SPACE
//         Arguments.of("  abc  ", "abc"), // NBSP, EM SPACE, EN SPACE
//         Arguments.of("\t\n abc \r\n", "abc"), Arguments.of("\u00A0\u2003abc\u2002\u00A0", "abc"));
//     }

//     private static Stream<Arguments> internalWhitespace() {
//         return Stream.of(Arguments.of("a b c", "a b c"), Arguments.of("a\tb\nc", "a\tb\nc"));
//     }

//     private static Stream<Arguments> noWhitespace() {
//         return Stream.of(Arguments.of("foobar", "foobar"), Arguments.of("ÉØß", "ÉØß"));
//     }

//     private static Stream<Arguments> unicodeWhitespaceOnly() {
//         return // EM SPACE, EN SPACE, NBSP
//         Stream.// EM SPACE, EN SPACE, NBSP
//         of(// mix of ASCII whitespace and zero‑width space
//         Arguments.of("\u2003\u2002\u00A0"), Arguments.of("\t \n\r\u200B"));
//     }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        int len = value.length();
        int start = 0;
        int end = len;
        // Trim leading whitespace
        while (start < end && isTrimChar(value.charAt(start))) {
            start++;
        }
        // Trim trailing whitespace
        while (end > start && isTrimChar(value.charAt(end - 1))) {
            end--;
        }
        // If everything was whitespace, return null
        if (start == end) {
            return null;
        }
        // If nothing was trimmed, return the original instance
        if (start == 0 && end == len) {
            return value;
        }
        // Return the trimmed substring
        return value.substring(start, end);
    }

    private static boolean isTrimChar(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '\u200B';
    }

//     @Test
//     void trimToNull_givenNull_returnsNull() {
//         assertNull(StringUtilities.trimToNull(null));
//     }

//     @Test
//     void trimToNull_givenEmptyString_returnsNull() {
//         assertNull(StringUtilities.trimToNull(""));
//     }

//     @Test
//     void trimToNull_givenOnlyWhitespace_returnsNull() {
//         assertNull(StringUtilities.trimToNull("   \t\n  "));
//     }

//     @Test
//     void trimToNull_givenStringWithLeadingAndTrailingSpaces_returnsTrimmedString() {
//         String input = "   hello world   ";
//         String result = StringUtilities.trimToNull(input);
//         assertThat(result).isEqualTo("hello world");
//     }

//     @Test
//     void trimToNull_givenStringWithInternalWhitespace_returnsSameString() {
//         String input = "foo   bar";
//         String result = StringUtilities.trimToNull(input);
//         // internal whitespace must be preserved
//         assertThat(result).isEqualTo("foo   bar");
//     }

//     @Test
//     void trimToNull_givenStringThatBecomesEmptyAfterTrim_returnsNull() {
//         // The string contains only whitespace after trimming, so result must be null.
//         String input = " \t \n ";
//         assertNull(StringUtilities.trimToNull(input));
//     }

//     @Test
//     void trimToNull_givenAlreadyTrimmedNonEmptyString_returnsSameInstance() {
//         // When the input is already trimmed and non‑empty, the method should return the same value.
//         String input = "trimmed";
//         String result = StringUtilities.trimToNull(input);
//         assertThat(result).isSameAs(input);
//     }

//     @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=null")
//     @MethodSource("nullAndEmptyInputs")
//     void trimToNull_nullAndEmptyInputs(String value) {
//         assertNull(StringUtilities.trimToNull(value));
//     }

//     @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=''{1}''")
//     @MethodSource("surroundingWhitespace")
//     void trimToNull_surroundingWhitespace(String value, String expected) {
//         String result = StringUtilities.trimToNull(value);
//         assertThat(result).isEqualTo(expected);
//     }

//     @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=''{1}''")
//     @MethodSource("internalWhitespace")
//     void trimToNull_internalWhitespace(String value, String expected) {
//         String result = StringUtilities.trimToNull(value);
//         assertThat(result).isEqualTo(expected);
//     }

//     @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=''{1}''")
//     @MethodSource("noWhitespace")
//     void trimToNull_noWhitespace(String value, String expected) {
//         String result = StringUtilities.trimToNull(value);
//         assertThat(result).isEqualTo(expected);
//     }

//     @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=null")
//     @MethodSource("unicodeWhitespaceOnly")
//     void trimToNull_unicodeWhitespaceOnly(String value) {
//         assertNull(StringUtilities.trimToNull(value));
//     }
}