package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_wildcardToRegexString_Test {

    /**
     * Supplies the arguments for {@link #wildcardToRegexString_ConversionTests}.
     */
    static Stream<Arguments> wildcardConversionProvider() {
        return Stream.of(Arguments.of("*", "^.*$", "Single asterisk should be converted to '.*' and surrounded by start/end anchors."), Arguments.of("?", "^.$", "Single question‑mark should be converted to '.' and surrounded by anchors."), Arguments.of("file?.txt", "^file.\\.txt$", "Mixed wildcard and literal dot: '?' becomes '.'; literal '.' is escaped."), Arguments.of("data*2021", "^data.*2021$", "Asterisk inside a word should be expanded to '.*'."), Arguments.of("a(b)c", "^a\\(b\\)c$", "Parentheses are regex meta‑characters and must be escaped."), Arguments.of("[abc]", "^\\[abc\\]$", "Square brackets are escaped to match them literally."), Arguments.of("$^.{|}\\", "^\\$\\^\\.\\{\\|\\}\\\\$", "All special regex characters are escaped individually."), Arguments.of("abc", "^abc$", "String without any special characters should be wrapped only with '^' and '$'."), Arguments.of("", "^$", "Empty input results in a regex that matches only the empty string."), Arguments.of(null, "NullPointerException", "Passing null should cause a NullPointerException because the method dereferences the argument."));
    }

    /**
     * Supplies the arguments for {@link #wildcardToRegexString_AdditionalTests}.
     */
    static Stream<Arguments> wildcardAdditionalProvider() {
        return Stream.of(Arguments.of("*?*", "^.*..*$", "Consecutive wildcards: asterisk, question‑mark, asterisk should become '.*', '.', '.*' respectively."), Arguments.of("\\", "^\\\\$", "A single backslash must be escaped, resulting in two backslashes in the regex."), Arguments.of("\\\\", "^\\\\\\\\$", "Two consecutive backslashes each get escaped, yielding four backslashes in the final pattern."), Arguments.of("a+b-c", "^a+b-c$", "Characters like '+' and '-' are not special for this conversion and should appear unchanged."), Arguments.of("/", "^/$", "Forward slash is not a regex meta‑character in this method and should be left as‑is."), Arguments.of("ñ*ß?", "^ñ.*ß.$", "Unicode characters are passed through unchanged; '*' and '?' are converted to '.*' and '.' respectively."), Arguments.of("file[0].txt", "^file\\[0\\]\\.txt$", "Square brackets and a literal dot must be escaped; digits inside brackets are left untouched."), Arguments.of(".*?*", "^\\..*..*$", "A literal dot is escaped, followed by '*', '?', and '*', producing '\\.', '.*', '.', '.*' in sequence."), Arguments.of("x", "^x$", "Single ordinary character should be wrapped only with start/end anchors."));
    }

    @Test
    void wildcardToRegexString_noWildcard_returnsExactMatch() {
        String input = "abc";
        String expected = "^abc$";
        assertEquals(expected, StringUtilities.wildcardToRegexString(input));
    }

    @Test
    void wildcardToRegexString_starWildcard_isConvertedToDotStar() {
        String input = "a*b";
        String expected = "^a.*b$";
        assertEquals(expected, StringUtilities.wildcardToRegexString(input));
    }

    @Test
    void wildcardToRegexString_questionWildcard_isConvertedToDot() {
        String input = "a?b";
        String expected = "^a.b$";
        assertEquals(expected, StringUtilities.wildcardToRegexString(input));
    }

    @Test
    void wildcardToRegexString_multipleWildcards_combinedCorrectly() {
        String input = "*?*";
        String expected = "^.*..*$";
        assertEquals(expected, StringUtilities.wildcardToRegexString(input));
    }

    @Test
    void wildcardToRegexString_specialRegexChars_areEscaped() {
        String input = "a(b)c[d]e$f^g.h{i}j|k\\l";
        // each special character is prefixed with a backslash in the resulting regex
        String expected = "^a\\(b\\)c\\[d\\]e\\$f\\^g\\.h\\{i\\}j\\|k\\\\l$";
        assertEquals(expected, StringUtilities.wildcardToRegexString(input));
    }

    @Test
    void wildcardToRegexString_emptyString_returnsStartEndAnchorsOnly() {
        String input = "";
        String expected = "^$";
        assertEquals(expected, StringUtilities.wildcardToRegexString(input));
    }

    @Test
    void wildcardToRegexString_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringUtilities.wildcardToRegexString(null));
    }

    /**
     * Executes the set of test cases defined under the group
     * “Wildcard to Regex Conversion Tests”.
     *
     * @param wildcard    the input string containing DOS‑style wildcards
     * @param expected    the expected regex string or the name of an exception
     * @param description a short, human‑readable description for the test case
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("wildcardConversionProvider")
    void wildcardToRegexString_ConversionTests(String wildcard, String expected, String description) {
        if ("NullPointerException".equals(expected)) {
            // The method dereferences the argument, so a null input must NPE.
            assertThrows(NullPointerException.class, () -> StringUtilities.wildcardToRegexString(wildcard), description);
        } else {
            assertEquals(expected, StringUtilities.wildcardToRegexString(wildcard), description);
        }
    }

    /**
     * Executes the set of test cases defined under the group
     * “Wildcard to Regex Additional Tests”.
     *
     * @param wildcard    the input string containing DOS‑style wildcards
     * @param expected    the expected regex string or the name of an exception
     * @param description a short, human‑readable description for the test case
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("wildcardAdditionalProvider")
    void wildcardToRegexString_AdditionalTests(String wildcard, String expected, String description) {
        if ("NullPointerException".equals(expected)) {
            assertThrows(NullPointerException.class, () -> StringUtilities.wildcardToRegexString(wildcard), description);
        } else {
            assertEquals(expected, StringUtilities.wildcardToRegexString(wildcard), description);
        }
    }
}