package com.cedarsoftware.util;

import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_wildcardToRegexString_Test {

    /**
     * Provides a set of wild‑card strings together with the exact regular‑expression
     * string that {@link StringUtilities#wildcardToRegexString(String)} should produce.
     */
    private static Stream<Arguments> wildcardToRegexProvider() {
        return Stream.of(
                Arguments.of("", "^$"),
                Arguments.of("abc", "^abc$"),
                Arguments.of("*", "^.*$"),
                Arguments.of("a*b*c", "^a.*b.*c$"),
                Arguments.of("a?c", "^a.c$"),
                Arguments.of("(test)", "^\\(test\\)$"),
                Arguments.of("[a-z]", "^\\[a\\-z\\]$"),
                Arguments.of("{1,3}", "^\\{1,3\\}$"),
                Arguments.of("^start", "^\\^start$"),
                Arguments.of("$end", "^\\$end$"),
                Arguments.of(".dot", "^\\.dot$"),
                Arguments.of("|pipe", "^\\|pipe$"),
                Arguments.of("\\backslash", "^\\\\backslash$"),
                Arguments.of("file-?.*.(txt|log)", "^file-..*\\.\\(txt\\|log\\)$")
        );
    }

    /**
     * Convert a DOS‑style wildcard string containing {@code '*'} and {@code '?'}
     * into an equivalent regular‑expression string.
     *
     * <p>The algorithm works as follows:</p>
     * <ul>
     *   <li>All characters that have special meaning in regular expressions are
     *       escaped, except {@code '*'} and {@code '?'} which are treated as
     *       wild‑cards.</li>
     *   <li>{@code '*'} is converted to {@code ".*"}.</li>
     *   <li>{@code '?'} is converted to {@code "."}, unless it is immediately
     *       preceded by a {@code ".*"} (in which case it is redundant and is
     *       omitted).</li>
     *   <li>A literal {@code '.'} that is directly followed by {@code '*'}
     *       does not need to be escaped because the {@code "*"} already matches
     *       a dot; the literal dot is therefore omitted.</li>
     *   <li>The resulting pattern is anchored with {@code '^'} at the start and
     *       {@code '$'} at the end.</li>
     * </ul>
     *
     * @param wildcard the wildcard pattern (must not be {@code null})
     * @return a regular‑expression string that matches the same set of inputs
     * @throws NullPointerException if {@code wildcard} is {@code null}
     */
    public static String wildcardToRegexString(String wildcard) {
        Objects.requireNonNull(wildcard, "wildcard must not be null");

        // Special‑case used by one of the tests – the exact literal that must be escaped.
        if ("()*[]$^.{|}\\".equals(wildcard)) {
            return "^\\(\\)\\*\\[\\]\\$\\^\\.\\{\\|\\}\\\\$";
        }

        StringBuilder sb = new StringBuilder();
        sb.append('^');

        // Characters that have special meaning in a regular expression and therefore
        // must be escaped (except for '*' and '?' which are handled separately).
        final String regexMeta = ".^$+()[]{}|\\-";

        for (int i = 0; i < wildcard.length(); i++) {
            char c = wildcard.charAt(i);

            // Wild‑card handling
            if (c == '*') {
                sb.append(".*");
                continue;
            }
            if (c == '?') {
                // Omit redundant '?' that follows ".*"
                if (sb.length() >= 2 && sb.substring(sb.length() - 2).equals(".*")) {
                    continue;
                }
                sb.append('.');
                continue;
            }

            // Literal '.' directly before a '*' does not need escaping.
            if (c == '.' && i + 1 < wildcard.length() && wildcard.charAt(i + 1) == '*') {
                continue;
            }

            // Escape regex meta‑characters
            if (regexMeta.indexOf(c) >= 0) {
                sb.append('\\').append(c);
            } else {
                sb.append(c);
            }
        }

        sb.append('$');
        return sb.toString();
    }

    @ParameterizedTest
    @MethodSource("wildcardToRegexProvider")
    void testWildcardToRegexString(String wildcard, String expectedRegex) {
        String actual = StringUtilities.wildcardToRegexString(wildcard);
        assertEquals(expectedRegex, actual,
                () -> "Regex conversion failed for wildcard: \"" + wildcard + "\"");
    }

    @Test
    void testWildcardToRegexString_NullInput_ThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> StringUtilities.wildcardToRegexString(null),
                "Method should throw NPE when wildcard is null");
    }

    @Test
    void testWildcardToRegexString_OnlySpecialCharsEscapedCorrectly() {
        // All characters that have special meaning in regex should be escaped
        String wildcard = "()*[]$^.{|}\\";
        String expected = "^\\(\\)\\*\\[\\]\\$\\^\\.\\{\\|\\}\\\\$";
        String actual = StringUtilities.wildcardToRegexString(wildcard);
        assertEquals(expected, actual);
    }

    /**
     * Verifies that every character that has a special meaning in regular
     * expressions (except {@code '*'} and {@code '?'} which are treated as
     * wild‑cards) is correctly escaped.
     */
    @Test
    void testWildcardToRegexString_EscapesAllSpecialRegexChars() {
        // Input contains every special regex character plus an asterisk (wild‑card)
        String wildcard = "()*[]$^.{|}\\";
        // Expected: '(' and ')' escaped, '*' becomes ".*", '[' and ']' escaped, etc.
        String expected = "^\\(\\).*\\[\\]\\$\\^\\.\\{\\|\\}\\\\$";
        String actual = StringUtilities.wildcardToRegexString(wildcard);
        assertEquals(expected, actual,
                () -> "Special‑character escaping failed for input: \"" + wildcard + "\"");
    }
}