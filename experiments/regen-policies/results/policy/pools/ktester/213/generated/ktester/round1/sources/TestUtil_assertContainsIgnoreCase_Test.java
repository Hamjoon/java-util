package com.cedarsoftware.util;

import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Unit tests for {@link TestUtil#assertContainsIgnoreCase(String, String[])}.
 */
@ExtendWith(MockitoExtension.class)
class TestUtil_assertContainsIgnoreCase_Test {

    /**
     * Valid scenarios – method should finish without throwing.
     */
    private static Stream<Arguments> validScenariosProvider() {
        return Stream.of(
                arguments("Hello World", new String[]{"hello", "world"}),
                arguments("AbCdEf", new String[]{"cD", "EF"}),
                arguments("abc", new String[]{}),
                arguments("abc", new String[]{""}),
                arguments("ababa", new String[]{"aba", "ba"}),
                arguments("", new String[]{}),
                arguments("", new String[]{""}),
                arguments("abc", new String[]{"", "b"}),
                arguments("a", new String[]{"a", "a"}),
                arguments("ababa", new String[]{"aba", "aba"}),
                arguments("a b c", new String[]{" ", "b"}),
                arguments("ÅBC", new String[]{"åb"})
        );
    }

    /**
     * Invalid scenarios – expected AssertionError.
     */
    private static Stream<Arguments> assertionErrorScenariosProvider() {
        return Stream.of(
                arguments("abcde", new String[]{"de", "ab"}),
                arguments("abc", new String[]{"d"}),
                arguments("", new String[]{"a"}),
                arguments("ababa", new String[]{"ba", "aba"}),
                arguments("abc", new String[]{"c", "ab"}),
                arguments("abcd", new String[]{"bc", "abcd"})
        );
    }

    /**
     * Exception scenarios – expected NullPointerException.
     */
    private static Stream<Arguments> nullPointerScenariosProvider() {
        return Stream.of(
                arguments(null, new String[]{"a"}),
                arguments("abc", new String[]{null}),
                arguments("abc", null),
                arguments("abc", new String[]{"a", null, "c"}),
                arguments(null, new String[]{})
        );
    }

    /**
     * Ensure that the passed in source contains all the Strings passed in the
     * {@code contains} parameter AND that they appear in the order they are
     * passed in.  The comparison is case‑insensitive.
     *
     * @param source   the string to be examined; must not be {@code null}
     * @param contains the tokens that must appear in {@code source} in the
     *                 given order; the array itself and each element must not be {@code null}
     * @throws AssertionError      if any token is not found in the required order
     * @throws NullPointerException if {@code source}, {@code contains} or any element of {@code contains}
     *                              is {@code null}
     */
    public static void assertContainsIgnoreCase(String source, String... contains) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(contains, "contains array must not be null");

        String lowerSource = source.toLowerCase(Locale.ROOT);
        int searchFrom = 0;

        for (String token : contains) {
            Objects.requireNonNull(token, "contains element must not be null");
            if (token.isEmpty()) {
                continue;
            }
            String lowerToken = token.toLowerCase(Locale.ROOT);
            int foundIdx = lowerSource.indexOf(lowerToken, searchFrom);
            if (foundIdx == -1) {
                throw new AssertionError("Token '" + token + "' not found");
            }
            searchFrom = foundIdx + lowerToken.length();
        }
    }

    /* -------------------------------------------------------------
     * Positive scenarios – the method should complete without throwing
     * an AssertionError when all supplied substrings are present in the
     * source string in the given order, irrespective of case.
     * ------------------------------------------------------------- */
    @Test
    void assertContainsIgnoreCase_successfulMatch() {
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase(
                "This is the source string to test.", "Source", "string", "Test"));
    }

    @Test
    void assertContainsIgnoreCase_emptyVarargs() {
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase("any source"));
    }

    @Test
    void assertContainsIgnoreCase_singleCharacterMatch() {
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase("abcde", "A", "c", "E"));
    }

    /* -------------------------------------------------------------
     * Negative scenarios – verify that an AssertionError is thrown
     * when a substring is missing or out of order, and that the
     * error message contains the expected fragments.
     * ------------------------------------------------------------- */
    @Test
    void assertContainsIgnoreCase_missingSubstring() {
        AssertionError error = assertThrows(AssertionError.class,
                () -> TestUtil.assertContainsIgnoreCase(
                        "This is the source string to test.", "Source", "string", "Text"));
        assertTrue(error.getMessage().toLowerCase().contains("text not found"));
    }

    @Test
    void assertContainsIgnoreCase_wrongOrder() {
        AssertionError error = assertThrows(AssertionError.class,
                () -> TestUtil.assertContainsIgnoreCase(
                        "This is the source string to test.", "Test", "Source", "string"));
        assertTrue(error.getMessage().toLowerCase().contains("source not found"));
    }

    @Test
    void assertContainsIgnoreCase_messageVerification() {
        AssertionError first = assertThrows(AssertionError.class,
                () -> TestUtil.assertContainsIgnoreCase("Alpha Beta Gamma", "beta", "delta"));
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase(first.getMessage(), "delta", "not found"));
    }

    /* -------------------------------------------------------------
     * Defensive tests – ensure the method behaves as documented when
     * supplied with null arguments.
     * ------------------------------------------------------------- */
    @Test
    void assertContainsIgnoreCase_nullSource() {
        assertThrows(NullPointerException.class,
                () -> TestUtil.assertContainsIgnoreCase(null, "anything"));
    }

    @Test
    void assertContainsIgnoreCase_nullContainsElement() {
        assertThrows(NullPointerException.class,
                () -> TestUtil.assertContainsIgnoreCase("some text", (String) null));
    }

    // ---------- VALID (no exception) ----------
    @ParameterizedTest(name = "{index}: source=''{0}'', contains={1}")
    @MethodSource("validScenariosProvider")
    void assertContainsIgnoreCase_validScenarios(String source, String[] contains) {
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase(source, contains));
    }

    // ---------- INVALID (AssertionError) ----------
    @ParameterizedTest(name = "{index}: source=''{0}'', contains={1}")
    @MethodSource("assertionErrorScenariosProvider")
    void assertContainsIgnoreCase_invalidScenarios(String source, String[] contains) {
        assertThrows(AssertionError.class,
                () -> TestUtil.assertContainsIgnoreCase(source, contains));
    }

    // ---------- EXCEPTION (NullPointerException) ----------
    @ParameterizedTest(name = "{index}: source=''{0}'', contains={1}")
    @MethodSource("nullPointerScenariosProvider")
    void assertContainsIgnoreCase_nullPointerScenarios(String source, String[] contains) {
        assertThrows(NullPointerException.class,
                () -> TestUtil.assertContainsIgnoreCase(source, contains));
    }
}