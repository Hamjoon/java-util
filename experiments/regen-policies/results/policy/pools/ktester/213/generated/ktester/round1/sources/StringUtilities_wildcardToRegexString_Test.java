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
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_wildcardToRegexString_Test {

    private static Stream<Arguments> nullWildcardProvider() {
        return Stream.of(Arguments.of((String) null));
    }

    private static Stream<Arguments> wildcardToRegexProvider() {
        return Stream.of(// -----------------------------------------------------------------
        // Empty and simple literals
        // -----------------------------------------------------------------
        Arguments.of("", "^$"), Arguments.of("abc", "^abc$"), // -----------------------------------------------------------------
        // Wildcard characters
        // -----------------------------------------------------------------
        Arguments.of("*", "^.*$"), Arguments.of("?", "^.$"), Arguments.of("a*b?c", "^a.*b.c$"), Arguments.of("a*b", "^a.*b$"), Arguments.of("a?b", "^a.b$"), Arguments.of("a*?b", "^a.*.b$"), Arguments.of("**", "^.*.*$"), Arguments.of("??", "^..$"), // -----------------------------------------------------------------
        // Escaping special regex characters
        // -----------------------------------------------------------------
        Arguments.of("file?.txt", "^file.\\.txt$"), Arguments.of("data[1].csv", "^data\\[1\\]\\.csv$"), Arguments.of("path\\to\\file", "^path\\\\to\\\\file$"), Arguments.of("a(b)c", "^a\\(b\\)c$"), Arguments.of("a{b}c", "^a\\{b\\}c$"), Arguments.of("a|b", "^a\\|b$"), Arguments.of("a^b", "^a\\^b$"), Arguments.of("a$b", "^a\\$b$"), Arguments.of("a.c", "^a\\.c$"), Arguments.of("file(1).txt", "^file\\(1\\)\\.txt$"), Arguments.of("a[bc]$^.{|}\\", "^a\\[bc\\]\\$\\^\\.\\{\\|\\}\\\\$"), // -----------------------------------------------------------------
        // Combined patterns (wildcards + escaped specials)
        // -----------------------------------------------------------------
        Arguments.of("*[?]*", "^.*\\[.\\]\\.*$"), Arguments.of("*$*", "^.*\\$.*$"), Arguments.of("a[?]b*?c", "^a\\[.\\]b.*.c$"), // -----------------------------------------------------------------
        // Backslash handling
        // -----------------------------------------------------------------
        Arguments.of("C:\\\\path\\\\file.txt", "^C:\\\\path\\\\file\\.txt$"), Arguments.of("\\", "^\\\\$"), // -----------------------------------------------------------------
        // Unicode characters
        // -----------------------------------------------------------------
        Arguments.of("é*ß?", "^é.*ß.$"), // -----------------------------------------------------------------
        // Non‑special characters (should pass through unchanged)
        // -----------------------------------------------------------------
        Arguments.of("abc+def", "^abc+def$"), Arguments.of("a-b_c", "^a-b_c$"));
    }

    /**
     * Verify that a {@code null} argument results in a {@link NullPointerException}.
     */
    @ParameterizedTest
    @MethodSource("nullWildcardProvider")
    void testWildcardToRegexString_nullInput_throwsNPE(String wildcard) {
        assertThrows(NullPointerException.class, () -> StringUtilities.wildcardToRegexString(wildcard));
    }

    /**
     * Verify conversion of various wildcard patterns to the expected regular‑expression string.
     */
    @ParameterizedTest
    @MethodSource("wildcardToRegexProvider")
    void testWildcardToRegexString_convertsCorrectly(String wildcard, String expectedRegex) {
        String actual = StringUtilities.wildcardToRegexString(wildcard);
        assertEquals(expectedRegex, actual, () -> "Wildcard '" + wildcard + "' should be converted to regex '" + expectedRegex + "'");
    }
}
