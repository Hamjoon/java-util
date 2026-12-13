package com.cedarsoftware.util;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests for {@link StringUtilities#isEmpty(CharSequence)}.
 *
 * <p>The method simply delegates to {@link StringUtilities#isWhitespace(CharSequence)},
 * so the test cases focus on the expected contract of an "empty" check:
 *
 * <ul>
 *   <li>{@code null} should be considered empty.</li>
 *   <li>An empty {@link CharSequence} (e.g., {@code ""}) should be considered empty.</li>
 *   <li>A {@code CharSequence} that contains only whitespace characters should be considered empty.</li>
 *   <li>A {@code CharSequence} that contains any non‑whitespace character should NOT be considered empty.</li>
 * </ul>
 *
 * No external resources or collaborators are required for this utility class,
 * therefore the setup/teardown methods remain empty but are kept for completeness.
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_isEmpty_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void shouldReturnTrueForNull() {
        assertTrue(StringUtilities.isEmpty(null),
                "isEmpty(null) should return true (null is treated as empty)");
    }

    @Test
    void shouldReturnTrueForEmptyString() {
        assertTrue(StringUtilities.isEmpty(""),
                "isEmpty(\"\") should return true for an empty string");
    }

    @Test
    void shouldReturnTrueForStringContainingOnlyWhitespace() {
        assertTrue(StringUtilities.isEmpty(" \t\n\r\f"),
                "isEmpty(\" \\t\\n\\r\\f\") should return true for whitespace‑only content");
    }

    @Test
    void shouldReturnTrueForStringBuilderContainingOnlyWhitespace() {
        CharSequence cs = new StringBuilder("   \t");
        assertTrue(StringUtilities.isEmpty(cs),
                "isEmpty(CharSequence) should treat a whitespace‑only StringBuilder as empty");
    }

    @Test
    void shouldReturnFalseForNonWhitespaceString() {
        assertFalse(StringUtilities.isEmpty("a"),
                "isEmpty(\"a\") should return false because it contains a non‑whitespace character");
        assertFalse(StringUtilities.isEmpty("  a  "),
                "isEmpty(\"  a  \") should return false because it contains a non‑whitespace character");
    }

    @Test
    void shouldReturnFalseForStringBuilderWithNonWhitespace() {
        CharSequence cs = new StringBuilder("  x");
        assertFalse(StringUtilities.isEmpty(cs),
                "isEmpty(CharSequence) should return false when the sequence contains a non‑whitespace character");
    }
}