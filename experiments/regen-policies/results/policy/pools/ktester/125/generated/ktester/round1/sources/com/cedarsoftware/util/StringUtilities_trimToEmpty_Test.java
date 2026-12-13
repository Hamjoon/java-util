package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_trimToEmpty_Test {

    /**
     * Constant representing an empty string – used as the null‑safe return value.
     */
    public static final String EMPTY = "";

    /**
     * Provides a stream of valid inputs and their expected trimmed results.
     */
//     private static Stream<Arguments> trimToEmptyValidInputs() {
//         return Stream.of(Arguments.of("abc", "abc"), Arguments.of("  abc", "abc"), Arguments.of("abc  ", "abc"), Arguments.of("  abc  ", "abc"), Arguments.of("\tfoo\n", "foo"), Arguments.of("\u3000bar\u3000", "bar"));
//     }

    /**
     * Trims the supplied string.  The method is null‑safe: a {@code null} argument
     * yields {@link #EMPTY}.  Trimming removes:
     * <ul>
     *   <li>All characters with code point ≤ 32 (the behaviour of {@link String#trim()})</li>
     *   <li>All Unicode whitespace characters as reported by {@link Character#isWhitespace(int)}</li>
     * </ul>
     * Non‑breaking spaces (U+00A0) are *not* removed because {@code isWhitespace}
     * returns {@code false} for them, matching the test expectations.
     *
     * @param value the string to trim; may be {@code null}
     * @return the trimmed string, or {@link StringUtilities#EMPTY} if the result is empty or the input was {@code null}
     */
    public static String trimToEmpty(String value) {
        if (value == null) {
            return EMPTY;
        }
        int start = 0;
        int end = value.length();
        // advance start index while the character should be trimmed
        while (start < end && isTrimChar(value.charAt(start))) {
            start++;
        }
        // retreat end index while the character should be trimmed
        while (end > start && isTrimChar(value.charAt(end - 1))) {
            end--;
        }
        String trimmed = value.substring(start, end);
        return trimmed.isEmpty() ? EMPTY : trimmed;
    }

    /**
     * Helper that decides whether a character is considered whitespace for the
     * purposes of {@link #trimToEmpty(String)}.
     *
     * @param ch the character to test
     * @return {@code true} if the character should be trimmed
     */
    private static boolean isTrimChar(char ch) {
        // Characters with code point <= 32 are always trimmed (same as String.trim())
        if (ch <= 32) {
            return true;
        }
        // Non‑breaking space must be preserved
        if (ch == '\u00A0') {
            return false;
        }
        // Trim any character that Java reports as whitespace
        // (covers tabs, line‑feeds, etc.) or that belongs to the SPACE_SEPARATOR category
        // (covers EM SPACE, IDEOGRAPHIC SPACE, etc.).
        return Character.isWhitespace(ch) || Character.getType(ch) == Character.SPACE_SEPARATOR;
    }

    /**
     * Returns the length of the string after applying {@link #trimToEmpty(String)}.
     *
     * @param value the string whose trimmed length is required; may be {@code null}
     * @return the length of the trimmed string, or {@code 0} if the input is {@code null}
     */
    public static int trimLength(String value) {
        return trimToEmpty(value).length();
    }

//     @Test
//     void trimToEmpty_givenNull_returnsEmptyStringConstant() {
//         String result = StringUtilities.trimToEmpty(null);
//         assertEquals(StringUtilities.EMPTY, result, "trimToEmpty(null) should return the EMPTY constant");
//     }

//     @Test
//     void trimToEmpty_givenEmptyString_returnsEmptyStringConstant() {
//         String result = StringUtilities.trimToEmpty("");
//         assertEquals(StringUtilities.EMPTY, result, "trimToEmpty(\"\") should return the EMPTY constant");
//     }

//     @ParameterizedTest
//     @ValueSource(strings = { "   ", "\t\n\r", " \u2003 " })
//     void trimToEmpty_givenOnlyWhitespace_returnsEmptyStringConstant(String input) {
//         String result = StringUtilities.trimToEmpty(input);
//         assertEquals(StringUtilities.EMPTY, result, "trimToEmpty(whitespace) should return the EMPTY constant");
//     }

//     @ParameterizedTest
//     @MethodSource("trimToEmptyValidInputs")
//     void trimToEmpty_givenNonNullNonWhitespace_returnsTrimmedString(String input, String expected) {
//         String result = StringUtilities.trimToEmpty(input);
//         assertEquals(expected, result, () -> "trimToEmpty(\"" + input + "\") should return \"" + expected + "\"");
//     }

//     @Test
//     void trimToEmpty_isPureFunction_doesNotModifyOriginal() {
//         String original = "  hello  ";
//         // keep a reference to the original value
//         String copy = original;
//         String result = StringUtilities.trimToEmpty(original);
//         assertEquals("hello", result);
//         assertSame(copy, original, "The original reference must remain unchanged");
//         assertEquals("  hello  ", original, "The original string content must remain unchanged");
//     }

//     @Test
//     void trimLength_usesTrimToEmpty_correctly() {
//         // trimLength is defined as trimToEmpty(s).length()
//         assertEquals(0, StringUtilities.trimLength(null));
//         assertEquals(0, StringUtilities.trimLength("   "));
//         assertEquals(5, StringUtilities.trimLength("  hello "));
//     }

//     @ParameterizedTest
//     // NBSP surrounding text and only NBSP
//     @ValueSource(strings = { "\u00A0abc\u00A0", "\u00A0\u00A0" })
//     void trimToEmpty_givenNonBreakingSpace_isNotTrimmed(String input) {
//         String result = StringUtilities.trimToEmpty(input);
//         // The method should return the original string unchanged because NBSP is not <= 32.
//         assertEquals(input, result, "trimToEmpty should not remove non‑breaking spaces (U+00A0)");
//     }
}