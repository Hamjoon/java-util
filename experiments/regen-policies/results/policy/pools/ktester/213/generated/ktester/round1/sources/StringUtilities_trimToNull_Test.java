package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class StringUtilities_trimToNull_Test {

    private static Stream<Arguments> nullAndEmptyInputs() {
        return Stream.of(// null
        Arguments.of((String) null), // empty string
        Arguments.of(""), // ASCII spaces only
        Arguments.of("   "), // Tab, newline, carriage‑return only
        Arguments.of("\t\n\r"), // Unicode whitespace (EM SPACE, EN SPACE)
        Arguments.of("\u2003\u2002"));
    }

    private static Stream<Arguments> surroundingWhitespace() {
        return Stream.of(Arguments.of("  abc  ", "abc"), Arguments.of("\t\n abc \r\n", "abc"), // NBSP, EM SPACE, EN SPACE
        Arguments.of("\u00A0\u2003abc\u2002\u00A0", "abc"));
    }

    private static Stream<Arguments> internalWhitespace() {
        return Stream.of(Arguments.of("a b c", "a b c"), Arguments.of("a\tb\nc", "a\tb\nc"));
    }

    private static Stream<Arguments> noWhitespace() {
        return Stream.of(Arguments.of("foobar", "foobar"), Arguments.of("ÉØß", "ÉØß"));
    }

    private static Stream<Arguments> unicodeWhitespaceOnly() {
        return Stream.of(// EM SPACE, EN SPACE, NBSP
        Arguments.of("\u2003\u2002\u00A0"), // Mix of ASCII whitespace and zero‑width space (U+200B)
        Arguments.of("\t \n\r\u200B"));
    }

    @Test
    void trimToNull_givenNull_returnsNull() {
        assertNull(StringUtilities.trimToNull(null));
    }

    @Test
    void trimToNull_givenEmptyString_returnsNull() {
        assertNull(StringUtilities.trimToNull(""));
    }

    @Test
    void trimToNull_givenOnlyWhitespace_returnsNull() {
        assertNull(StringUtilities.trimToNull("   \t\n  "));
    }

    @Test
    void trimToNull_givenStringWithLeadingAndTrailingSpaces_returnsTrimmedString() {
        String input = "   hello world   ";
        String result = StringUtilities.trimToNull(input);
        assertThat(result).isEqualTo("hello world");
    }

    @Test
    void trimToNull_givenStringWithInternalWhitespace_returnsSameString() {
        String input = "foo   bar";
        String result = StringUtilities.trimToNull(input);
        // internal whitespace must be preserved
        assertThat(result).isEqualTo("foo   bar");
    }

    @Test
    void trimToNull_givenStringThatBecomesEmptyAfterTrim_returnsNull() {
        // The string contains only whitespace after trimming, so result must be null.
        String input = " \t \n ";
        assertNull(StringUtilities.trimToNull(input));
    }

    @Test
    void trimToNull_givenAlreadyTrimmedNonEmptyString_returnsSameInstance() {
        // When the input is already trimmed and non‑empty, the method should return the same value.
        String input = "trimmed";
        String result = StringUtilities.trimToNull(input);
        assertThat(result).isSameAs(input);
    }

    /**
     * Group: trimToNull - handling of null and empty inputs
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=null")
    @MethodSource("nullAndEmptyInputs")
    void trimToNull_nullAndEmptyInputs(String value) {
        assertNull(StringUtilities.trimToNull(value));
    }

    /**
     * Group: trimToNull - trimming surrounding whitespace returns non‑null
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=''{1}''")
    @MethodSource("surroundingWhitespace")
    void trimToNull_surroundingWhitespace(String value, String expected) {
        String result = StringUtilities.trimToNull(value);
        assertThat(result).isEqualTo(expected);
    }

    /**
     * Group: trimToNull - internal whitespace is preserved
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=''{1}''")
    @MethodSource("internalWhitespace")
    void trimToNull_internalWhitespace(String value, String expected) {
        String result = StringUtilities.trimToNull(value);
        assertThat(result).isEqualTo(expected);
    }

    /**
     * Group: trimToNull - strings without any whitespace
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=''{1}''")
    @MethodSource("noWhitespace")
    void trimToNull_noWhitespace(String value, String expected) {
        String result = StringUtilities.trimToNull(value);
        assertThat(result).isEqualTo(expected);
    }

    /**
     * Group: trimToNull - whitespace‑only strings that become empty after custom trim
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' → expected=null")
    @MethodSource("unicodeWhitespaceOnly")
    void trimToNull_unicodeWhitespaceOnly(String value) {
        assertNull(StringUtilities.trimToNull(value));
    }
}
