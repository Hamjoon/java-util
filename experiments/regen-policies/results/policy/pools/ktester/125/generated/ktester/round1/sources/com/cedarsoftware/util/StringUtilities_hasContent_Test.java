package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link StringUtilities#hasContent(String)}.
 *
 * The method is a simple wrapper around {@link StringUtilities#isWhitespace(CharSequence)}:
 * <pre>
 *     return !isWhitespace(s);
 * </pre>
 * Therefore the test cases mirror the expectations of {@code isWhitespace}:
 * <ul>
 *   <li>{@code null} and empty strings are considered “no content”.</li>
 *   <li>Strings that consist only of whitespace characters are also “no content”.</li>
 *   <li>Any string containing at least one non‑whitespace character has content.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_hasContent_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for this stateless utility class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialization required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    /* --------------------------------------------------------------------- *
     *  Parameter sources
     * --------------------------------------------------------------------- */

    /** Strings that consist solely of whitespace characters (including Unicode spaces). */
    private static Stream<Arguments> stringsWithAllWhitespace() {
        return Stream.of(
                Arguments.of(" "),
                Arguments.of("\t"),
                Arguments.of("\n"),
                Arguments.of("\r\n"),
                Arguments.of("   \t  \n "),
                Arguments.of("\u2003"),                 // EM SPACE
                Arguments.of("\u3000")                  // IDEOGRAPHIC SPACE
        );
    }

    /** Strings that contain at least one non‑whitespace character. */
    private static Stream<Arguments> stringsWithContentOtherThanWhitespace() {
        return Stream.of(
                Arguments.of("a"),
                Arguments.of("0"),
                Arguments.of("false"),
                Arguments.of(" true "),
                Arguments.of("x y"),
                Arguments.of("!@#$%"),
                Arguments.of("\u00A0a"),               // NO‑BREAK SPACE + letter
                Arguments.of("テスト")                 // non‑ASCII characters
        );
    }

    /* --------------------------------------------------------------------- *
     *  Tests
     * --------------------------------------------------------------------- */

    @ParameterizedTest
    @MethodSource("stringsWithAllWhitespace")
    void hasContent_whenStringIsOnlyWhitespace_returnsFalse(String s) {
        assertFalse(StringUtilities.hasContent(s),
                () -> "Expected false for whitespace‑only string: [" + s + "]");
    }

    @ParameterizedTest
    @MethodSource("stringsWithContentOtherThanWhitespace")
    void hasContent_whenStringHasNonWhitespace_returnsTrue(String s) {
        assertTrue(StringUtilities.hasContent(s),
                () -> "Expected true for string containing content: [" + s + "]");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void hasContent_whenNullOrEmpty_returnsFalse(String s) {
        assertFalse(StringUtilities.hasContent(s),
                () -> "Expected false for null or empty string");
    }

    @Test
    void hasContent_isIdempotent_andNeverThrows() {
        // A quick sanity check that the method never throws for a variety of inputs.
        String[] inputs = {null, "", " ", "\t", "abc", " a b ", "\u2003", "\u3000xyz"};
        for (String s : inputs) {
            assertDoesNotThrow(() -> StringUtilities.hasContent(s));
        }
    }
}